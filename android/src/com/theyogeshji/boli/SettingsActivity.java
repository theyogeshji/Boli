package com.theyogeshji.boli;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/** Tactile Signal Hardware setup & preferences screen (zero external libraries). */
public class SettingsActivity extends Activity {
    private LinearLayout page;
    private EditText keyBox, wordsBox;
    private TextView keyBadge, micBadge, micAction;
    private TextView[] outputBtns = new TextView[3];
    private TextView[] styleBtns = new TextView[3];
    private Switch share;
    private boolean offered;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        getWindow().setStatusBarColor(Theme.BACK);
        getWindow().setNavigationBarColor(Theme.BACK);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Theme.BACK);
        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        int pad = Theme.dp(this, 18);
        page.setPadding(pad, Theme.dp(this, 24), pad, Theme.dp(this, 28));
        scroll.addView(page);

        // Minimal centered header: BOLI. + tagline
        TextView brand = Theme.brand(this, 30);
        brand.setGravity(Gravity.CENTER);
        page.addView(brand);
        TextView tag = Theme.label(this, "Hold. Speak. Let go.", 13, Theme.MUTED);
        tag.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams tagP = new LinearLayout.LayoutParams(-1, -2);
        tagP.bottomMargin = Theme.dp(this, 22);
        page.addView(tag, tagP);

        // ---- Step 01: GROQ API KEY ----
        LinearLayout c1 = card();
        LinearLayout r1 = row();
        r1.addView(stepTitle("01  GROQ API KEY"), new LinearLayout.LayoutParams(0, -2, 1f));
        keyBadge = statusBadge("", Theme.GREEN);
        r1.addView(keyBadge);
        c1.addView(r1);

        LinearLayout keyRow = row();
        keyRow.setPadding(0, Theme.dp(this, 10), 0, 0);
        keyBox = input("Paste key from console.groq.com/keys");
        keyBox.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout.LayoutParams kbP = new LinearLayout.LayoutParams(0, -2, 1f);
        kbP.rightMargin = Theme.dp(this, 8);
        keyRow.addView(keyBox, kbP);

        TextView saveBtn = pillBtn("SAVE", Theme.RED, Theme.INK, new View.OnClickListener() {
            public void onClick(View v) {
                String k = keyBox.getText().toString().trim();
                if (k.length() == 0) { toast("Paste a key first."); return; }
                if (!Store.saveKey(SettingsActivity.this, k)) { toast("Could not save the key."); return; }
                keyBox.setText("");
                keyBox.setHint("Key saved. Paste to replace.");
                refresh();
                toast("Key saved.");
            }
        });
        keyRow.addView(saveBtn, new LinearLayout.LayoutParams(Theme.dp(this, 76), Theme.dp(this, 42)));
        c1.addView(keyRow);
        page.addView(c1, cardMargin());

        // ---- Step 02: MICROPHONE ----
        LinearLayout c2 = card();
        LinearLayout r2 = row();
        r2.addView(stepTitle("02  MICROPHONE"), new LinearLayout.LayoutParams(0, -2, 1f));
        micBadge = statusBadge("ALLOWED", Theme.GREEN);
        r2.addView(micBadge);
        micAction = pillBtn("ALLOW", Theme.RED, Theme.INK, new View.OnClickListener() {
            public void onClick(View v) { requestPermissions(new String[] { Manifest.permission.RECORD_AUDIO }, 1); }
        });
        r2.addView(micAction, new LinearLayout.LayoutParams(Theme.dp(this, 84), Theme.dp(this, 32)));
        c2.addView(r2);
        page.addView(c2, cardMargin());

        // ---- Step 03: KEYBOARD ----
        LinearLayout c3 = card();
        LinearLayout r3 = row();
        r3.addView(stepTitle("03  KEYBOARD"), new LinearLayout.LayoutParams(0, -2, 1f));
        TextView enableBtn = outlineBtn("ENABLE", new View.OnClickListener() {
            public void onClick(View v) { startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)); }
        });
        LinearLayout.LayoutParams ebP = new LinearLayout.LayoutParams(Theme.dp(this, 82), Theme.dp(this, 32));
        ebP.rightMargin = Theme.dp(this, 6);
        r3.addView(enableBtn, ebP);
        TextView pickBtn = outlineBtn("SELECT", new View.OnClickListener() {
            public void onClick(View v) { ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).showInputMethodPicker(); }
        });
        r3.addView(pickBtn, new LinearLayout.LayoutParams(Theme.dp(this, 82), Theme.dp(this, 32)));
        c3.addView(r3);
        page.addView(c3, cardMargin());

        // ---- Segmented OUTPUT & STYLE card ----
        LinearLayout prefsCard = card();
        prefsCard.addView(stepTitle("OUTPUT"));
        prefsCard.addView(segmentedRow("output", new String[] { "English", "\u0939\u093F\u0928\u094D\u0926\u0940", "Hinglish" }, outputBtns));
        TextView stLabel = stepTitle("WRITING STYLE");
        stLabel.setPadding(0, Theme.dp(this, 14), 0, 0);
        prefsCard.addView(stLabel);
        prefsCard.addView(segmentedRow("style", new String[] { "Clean", "Formal", "Off" }, styleBtns));
        page.addView(prefsCard, cardMargin());

        // ---- Special words ----
        LinearLayout wordsCard = card();
        wordsCard.addView(stepTitle("SPECIAL WORDS (COMMAS)"));
        wordsBox = input("Names and brands");
        wordsBox.setText(Store.words(this));
        LinearLayout.LayoutParams wbP = new LinearLayout.LayoutParams(-1, -2);
        wbP.topMargin = Theme.dp(this, 8);
        wordsCard.addView(wordsBox, wbP);
        page.addView(wordsCard, cardMargin());

        // ---- Try it here ----
        LinearLayout tryCard = card();
        tryCard.addView(stepTitle("TRY IT HERE"));
        EditText tryBox = input("Tap here, then hold the Boli button");
        tryBox.setMinLines(2);
        LinearLayout.LayoutParams tbP = new LinearLayout.LayoutParams(-1, -2);
        tbP.topMargin = Theme.dp(this, 8);
        tryCard.addView(tryBox, tbP);
        TextView note = Theme.label(this, "Audio and text go to Groq for transcription and cleanup.", 11, Theme.MUTED);
        note.setPadding(0, Theme.dp(this, 8), 0, 0);
        tryCard.addView(note);
        page.addView(tryCard, cardMargin());

        // ---- Usage counts card ----
        LinearLayout shareCard = card();
        share = new Switch(this);
        share.setText("Share anonymous usage counts");
        share.setTextColor(Theme.INK);
        share.setTextSize(13.5f);
        share.setChecked(Stats.sharing(this));
        share.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            public void onCheckedChanged(CompoundButton b, boolean on) {
                if (on != Stats.sharing(SettingsActivity.this)) {
                    if (on) askToShare(); else Stats.setSharing(SettingsActivity.this, false);
                }
            }
        });
        shareCard.addView(share, new LinearLayout.LayoutParams(-1, Theme.dp(this, 36)));
        page.addView(shareCard, cardMargin());

        TextView about = Theme.label(this, "Version " + Stats.VERSION + "  \u00B7  ID: " + Stats.id(this), 11, Theme.MUTED);
        about.setGravity(Gravity.CENTER);
        about.setTextIsSelectable(true);
        LinearLayout.LayoutParams abP = new LinearLayout.LayoutParams(-1, -2);
        abP.topMargin = Theme.dp(this, 8);
        page.addView(about, abP);

        setContentView(scroll);
        paintSegments();
        refresh();
        if (!Stats.asked(this)) askToShare();
    }

    private LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(Theme.box(this, Theme.CARD, Theme.BORDER, 14, 1));
        int p = Theme.dp(this, 14);
        l.setPadding(p, p, p, p);
        return l;
    }

    private LinearLayout.LayoutParams cardMargin() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = Theme.dp(this, 10);
        return p;
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER_VERTICAL);
        return r;
    }

    private TextView stepTitle(String s) {
        TextView t = Theme.bold(this, s, 10.5f, Theme.MUTED);
        t.setLetterSpacing(0.08f);
        return t;
    }

    private TextView statusBadge(String s, int color) {
        TextView t = Theme.bold(this, s, 10, color);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Theme.badge(this, color));
        t.setPadding(Theme.dp(this, 10), Theme.dp(this, 5), Theme.dp(this, 10), Theme.dp(this, 5));
        return t;
    }

    private EditText input(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(13.5f);
        e.setTextColor(Theme.INK);
        e.setHintTextColor(0xFF66666E);
        e.setBackground(Theme.box(this, Theme.BACK, Theme.BORDER, 10, 1));
        int p = Theme.dp(this, 12);
        e.setPadding(p, p, p, p);
        return e;
    }

    private TextView pillBtn(String s, int bg, int fg, View.OnClickListener click) {
        TextView t = Theme.bold(this, s, 11, fg);
        t.setGravity(Gravity.CENTER);
        t.setLetterSpacing(0.06f);
        t.setBackground(Theme.round(this, bg, 18));
        t.setOnClickListener(click);
        return t;
    }

    private TextView outlineBtn(String s, View.OnClickListener click) {
        TextView t = Theme.bold(this, s, 10.5f, Theme.INK);
        t.setGravity(Gravity.CENTER);
        t.setLetterSpacing(0.05f);
        t.setBackground(Theme.box(this, Theme.BACK, Theme.BORDER_HIGH, 16, 1));
        t.setOnClickListener(click);
        return t;
    }

    private LinearLayout segmentedRow(final String key, String[] options, TextView[] store) {
        LinearLayout bar = row();
        bar.setBackground(Theme.box(this, Theme.BACK, Theme.BORDER, 18, 1));
        int pad = Theme.dp(this, 3);
        bar.setPadding(pad, pad, pad, pad);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, Theme.dp(this, 40));
        bp.topMargin = Theme.dp(this, 8);
        bar.setLayoutParams(bp);

        for (int i = 0; i < 3; i++) {
            final int choice = i;
            TextView tv = Theme.label(this, options[i], 12.5f, Theme.MUTED);
            tv.setGravity(Gravity.CENTER);
            tv.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    Store.prefs(SettingsActivity.this).edit().putInt(key, choice).apply();
                    paintSegments();
                }
            });
            store[i] = tv;
            bar.addView(tv, new LinearLayout.LayoutParams(0, -1, 1f));
        }
        return bar;
    }

    private void paintSegments() {
        int out = Store.output(this);
        int st = Store.style(this);
        for (int i = 0; i < 3; i++) {
            boolean oa = i == out;
            outputBtns[i].setBackground(oa ? Theme.box(this, Theme.CARD_HIGH, Theme.RED, 15, 1) : null);
            outputBtns[i].setTextColor(oa ? Theme.INK : Theme.MUTED);
            boolean sa = i == st;
            styleBtns[i].setBackground(sa ? Theme.box(this, Theme.CARD_HIGH, Theme.BORDER_HIGH, 15, 1) : null);
            styleBtns[i].setTextColor(sa ? Theme.INK : Theme.MUTED);
        }
    }

    private void askToShare() {
        new AlertDialog.Builder(this).setMessage(Stats.NOTICE).setCancelable(false)
                .setPositiveButton("I agree, share", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) { Stats.setSharing(SettingsActivity.this, true); share.setChecked(true); }
                })
                .setNegativeButton("No thanks", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) { Stats.setSharing(SettingsActivity.this, false); share.setChecked(false); }
                }).show();
    }

    private void offerUpdate() {
        if (offered || isFinishing() || !Stats.updateReady(this)) return;
        offered = true;
        final String link = Stats.prefs(this).getString("newLink", "");
        new AlertDialog.Builder(this)
                .setTitle("Boli " + Stats.prefs(this).getString("newVersion", "") + " is ready")
                .setMessage(Stats.prefs(this).getString("newMessage", ""))
                .setPositiveButton("Update", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface d, int w) {
                        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link))); }
                        catch (Exception e) { toast("Could not open the link."); }
                    }
                })
                .setNegativeButton("Later", null).show();
    }

    private void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

    private void refresh() {
        boolean hasKey = Store.key(this).length() > 0;
        keyBadge.setText(hasKey ? "\u2713 SAVED" : "MISSING");
        keyBadge.setTextColor(hasKey ? Theme.GREEN : Theme.RED);
        keyBadge.setBackground(Theme.badge(this, hasKey ? Theme.GREEN : Theme.RED));
        if (hasKey) keyBox.setHint("Key saved. Paste to replace.");

        boolean hasMic = checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
        micBadge.setVisibility(hasMic ? View.VISIBLE : View.GONE);
        micBadge.setText("\u2713 ALLOWED");
        micAction.setVisibility(hasMic ? View.GONE : View.VISIBLE);
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
        paintSegments();
        new Thread() {
            public void run() {
                Stats.checkUpdate(SettingsActivity.this);
                runOnUiThread(new Runnable() { public void run() { offerUpdate(); } });
            }
        }.start();
    }

    @Override public void onRequestPermissionsResult(int code, String[] names, int[] results) {
        refresh();
        if (results.length > 0 && results[0] != PackageManager.PERMISSION_GRANTED)
            toast("If no prompt appeared, allow the microphone in app settings.");
    }

    @Override protected void onPause() {
        Store.prefs(this).edit().putString("words", wordsBox.getText().toString().replace('\n', ' ')).apply();
        super.onPause();
    }
}
