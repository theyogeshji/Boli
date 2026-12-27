package com.theyogeshji.boli;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/** Settings. The API key is encrypted with a key held by the Android Keystore. */
final class Store {
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("boli", Context.MODE_PRIVATE); }
    static int output(Context c) { return prefs(c).getInt("output", Groq.HINGLISH); }
    static int style(Context c) { return prefs(c).getInt("style", Groq.CLEAN); }
    static String words(Context c) { return prefs(c).getString("words", "Auris Song, Behavior Vault, CapCut"); }

    private static SecretKey secret() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (!ks.containsAlias("boli")) {
            KeyGenerator g = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            g.init(new KeyGenParameterSpec.Builder("boli", KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build());
            g.generateKey();
        }
        return (SecretKey) ks.getKey("boli", null);
    }

    static boolean saveKey(Context c, String key) {
        try {
            Cipher x = Cipher.getInstance("AES/GCM/NoPadding");
            x.init(Cipher.ENCRYPT_MODE, secret());
            byte[] data = x.doFinal(key.getBytes("UTF-8"));
            prefs(c).edit().putString("iv", Base64.encodeToString(x.getIV(), Base64.NO_WRAP))
                    .putString("key", Base64.encodeToString(data, Base64.NO_WRAP)).apply();
            return true;
        } catch (Exception e) { return false; }
    }

    static String key(Context c) {
        try {
            Cipher x = Cipher.getInstance("AES/GCM/NoPadding");
            x.init(Cipher.DECRYPT_MODE, secret(), new GCMParameterSpec(128, Base64.decode(prefs(c).getString("iv", ""), Base64.NO_WRAP)));
            return new String(x.doFinal(Base64.decode(prefs(c).getString("key", ""), Base64.NO_WRAP)), "UTF-8");
        } catch (Exception e) { return ""; }
    }
}
