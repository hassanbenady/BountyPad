package com.example.bountypad.vue;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bountypad.R;

/** Ecran d'accueil anime : logo, nom, barre de chargement, puis ouverture de l'ecran de verrouillage. */
public class SplashActivity extends AppCompatActivity {

    private static final int DURATION_MS = 2400;
    private static final String[] STEPS = {
            "> chargement des programmes...",
            "> préparation du périmètre...",
            "> ouverture du coffre...",
            "> prêt."};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean done;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        v(R.id.ivLogo).setAlpha(0f);
        v(R.id.ivLogo).setScaleX(0.55f);
        v(R.id.ivLogo).setScaleY(0.55f);
        v(R.id.tvName).setAlpha(0f);
        v(R.id.tvTag).setAlpha(0f);

        // logo : apparition avec petit rebond
        v(R.id.ivLogo).animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(750)
                .setInterpolator(new OvershootInterpolator(1.6f)).start();
        // nom puis slogan
        v(R.id.tvName).animate().alpha(1f).setStartDelay(450).setDuration(600).start();
        v(R.id.tvTag).animate().alpha(1f).setStartDelay(850).setDuration(600).start();

        // halo qui pulse
        ObjectAnimator pulse = ObjectAnimator.ofPropertyValuesHolder(v(R.id.ivGlow),
                android.animation.PropertyValuesHolder.ofFloat("scaleX", 0.85f, 1.15f),
                android.animation.PropertyValuesHolder.ofFloat("scaleY", 0.85f, 1.15f),
                android.animation.PropertyValuesHolder.ofFloat("alpha", 0.55f, 1f));
        pulse.setDuration(1100);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.setRepeatMode(ValueAnimator.REVERSE);
        pulse.setInterpolator(new AccelerateDecelerateInterpolator());
        pulse.start();

        // barre de chargement + messages
        final ProgressBar pb = findViewById(R.id.pbSplash);
        final TextView tvStatus = findViewById(R.id.tvStatus);
        ValueAnimator bar = ValueAnimator.ofInt(0, 100);
        bar.setDuration(DURATION_MS);
        bar.setInterpolator(new DecelerateInterpolator(1.2f));
        bar.addUpdateListener(a -> {
            int v = (int) a.getAnimatedValue();
            pb.setProgress(v);
            tvStatus.setText(STEPS[Math.min(STEPS.length - 1, v * STEPS.length / 100)]);
        });
        bar.start();

        handler.postDelayed(this::next, DURATION_MS + 300);
    }

    private android.view.View v(int id) { return findViewById(id); }

    private void next() {
        if (done || isFinishing()) return;
        done = true;
        startActivity(new Intent(this, LockActivity.class));
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
