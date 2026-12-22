package com.example.bountypad.vue;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.AutoCompleteTextView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bountypad.R;
import com.example.bountypad.controller.DashboardController;
import com.example.bountypad.security.PinManager;
import com.example.bountypad.security.SettingsManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/** Parametres : captures d'ecran, verrouillage automatique, PIN, theme, effacement des donnees. */
public class SettingsActivity extends BaseActivity {

    private static final String[] LOCK_L = {"Immédiat", "Après 30 secondes", "Après 1 minute", "Après 5 minutes"};
    private static final int[] LOCK_S = {0, 30, 60, 300};
    private static final String[] THEME_L = {"Suivre le système", "Clair", "Sombre"};

    private SettingsManager settings;
    private PinManager pinManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        setTitle("Paramètres");
        enableBack();

        settings = new SettingsManager(this);
        pinManager = new PinManager(this);

        CompoundButton swSecure = findViewById(R.id.swSecure);
        swSecure.setChecked(settings.isSecureScreen());
        swSecure.setOnCheckedChangeListener((b, checked) -> {
            settings.setSecureScreen(checked);
            if (checked) getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE);
            else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
        });

        final AutoCompleteTextView ddAutoLock = findViewById(R.id.ddAutoLock);
        int lockIndex = 2;
        for (int i = 0; i < LOCK_S.length; i++) if (LOCK_S[i] == settings.getAutoLockSeconds()) lockIndex = i;
        Ui.dropdown(this, ddAutoLock, LOCK_L, lockIndex);
        ddAutoLock.setOnItemClickListener((p, v, position, id) ->
                settings.setAutoLockSeconds(LOCK_S[Ui.indexOf(LOCK_L, ddAutoLock.getText().toString())]));

        final AutoCompleteTextView ddTheme = findViewById(R.id.ddTheme);
        Ui.dropdown(this, ddTheme, THEME_L, settings.getTheme());
        ddTheme.setOnItemClickListener((p, v, position, id) -> {
            settings.setTheme(Ui.indexOf(THEME_L, ddTheme.getText().toString()));
            settings.applyTheme();
        });

        findViewById(R.id.btnChangePin).setOnClickListener(v -> showChangePinDialog());
        findViewById(R.id.btnClearAll).setOnClickListener(v -> confirmClear());
        ((TextView) findViewById(R.id.tvAbout)).setText("BountyPad 1.0\nProjet Développement mobile - LSI3, FSS");
    }

    private void showChangePinDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_change_pin, null);
        final EditText etOld = view.findViewById(R.id.etOldPin);
        final EditText etNew = view.findViewById(R.id.etNewPin);
        final EditText etNew2 = view.findViewById(R.id.etNewPin2);
        final TextView tvError = view.findViewById(R.id.tvPinError);

        final androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Changer le code PIN")
                .setView(view)
                .setPositiveButton("Enregistrer", null)
                .setNegativeButton("Annuler", null)
                .show();
        // on remplace le clic du bouton pour garder la boite ouverte en cas d'erreur
        dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
            String neu = etNew.getText().toString();
            if (pinManager.remainingLockMs() > 0) {
                tvError.setText("Trop d'essais, réessayez plus tard.");
            } else if (!pinManager.verify(etOld.getText().toString())) {
                tvError.setText("PIN actuel incorrect.");
            } else if (!neu.matches("\\d{4,8}")) {
                tvError.setText("Le nouveau PIN doit contenir 4 à 8 chiffres.");
            } else if (!neu.equals(etNew2.getText().toString())) {
                tvError.setText("Les deux nouveaux PIN ne correspondent pas.");
            } else {
                pinManager.setPin(neu);
                Toast.makeText(this, "PIN modifié", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });
    }

    private void confirmClear() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Effacer toutes les données ?")
                .setMessage("Programmes, périmètres et rapports seront supprimés définitivement. Cette action est irréversible.")
                .setPositiveButton("Tout effacer", (d, w) -> {
                    new DashboardController(this).clearAll();
                    Toast.makeText(this, "Données effacées", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}
