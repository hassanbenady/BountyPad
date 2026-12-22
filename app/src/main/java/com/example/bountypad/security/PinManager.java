package com.example.bountypad.security;

import android.content.Context;
import android.content.SharedPreferences;

import java.security.MessageDigest;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Stocke le code PIN sous forme hachee (PBKDF2 + sel aleatoire) dans SharedPreferences.
 * Le PIN n'est jamais enregistre en clair. Les echecs consecutifs declenchent un delai d'attente.
 */
public class PinManager {

    private static final String PREFS = "bountypad_security";
    private static final String KEY_HASH = "pin_hash";
    private static final String KEY_SALT = "pin_salt";
    private static final String KEY_FAILS = "pin_fails";
    private static final String KEY_LOCK_UNTIL = "pin_lock_until";
    private static final int ITERATIONS = 10000;

    private final SharedPreferences prefs;

    public PinManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean hasPin() { return prefs.contains(KEY_HASH); }

    public void setPin(String pin) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        prefs.edit()
                .putString(KEY_SALT, toHex(salt))
                .putString(KEY_HASH, toHex(hash(pin, salt)))
                .putInt(KEY_FAILS, 0)
                .putLong(KEY_LOCK_UNTIL, 0)
                .apply();
    }

    /** Temps restant (ms) avant de pouvoir reessayer, 0 si aucun blocage. */
    public long remainingLockMs() {
        long left = prefs.getLong(KEY_LOCK_UNTIL, 0) - System.currentTimeMillis();
        return Math.max(0, left);
    }

    /** Verifie le PIN. Retourne false aussi pendant un blocage (sans compter un echec de plus). */
    public boolean verify(String pin) {
        if (remainingLockMs() > 0) return false;
        String saltHex = prefs.getString(KEY_SALT, null);
        String hashHex = prefs.getString(KEY_HASH, null);
        if (saltHex == null || hashHex == null) return false;
        byte[] expected = fromHex(hashHex);
        byte[] actual = hash(pin, fromHex(saltHex));
        boolean ok = MessageDigest.isEqual(expected, actual);   // comparaison a temps constant
        if (ok) {
            prefs.edit().putInt(KEY_FAILS, 0).putLong(KEY_LOCK_UNTIL, 0).apply();
        } else {
            int fails = prefs.getInt(KEY_FAILS, 0) + 1;
            prefs.edit()
                    .putInt(KEY_FAILS, fails)
                    .putLong(KEY_LOCK_UNTIL, System.currentTimeMillis() + LockoutPolicy.delayMs(fails))
                    .apply();
        }
        return ok;
    }

    /** Nombre d'essais restants avant le prochain blocage. */
    public int attemptsBeforeLock() {
        return Math.max(0, LockoutPolicy.FREE_ATTEMPTS - prefs.getInt(KEY_FAILS, 0));
    }

    private byte[] hash(String pin, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new RuntimeException("Hachage du PIN impossible", e);
        }
    }

    private static String toHex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    private static byte[] fromHex(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++)
            out[i] = (byte) Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16);
        return out;
    }
}
