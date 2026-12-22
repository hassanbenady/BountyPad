package com.example.bountypad.vue;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;

import com.example.bountypad.R;
import com.example.bountypad.model.Catalog;
import com.example.bountypad.model.CvssCalculator;

/** Calculateur CVSS 3.1 en direct. Renvoie son resultat au formulaire de rapport s'il a ete lance pour cela. */
public class CvssActivity extends BaseActivity {

    // Libelles affiches et codes CVSS correspondants (meme ordre).
    private static final String[] AV_L = {"Réseau", "Réseau adjacent", "Local", "Physique"};
    private static final String[] AV_C = {"N", "A", "L", "P"};
    private static final String[] AC_L = {"Faible", "Élevée"};
    private static final String[] AC_C = {"L", "H"};
    private static final String[] PR_L = {"Aucun", "Faible", "Élevé"};
    private static final String[] PR_C = {"N", "L", "H"};
    private static final String[] UI_L = {"Aucune", "Requise"};
    private static final String[] UI_C = {"N", "R"};
    private static final String[] S_L = {"Inchangée", "Modifiée"};
    private static final String[] S_C = {"U", "C"};
    private static final String[] IMP_L = {"Élevé", "Faible", "Aucun"};
    private static final String[] IMP_C = {"H", "L", "N"};

    private AutoCompleteTextView ddAV, ddAC, ddPR, ddUI, ddS, ddC, ddI, ddA;
    private TextView tvScore, tvSeverity, tvVector;
    private String lastVector = "", lastSeverity = "";
    private double lastScore = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cvss);
        setTitle("Calculateur CVSS 3.1");
        enableBack();

        ddAV = findViewById(R.id.ddAV);
        ddAC = findViewById(R.id.ddAC);
        ddPR = findViewById(R.id.ddPR);
        ddUI = findViewById(R.id.ddUI);
        ddS = findViewById(R.id.ddS);
        ddC = findViewById(R.id.ddC);
        ddI = findViewById(R.id.ddI);
        ddA = findViewById(R.id.ddA);
        tvScore = findViewById(R.id.tvScore);
        tvSeverity = findViewById(R.id.tvSeverity);
        tvVector = findViewById(R.id.tvVector);

        setup(ddAV, AV_L, 0);
        setup(ddAC, AC_L, 0);
        setup(ddPR, PR_L, 0);
        setup(ddUI, UI_L, 0);
        setup(ddS, S_L, 0);
        setup(ddC, IMP_L, 0);
        setup(ddI, IMP_L, 2);
        setup(ddA, IMP_L, 2);

        View btnApply = findViewById(R.id.btnApply);
        // Le bouton n'a de sens que si l'ecran a ete ouvert depuis un formulaire de rapport
        if (getCallingActivity() == null) btnApply.setVisibility(View.GONE);
        btnApply.setOnClickListener(v -> apply());
        calculate();
    }

    private void setup(AutoCompleteTextView dd, String[] labels, int selected) {
        Ui.dropdown(this, dd, labels, selected);
        dd.setOnItemClickListener((parent, view, position, id) -> calculate());
    }

    private String code(AutoCompleteTextView dd, String[] labels, String[] codes) {
        return codes[Ui.indexOf(labels, dd.getText().toString())];
    }

    private void calculate() {
        String av = code(ddAV, AV_L, AV_C);
        String ac = code(ddAC, AC_L, AC_C);
        String pr = code(ddPR, PR_L, PR_C);
        String ui = code(ddUI, UI_L, UI_C);
        String s = code(ddS, S_L, S_C);
        String c = code(ddC, IMP_L, IMP_C);
        String i = code(ddI, IMP_L, IMP_C);
        String a = code(ddA, IMP_L, IMP_C);

        lastScore = CvssCalculator.score(av, ac, pr, ui, s, c, i, a);
        lastSeverity = CvssCalculator.severity(lastScore);
        lastVector = CvssCalculator.vector(av, ac, pr, ui, s, c, i, a);
        tvScore.setText(String.valueOf(lastScore));
        Ui.badge(tvSeverity, lastSeverity, Catalog.severityColor(lastSeverity));
        tvVector.setText(lastVector);
    }

    private void apply() {
        Intent data = new Intent();
        data.putExtra("vector", lastVector);
        data.putExtra("score", lastScore);
        data.putExtra("severity", lastSeverity);
        setResult(RESULT_OK, data);
        finish();
    }
}
