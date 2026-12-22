package com.example.bountypad;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.WindowManager;

import com.example.bountypad.security.PinManager;
import com.example.bountypad.security.SettingsManager;
import com.example.bountypad.vue.LockActivity;

/**
 * Classe Application : s'applique a tous les ecrans.
 * - verrouille l'application apres un temps passe en arriere-plan
 * - bloque les captures d'ecran (FLAG_SECURE) si l'option est activee
 */
public class BountyPadApp extends Application implements Application.ActivityLifecycleCallbacks {

    private int startedCount = 0;
    private long backgroundAt = -1;

    @Override
    public void onCreate() {
        super.onCreate();
        new SettingsManager(this).applyTheme();
        registerActivityLifecycleCallbacks(this);
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        if (new SettingsManager(this).isSecureScreen()) {
            activity.getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE);
        }
    }

    @Override
    public void onActivityStarted(Activity activity) {
        if (startedCount == 0 && backgroundAt >= 0 && !(activity instanceof LockActivity)
                && new PinManager(this).hasPin()) {
            long elapsed = (SystemClock.elapsedRealtime() - backgroundAt) / 1000;
            if (elapsed >= new SettingsManager(this).getAutoLockSeconds()) {
                Intent intent = new Intent(this, LockActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        }
        startedCount++;
    }

    @Override
    public void onActivityStopped(Activity activity) {
        startedCount--;
        // une rotation d'ecran (changement de configuration) n'est pas un passage en arriere-plan
        if (startedCount == 0 && !activity.isChangingConfigurations()) {
            backgroundAt = SystemClock.elapsedRealtime();
        }
    }

    @Override public void onActivityResumed(Activity activity) {}
    @Override public void onActivityPaused(Activity activity) {}
    @Override public void onActivitySaveInstanceState(Activity activity, Bundle outState) {}
    @Override public void onActivityDestroyed(Activity activity) {}
}
