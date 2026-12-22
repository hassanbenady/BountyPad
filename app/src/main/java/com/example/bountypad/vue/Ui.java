package com.example.bountypad.vue;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;

import com.example.bountypad.model.ScopeChecker;

/** Petits utilitaires d'interface partages par les ecrans. */
public class Ui {

    public static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    /** Affiche un texte sur fond colore arrondi (pastille). */
    public static void badge(TextView tv, String text, int color) {
        GradientDrawable d = new GradientDrawable();
        d.setCornerRadius(dp(tv.getContext(), 12));
        d.setColor(color);
        tv.setBackground(d);
        tv.setText(text);
    }

    public static int indexOf(String[] values, String v) {
        for (int i = 0; i < values.length; i++) if (values[i].equals(v)) return i;
        return 0;
    }

    /** Configure une liste deroulante Material (menu expose). */
    public static void dropdown(Context c, AutoCompleteTextView v, String[] values, int selected) {
        v.setAdapter(new ArrayAdapter<>(c, android.R.layout.simple_dropdown_item_1line, values));
        v.setText(values[selected], false);
    }

    /** Execute une action a chaque modification du texte d'un champ. */
    public static void onChange(EditText e, final Runnable action) {
        e.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) { action.run(); }
        });
    }

    public static String money(int usd) { return usd + " $"; }

    public static int scopeColor(ScopeChecker.Status s) {
        switch (s) {
            case INSIDE:  return 0xFF2E7D32;
            case OUTSIDE: return 0xFFC62828;
            default:      return 0xFF757575;
        }
    }

    public static String scopeText(ScopeChecker.Status s) {
        switch (s) {
            case INSIDE:  return "Dans le périmètre";
            case OUTSIDE: return "HORS périmètre";
            default:      return "Périmètre inconnu";
        }
    }

    public static int toInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return 0; }
    }
}
