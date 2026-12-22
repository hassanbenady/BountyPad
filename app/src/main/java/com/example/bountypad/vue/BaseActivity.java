package com.example.bountypad.vue;

import android.view.MenuItem;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputLayout;

/** Comportements communs : fleche de retour dans la barre et affichage des erreurs de champs. */
public abstract class BaseActivity extends AppCompatActivity {

    /** A appeler apres setContentView sur les ecrans secondaires. */
    protected void enableBack() {
        ActionBar bar = getSupportActionBar();
        if (bar != null) bar.setDisplayHomeAsUpEnabled(true);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Affiche (ou efface si null) le message d'erreur d'un TextInputLayout. */
    protected void setFieldError(int tilId, String message) {
        TextInputLayout til = findViewById(tilId);
        if (til != null) til.setError(message);
    }
}
