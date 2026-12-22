package com.example.bountypad.security;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/** Preferences de l'application : verrouillage automatique, blocage des captures, theme. */
public class SettingsManager {

    public static final int THEME_SYSTEM = 0, THEME_LIGHT = 1, THEME_DARK = 2;

    private static final String PREFS = "bountypad_settings";
    private static final String KEY_AUTOLOCK = "autolock_seconds";
    private static final String KEY_SECURE = "secure_screen";
    private static final String KEY_THEME = "theme";

    private final SharedPreferences prefs;

    public SettingsManager(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public int getAutoLockSeconds() { return prefs.getInt(KEY_AUTOLOCK, 60); }
    public void setAutoLockSeconds(int s) { prefs.edit().putInt(KEY_AUTOLOCK, s).apply(); }

    public boolean isSecureScreen() { return prefs.getBoolean(KEY_SECURE, true); }
    public void setSecureScreen(boolean on) { prefs.edit().putBoolean(KEY_SECURE, on).apply(); }

    public int getTheme() { return prefs.getInt(KEY_THEME, THEME_DARK); }
    public void setTheme(int theme) { prefs.edit().putInt(KEY_THEME, theme).apply(); }

    public void applyTheme() {
        switch (getTheme()) {
            case THEME_LIGHT: AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO); break;
            case THEME_DARK:  AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES); break;
            default:          AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }
}
