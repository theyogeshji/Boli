package com.theyogeshji.boli;

import android.Manifest;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.inputmethodservice.InputMethodService;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;

public class BoliKeyboard extends InputMethodService {
    private static final int RATE = 16000, LIMIT = RATE * 2 * 118;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final FrameLayout[] chipFrames = new FrameLayout[3];
    private final TextView[] chipLabels = new TextView[3];
    private final View[] chipDots = new View[3];
    private TextView status;
    private MicView mic;
    private volatile boolean recording;
    private boolean busy;
    private Thread reader;
    private AudioRecord recorder;
    private ByteArrayOutputStream pcm;
    private long started;
    private int field; // changes when you move to another text box

    @Override public View onCreateInputView() {
        final Context c = this;
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Theme.BACK);
        root.setPadding(Theme.dp(c, 8), Theme.dp(c, 10), Theme.dp(c, 8), Theme.dp(c, 12));

        // Top row: sleek 1px bordered pill language chips + gear icon
        LinearLayout top = new LinearLayout(c);
        top.setGravity(Gravity.CENTER_VERTICAL);
        String[] names = { "English", "\u0939\u093F\u0928\u094D\u0926\u0940", "Hinglish" };
        for (int i = 0; i < 3; i++) {
            final int choice = i;
            FrameLayout chip = new FrameLayout(c);
            TextView tv = Theme.label(c, names[i], 13, Theme.MUTED);
            tv.setGravity(Gravity.CENTER);
            chip.addView(tv, new FrameLayout.LayoutParams(-1, -1));

            View dot = new View(c);
            dot.setBackground(Theme.round(c, Theme.RED, 4));
            FrameLayout.LayoutParams dp = new FrameLayout.LayoutParams(Theme.dp(c, 5), Theme.dp(c, 5));
            dp.gravity = Gravity.TOP | Gravity.END;
            dp.setMargins(0, Theme.dp(c, 6), Theme.dp(c, 7), 0);
            chip.addView(dot, dp);

            chip.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Store.prefs(c).edit().putInt("output", choice).apply();
                    paintChips();
                }
            });
            chipFrames[i] = chip;
            chipLabels[i] = tv;
            chipDots[i] = dot;
            add(top, chip, 1f, 38);
        }
        TextView gear = key("\u2699", 18, new View.OnClickListener() {
            public void onClick(View v) { openSettings(); }
        });
        gear.setBackground(Theme.box(c, Theme.CARD, Theme.BORDER, 19, 1));
        add(top, gear, 0.5f, 38);
        root.addView(top);

        // Minimal hairline divider
        View div = new View(c);
        div.setBackgroundColor(Theme.BORDER);
        LinearLayout.LayoutParams divP = new LinearLayout.LayoutParams(-1, 1);
        divP.setMargins(Theme.dp(c, 4), Theme.dp(c, 10), Theme.dp(c, 4), Theme.dp(c, 2));
        root.addView(div, divP);

        // Crisp uppercase hardware status line
        status = Theme.bold(c, "", 10.5f, Theme.MUTED);
        status.setGravity(Gravity.CENTER);
        status.setMaxLines(2);
        status.setLetterSpacing(0.08f);
        root.addView(status, new LinearLayout.LayoutParams(-1, Theme.dp(c, 28)));

        // Tactile circular hold-to-talk button + LED dot-matrix waveform bar
        mic = new MicView(c);
        mic.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) { v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS); begin(); }
                else if (a == MotionEvent.ACTION_UP) finish();
                else if (a == MotionEvent.ACTION_CANCEL) cancel();
                return true;
            }
        });
        root.addView(mic, new LinearLayout.LayoutParams(-1, Theme.dp(c, 92)));

        // Clean dark rounded-square utility key row
        LinearLayout bottom = new LinearLayout(c);
        LinearLayout.LayoutParams bottomP = new LinearLayout.LayoutParams(-1, -2);
        bottomP.topMargin = Theme.dp(c, 6);
        add(bottom, key("ABC", 12.5f, new View.OnClickListener() {
            public void onClick(View v) { switchBack(); }
        }), 1.0f, 44);
        add(bottom, key(",", 17, typing(",")), 0.65f, 44);
        add(bottom, key("space", 12.5f, typing(" ")), 2.5f, 44);
        add(bottom, key(".", 17, typing(".")), 0.65f, 44);
        TextView delete = key("\u232B", 18, null);
        final Runnable repeat = new Runnable() {
            public void run() {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
                main.postDelayed(this, 60);
            }
        };
        delete.setOnTouchListener(new View.OnTouchListener() {
            public boolean onTouch(View v, MotionEvent e) {
                int a = e.getActionMasked();
                if (a == MotionEvent.ACTION_DOWN) {
                    sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL);
                    main.postDelayed(repeat, 400);
                } else if (a == MotionEvent.ACTION_UP || a == MotionEvent.ACTION_CANCEL) main.removeCallbacks(repeat);
                return true;
            }
        });
        add(bottom, delete, 0.95f, 44);
        add(bottom, key("\u23CE", 18, new View.OnClickListener() {
            public void onClick(View v) { enter(); }
        }), 0.95f, 44);
        root.addView(bottom, bottomP);

        paintChips();
        say("HOLD TO SPEAK");
        return root;
    }

    private TextView key(String text, float sp, View.OnClickListener click) {
        TextView t = Theme.label(this, text, sp, Theme.INK);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Theme.box(this, Theme.CARD, Theme.BORDER, 10, 1));
        if (click != null) t.setOnClickListener(click);
        return t;
    }

    private void add(LinearLayout row, View v, float weight, int height) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, Theme.dp(this, height), weight);
        p.setMargins(Theme.dp(this, 3), 0, Theme.dp(this, 3), 0);
        row.addView(v, p);
    }

    private View.OnClickListener typing(final String s) {
        return new View.OnClickListener() {
            public void onClick(View v) {
                InputConnection ic = getCurrentInputConnection();
                if (ic != null) ic.commitText(s, 1);
            }
        };
    }

    private void paintChips() {
        int chosen = Store.output(this);
        for (int i = 0; i < 3; i++) {
            boolean active = i == chosen;
            chipFrames[i].setBackground(Theme.box(this,
                    active ? Theme.CARD_HIGH : Theme.CARD,
                    active ? Theme.RED : Theme.BORDER,
                    19, active ? 1.2f : 1f));
            chipLabels[i].setTextColor(active ? Theme.INK : Theme.MUTED);
            chipDots[i].setVisibility(active ? View.VISIBLE : View.INVISIBLE);
        }
    }

    private void say(String s) { if (status != null) status.setText(s); }

    private void openSettings() {
        startActivity(new Intent(this, SettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    @SuppressWarnings("deprecation")
    private void switchBack() {
        InputMethodManager m = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (!m.switchToLastInputMethod(getWindow().getWindow().getAttributes().token)) m.showInputMethodPicker();
    }

    private void enter() {
        EditorInfo e = getCurrentInputEditorInfo();
        InputConnection ic = getCurrentInputConnection();
        if (e == null || ic == null) return;
        int action = e.imeOptions & EditorInfo.IME_MASK_ACTION;
        if ((e.imeOptions & EditorInfo.IME_FLAG_NO_ENTER_ACTION) == 0
                && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED)
            ic.performEditorAction(action);
        else sendKeyChar('\n');
    }

    private static boolean password(EditorInfo e) {
        if (e == null) return false;
        int kind = e.inputType & InputType.TYPE_MASK_CLASS, v = e.inputType & InputType.TYPE_MASK_VARIATION;
        if (kind == InputType.TYPE_CLASS_NUMBER) return v == InputType.TYPE_NUMBER_VARIATION_PASSWORD;
        return kind == InputType.TYPE_CLASS_TEXT && (v == InputType.TYPE_TEXT_VARIATION_PASSWORD
                || v == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD || v == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD);
    }

    private void begin() {
        if (recording || busy) return;
        if (password(getCurrentInputEditorInfo())) { say("DISABLED IN PASSWORD FIELDS"); return; }
        if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            say("ALLOW MICROPHONE IN SETTINGS"); openSettings(); return;
        }
        if (Store.key(this).length() == 0) { say("ADD GROQ API KEY IN SETTINGS"); openSettings(); return; }
        int min = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT);
        try {
            recorder = new AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, RATE,
                    AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, Math.max(min, 6400) * 2);
            recorder.startRecording();
            if (recorder.getRecordingState() != AudioRecord.RECORDSTATE_RECORDING) throw new IllegalStateException();
        } catch (RuntimeException e) {
            if (recorder != null) recorder.release();
            recorder = null;
            say("MICROPHONE UNAVAILABLE");
            Stats.error(this, "mic");
            return;
        }
        final AudioRecord source = recorder;
        final ByteArrayOutputStream sink = pcm = new ByteArrayOutputStream();
        recording = true;
        started = SystemClock.elapsedRealtime();
        mic.setState(MicView.LISTENING);
        say("LISTENING\u2026");
        reader = new Thread() {
            public void run() {
                byte[] b = new byte[3200];
                while (recording) {
                    int n = source.read(b, 0, b.length);
                    if (n <= 0) break;
                    sink.write(b, 0, n);
                    int peak = 0;
                    for (int i = 0; i + 1 < n; i += 2)
                        peak = Math.max(peak, Math.abs((int) (short) ((b[i] & 255) | (b[i + 1] << 8))));
                    mic.level = (float) Math.min(1, Math.sqrt(peak / 16000.0));
                    if (sink.size() >= LIMIT) {
                        main.post(new Runnable() { public void run() { if (pcm == sink) finish(); } });
                        break;
                    }
                }
            }
        };
        reader.start();
    }

    private byte[] stop() {
        recording = false;
        try { recorder.stop(); } catch (RuntimeException ignored) { }
        try { reader.join(1000); } catch (InterruptedException ignored) { }
        recorder.release();
        recorder = null;
        byte[] data = pcm.toByteArray();
        pcm = null;
        return data;
    }

    private void cancel() {
        if (!recording) return;
        stop();
        mic.setState(MicView.IDLE);
        say("CANCELLED");
    }

    private void finish() {
        if (!recording) return;
        final byte[] data = stop();
        if (SystemClock.elapsedRealtime() - started < 400 || Groq.silent(data)) {
            mic.setState(MicView.IDLE);
            say("NOTHING HEARD \u00B7 HOLD TO SPEAK");
            return;
        }
        busy = true;
        mic.setState(MicView.WORKING);
        say("WRITING\u2026");
        final int seconds = data.length / (RATE * 2), target = field, output = Store.output(this), style = Store.style(this);
        final String key = Store.key(this), words = Store.words(this).trim();
        new Thread() {
            public void run() {
                String text = "", note = "", problem = "";
                try {
                    text = Groq.transcribe(key, Groq.wav(data), output, words);
                    if (text.length() > 0 && Groq.needsEditing(output, style)) {
                        try { text = Groq.polish(key, text, output, style, words); }
                        catch (Exception e) { note = "Typed without AI cleanup: " + e.getMessage(); problem = "edit-" + code(e); }
                    }
                    if (text.length() == 0) note = "NOTHING HEARD";
                } catch (java.net.UnknownHostException e) {
                    note = "NO INTERNET CONNECTION";
                    problem = "nonet";
                } catch (Exception e) {
                    note = e.getMessage() == null ? "SOMETHING WENT WRONG" : e.getMessage();
                    problem = code(e);
                }
                final String result = text, message = note;
                if (problem.length() > 0) Stats.error(BoliKeyboard.this, problem);
                if (result.length() > 0) Stats.dictation(BoliKeyboard.this, seconds, output, style);
                main.post(new Runnable() { public void run() { deliver(result, message, target); } });
            }
        }.start();
    }

    private static String code(Exception e) {
        String m = String.valueOf(e.getMessage());
        if (m.startsWith("Groq rejected")) return "badkey";
        if (m.startsWith("Free limit")) return "limit";
        if (m.matches("(?s)Groq error \\d{3}.*")) return "http" + m.substring(11, 14);
        return e.getClass().getSimpleName();
    }

    private void checkUpdate() {
        if (System.currentTimeMillis() - Stats.prefs(this).getLong("checked", 0) < 12 * 60 * 60 * 1000L) return;
        new Thread() { public void run() { Stats.checkUpdate(BoliKeyboard.this); } }.start();
    }

    private void deliver(String text, String note, int target) {
        busy = false;
        mic.setState(MicView.IDLE);
        if (text.length() == 0) { say(note); return; }
        InputConnection ic = getCurrentInputConnection();
        if (target == field && ic != null && ic.commitText(text, 1)) {
            say(note.length() > 0 ? note : "DONE \u00B7 HOLD TO SPEAK");
        } else {
            ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Boli", text));
            say("COPIED \u00B7 LONG-PRESS TO PASTE");
        }
    }

    @Override public void onStartInput(EditorInfo info, boolean restarting) {
        super.onStartInput(info, restarting);
        if (!restarting) field++;
    }

    @Override public void onStartInputView(EditorInfo info, boolean restarting) {
        super.onStartInputView(info, restarting);
        paintChips();
        checkUpdate();
        if (!recording && !busy && Stats.updateReady(this)) say("UPDATE READY \u00B7 TAP \u2699");
    }

    @Override public void onFinishInput() { field++; super.onFinishInput(); }

    @Override public void onFinishInputView(boolean finishing) {
        cancel();
        super.onFinishInputView(finishing);
    }

    @Override public boolean onEvaluateFullscreenMode() { return false; }

    @Override public void onDestroy() {
        cancel();
        super.onDestroy();
    }
}
