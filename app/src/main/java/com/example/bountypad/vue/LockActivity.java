package com.example.bountypad.vue;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.bountypad.R;
import com.example.bountypad.security.PinManager;
import com.google.android.material.textfield.TextInputLayout;

/** Ecran de verrouillage : creation du PIN au premier lancement, puis verification (avec delai anti force brute). */
public class LockActivity extends AppCompatActivity {

    private PinManager pinManager;
    private EditText etPin, etPinConfirm;
    private TextInputLayout tilPinConfirm;
    private TextView tvLockTitle, tvLockMessage;
    private Button btnUnlock;
    private CountDownTimer timer;
    private boolean creating;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock);

        etPin = findViewById(R.id.etPin);
        etPinConfirm = findViewById(R.id.etPinConfirm);
        tilPinConfirm = findViewById(R.id.tilPinConfirm);
        tvLockTitle = findViewById(R.id.tvLockTitle);
        tvLockMessage = findViewById(R.id.tvLockMessage);
        btnUnlock = findViewById(R.id.btnUnlock);

        pinManager = new PinManager(this);
        creating = !pinManager.hasPin();
        if (creating) {
            tvLockTitle.setText("Créez un code PIN (4 à 8 chiffres) pour protéger vos rapports");
            tilPinConfirm.setVisibility(View.VISIBLE);
        } else {
            tvLockTitle.setText("Entrez votre code PIN");
        }
        btnUnlock.setOnClickListener(v -> onValidate());
    }

    @Override
    protected void onResume() {
        super.onResume();
        startLockCountdownIfNeeded();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (timer != null) timer.cancel();
    }

    private void onValidate() {
        String pin = etPin.getText().toString();
        if (creating) {
            if (!pin.matches("\\d{4,8}")) {
                tvLockMessage.setText("Le PIN doit contenir 4 à 8 chiffres.");
                return;
            }
            if (!pin.equals(etPinConfirm.getText().toString())) {
                tvLockMessage.setText("Les deux PIN ne correspondent pas.");
                return;
            }
            pinManager.setPin(pin);
            openHome();
        } else if (pinManager.verify(pin)) {
            openHome();
        } else {
            etPin.setText("");
            if (pinManager.remainingLockMs() > 0) {
                startLockCountdownIfNeeded();
            } else {
                int left = pinManager.attemptsBeforeLock();
                tvLockMessage.setText("PIN incorrect. " + left + " essai(s) avant blocage temporaire.");
            }
        }
    }

    /** Pendant un blocage, desactive le bouton et affiche le temps restant. */
    private void startLockCountdownIfNeeded() {
        if (creating) return;
        long left = pinManager.remainingLockMs();
        if (left <= 0) {
            btnUnlock.setEnabled(true);
            return;
        }
        btnUnlock.setEnabled(false);
        if (timer != null) timer.cancel();
        timer = new CountDownTimer(left, 1000) {
            @Override public void onTick(long ms) {
                tvLockMessage.setText("Trop d'essais. Réessayez dans " + (ms / 1000 + 1) + " s.");
            }
            @Override public void onFinish() {
                btnUnlock.setEnabled(true);
                tvLockMessage.setText("");
            }
        }.start();
    }

    private void openHome() {
        startActivity(new Intent(LockActivity.this, HomeActivity.class));
        finish();
    }
}
