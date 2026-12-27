package com.theyogeshji.boli;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;
import org.json.JSONObject;

/**
 * Usage counts (only after the user says yes) and the update check.
 * Never sends audio, typed text, special words or the API key.
 */
final class Stats {
    static final String VERSION = "1.2";
    private static final String BASE = "https://firestore.googleapis.com/v1/projects/theboli/databases/(default)/documents/";
    // Public web key. Access is limited by the Firestore rules.
    private static final String KEY = "AIzaSyDw9lcegf8lnGaxModCvXVOxkHk3sd_5vQ";
    static final String NOTICE = "Share usage counts to help improve Boli?\n\n"
            + "Sent: a random ID, app version, phone model, Android version, the dates and hours you use Boli, "
            + "number of dictations and seconds spoken, which output and writing style you pick, and error or crash types.\n\n"
            + "Never sent: your voice, your text, special words or your API key.\n\n"
            + "Stored in Google Firebase, seen by the developer. Google also receives your IP address. "
            + "Only for people 18 or older. Off unless you agree, and you can switch it off any time. "
            + "To have your record deleted, send your ID to @theyogeshji on Instagram.";

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("boli_stats", Context.MODE_PRIVATE); }
    static boolean asked(Context c) { return prefs(c).contains("share"); }
    static boolean sharing(Context c) { return prefs(c).getBoolean("share", false); }

    static synchronized String id(Context c) {
        String id = prefs(c).getString("id", null);
        if (id == null) {
            id = UUID.randomUUID().toString().replace("-", "");
            prefs(c).edit().putString("id", id).apply();
        }
        return id;
    }

    static void setSharing(Context c, boolean on) {
        prefs(c).edit().putBoolean("share", on).apply();
        if (on) { touch(c, prefs(c).edit()); upload(c); }
    }

    private static String today() { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date()); }

    private static synchronized void touch(Context c, SharedPreferences.Editor e) {
        SharedPreferences p = prefs(c);
        String day = today(), days = p.getString("days", "");
        if (!p.contains("firstSeen")) e.putString("firstSeen", day);
        if (!day.equals(p.getString("lastSeen", ""))) e.putString("lastSeen", day).putInt("activeDays", p.getInt("activeDays", 0) + 1);
        if (!days.contains(day)) {
            days = days.length() == 0 ? day : days + "," + day;
            if (days.length() > 659) days = days.substring(days.length() - 659); // newest 60 dates
            e.putString("days", days);
        }
        e.apply();
    }

    private static void add(SharedPreferences p, SharedPreferences.Editor e, String key, int n) {
        e.putInt(key, p.getInt(key, 0) + n);
    }

    static synchronized void dictation(Context c, int seconds, int output, int style) {
        if (!sharing(c)) return;
        SharedPreferences p = prefs(c);
        SharedPreferences.Editor e = p.edit();
        add(p, e, "dictations", 1);
        add(p, e, "seconds", seconds);
        add(p, e, new String[] { "english", "hindi", "hinglish" }[output], 1);
        add(p, e, new String[] { "clean", "formal", "off" }[style], 1);
        add(p, e, "hour" + Integer.parseInt(new SimpleDateFormat("H", Locale.US).format(new Date())), 1);
        touch(c, e);
        upload(c);
    }

    /** "code" is a short fixed label such as nonet or http429, never an error message. */
    static synchronized void error(Context c, String code) {
        if (!sharing(c)) return;
        SharedPreferences p = prefs(c);
        SharedPreferences.Editor e = p.edit();
        add(p, e, "errors", 1);
        e.putString("lastError", code);
        touch(c, e);
        upload(c);
    }

    static void crash(Context c, Throwable t) {
        if (!sharing(c)) return;
        while (t.getCause() != null) t = t.getCause();
        String where = "crash " + t.getClass().getSimpleName();
        for (StackTraceElement f : t.getStackTrace())
            if (f.getClassName().startsWith("com.theyogeshji")) { where += " at " + f.getFileName() + ":" + f.getLineNumber(); break; }
        // saved now, uploaded with the next send
        prefs(c).edit().putInt("crashes", prefs(c).getInt("crashes", 0) + 1).putString("lastError", where).commit();
    }

    private static String clean(String s) {
        s = s.replaceAll("[^A-Za-z0-9 ._:,()+-]", "");
        return s.length() > 80 ? s.substring(0, 80) : s;
    }

    static String body(SharedPreferences p, String device, String os) throws org.json.JSONException {
        JSONObject f = new JSONObject();
        String[] texts = { "firstSeen", p.getString("firstSeen", ""), "lastSeen", p.getString("lastSeen", ""),
                "platform", "android", "version", VERSION, "device", clean(device), "os", clean(os),
                "lastError", clean(p.getString("lastError", "")), "days", p.getString("days", "") };
        for (int i = 0; i < texts.length; i += 2) f.put(texts[i], new JSONObject().put("stringValue", texts[i + 1]));
        for (String k : new String[] { "activeDays", "dictations", "seconds", "english", "hindi", "hinglish",
                "clean", "formal", "off", "errors", "crashes" })
            f.put(k, new JSONObject().put("integerValue", String.valueOf(p.getInt(k, 0))));
        StringBuilder hours = new StringBuilder();
        for (int i = 0; i < 24; i++) hours.append(i == 0 ? "" : ",").append(p.getInt("hour" + i, 0));
        f.put("hours", new JSONObject().put("stringValue", hours.toString()));
        return new JSONObject().put("fields", f).toString();
    }

    private static void upload(Context context) {
        final Context c = context.getApplicationContext();
        new Thread() { public void run() { send(c); } }.start();
    }

    private static synchronized void send(Context c) {
        HttpURLConnection h = null;
        try {
            h = (HttpURLConnection) new URL(BASE + "installs/" + id(c) + "?key=" + KEY).openConnection();
            h.setRequestMethod("PATCH");
            h.setRequestProperty("Content-Type", "application/json");
            h.setConnectTimeout(8000);
            h.setReadTimeout(8000);
            h.setDoOutput(true);
            OutputStream out = h.getOutputStream();
            out.write(body(prefs(c), android.os.Build.MANUFACTURER + " " + android.os.Build.MODEL,
                    "Android " + android.os.Build.VERSION.RELEASE).getBytes("UTF-8"));
            out.close();
            h.getResponseCode();
        } catch (Exception ignored) {
            // counts stay on the phone and go with the next send
        } finally {
            if (h != null) h.disconnect();
        }
    }

    static boolean newer(String latest, String mine) {
        try { return new BigDecimal(latest.trim()).compareTo(new BigDecimal(mine.trim())) > 0; }
        catch (NumberFormatException e) { return false; }
    }

    /** Reads the public "latest version" note from the dashboard. Call off the main thread. */
    static void checkUpdate(Context c) {
        HttpURLConnection h = null;
        try {
            h = (HttpURLConnection) new URL(BASE + "app/android?key=" + KEY).openConnection();
            h.setConnectTimeout(8000);
            h.setReadTimeout(8000);
            int code = h.getResponseCode();
            String version = "", link = "", message = "";
            if (code == 200) {
                InputStream in = h.getInputStream();
                ByteArrayOutputStream buf = new ByteArrayOutputStream();
                byte[] b = new byte[4096];
                for (int n; (n = in.read(b)) > 0 && buf.size() < 20000; ) buf.write(b, 0, n);
                in.close();
                JSONObject f = new JSONObject(buf.toString("UTF-8")).getJSONObject("fields");
                version = field(f, "version");
                link = field(f, "link");
                message = field(f, "message");
            } else if (code != 404) return;
            prefs(c).edit().putString("newVersion", version).putString("newLink", link).putString("newMessage", message)
                    .putLong("checked", System.currentTimeMillis()).apply();
        } catch (Exception ignored) {
        } finally {
            if (h != null) h.disconnect();
        }
    }

    private static String field(JSONObject f, String name) {
        JSONObject x = f.optJSONObject(name);
        return x == null ? "" : x.optString("stringValue", "");
    }

    static boolean updateReady(Context c) {
        return newer(prefs(c).getString("newVersion", ""), VERSION) && prefs(c).getString("newLink", "").startsWith("https://");
    }
}
