package com.example.bountypad.vue;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bountypad.R;
import com.example.bountypad.controller.FindingController;
import com.example.bountypad.controller.ProgramController;
import com.example.bountypad.model.Catalog;
import com.example.bountypad.model.Finding;
import com.example.bountypad.model.Program;
import com.example.bountypad.model.QualityChecker;
import com.example.bountypad.model.QualityResult;
import com.example.bountypad.model.ReportTemplates;
import com.example.bountypad.model.ScopeChecker;
import com.example.bountypad.model.ScopeItem;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/** Creation / modification d'un rapport avec controle du perimetre et de la qualite en direct. */
public class FindingFormActivity extends BaseActivity {

    private static final int REQ_CVSS = 1;

    private FindingController controller;
    private ProgramController programController;
    private EditText etTitle, etAsset, etSteps, etImpact, etBounty;
    private AutoCompleteTextView ddType, ddSeverity, ddStatus;
    private TextView tvCvss, tvScopeBadge, tvQuality, tvIssues;
    private ProgressBar pbQuality;
    private View btnDelete, btnDuplicate;

    private List<ScopeItem> scopeItems;
    private int programId, findingId = -1;
    private String cvssVector = "", createdAt;
    private double cvssScore = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finding_form);
        enableBack();

        controller = new FindingController(this);
        programController = new ProgramController(this);

        etTitle = findViewById(R.id.etTitle);
        etAsset = findViewById(R.id.etAsset);
        etSteps = findViewById(R.id.etSteps);
        etImpact = findViewById(R.id.etImpact);
        etBounty = findViewById(R.id.etBounty);
        ddType = findViewById(R.id.ddType);
        ddSeverity = findViewById(R.id.ddSeverity);
        ddStatus = findViewById(R.id.ddStatus);
        tvCvss = findViewById(R.id.tvCvss);
        tvScopeBadge = findViewById(R.id.tvScopeBadge);
        tvQuality = findViewById(R.id.tvQuality);
        tvIssues = findViewById(R.id.tvIssues);
        pbQuality = findViewById(R.id.pbQuality);
        btnDelete = findViewById(R.id.btnDelete);
        btnDuplicate = findViewById(R.id.btnDuplicate);

        Ui.dropdown(this, ddType, Catalog.VULN_TYPES, 0);
        Ui.dropdown(this, ddSeverity, Catalog.SEVERITIES, 2);
        Ui.dropdown(this, ddStatus, Catalog.STATUSES, 0);

        programId = getIntent().getIntExtra("programId", -1);
        findingId = getIntent().getIntExtra("findingId", -1);
        createdAt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());

        if (findingId > 0) {
            setTitle("Modifier le rapport");
            Finding f = controller.getFinding(findingId);
            if (f != null) fill(f);
        } else {
            setTitle("Nouveau rapport");
            btnDelete.setVisibility(View.GONE);
            btnDuplicate.setVisibility(View.GONE);
        }
        // restauration apres rotation de l'ecran
        if (savedInstanceState != null) {
            cvssVector = savedInstanceState.getString("cvssVector", "");
            cvssScore = savedInstanceState.getDouble("cvssScore", 0);
        }
        scopeItems = controller.getScope(programId);

        Runnable live = this::refreshLive;
        Ui.onChange(etTitle, live);
        Ui.onChange(etAsset, live);
        Ui.onChange(etSteps, live);
        Ui.onChange(etImpact, live);
        ddType.setOnItemClickListener((parent, view, position, id) -> {
            // si rien n'est encore redige, proposer directement le modele du type choisi
            if (etSteps.getText().toString().trim().isEmpty() && etImpact.getText().toString().trim().isEmpty()) {
                applyTemplate();
            }
        });

        findViewById(R.id.btnTemplate).setOnClickListener(v -> onTemplateClick());
        findViewById(R.id.btnCvss).setOnClickListener(v ->
                startActivityForResult(new Intent(this, CvssActivity.class), REQ_CVSS));
        findViewById(R.id.btnSave).setOnClickListener(v -> onSave());
        findViewById(R.id.btnShare).setOnClickListener(v -> share());
        findViewById(R.id.btnCopy).setOnClickListener(v -> copy());
        btnDuplicate.setOnClickListener(v -> {
            controller.duplicate(readForm());
            Toast.makeText(this, "Copie créée en brouillon", Toast.LENGTH_SHORT).show();
            finish();
        });
        btnDelete.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("Supprimer ce rapport ?")
                .setPositiveButton("Supprimer", (d, w) -> {
                    controller.delete(findingId);
                    finish();
                })
                .setNegativeButton("Annuler", null)
                .show());

        showCvss();
        refreshLive();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("cvssVector", cvssVector);
        outState.putDouble("cvssScore", cvssScore);
    }

    private void fill(Finding f) {
        programId = f.getProgramId();
        createdAt = f.getCreatedAt();
        etTitle.setText(f.getTitle());
        etAsset.setText(f.getAsset());
        etSteps.setText(f.getSteps());
        etImpact.setText(f.getImpact());
        etBounty.setText(String.valueOf(f.getBounty()));
        ddType.setText(Catalog.VULN_TYPES[Ui.indexOf(Catalog.VULN_TYPES, f.getVulnType())], false);
        ddSeverity.setText(Catalog.SEVERITIES[Ui.indexOf(Catalog.SEVERITIES, f.getSeverity())], false);
        ddStatus.setText(Catalog.STATUSES[Ui.indexOf(Catalog.STATUSES, f.getStatus())], false);
        cvssVector = f.getCvssVector() == null ? "" : f.getCvssVector();
        cvssScore = f.getCvssScore();
    }

    private void showCvss() {
        if (cvssVector.isEmpty()) tvCvss.setText("CVSS non calculé : la gravité n'est pas encore justifiée.");
        else tvCvss.setText("CVSS " + cvssScore + "\n" + cvssVector);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CVSS && resultCode == RESULT_OK && data != null) {
            cvssVector = data.getStringExtra("vector");
            cvssScore = data.getDoubleExtra("score", 0);
            ddSeverity.setText(Catalog.SEVERITIES[Ui.indexOf(Catalog.SEVERITIES, data.getStringExtra("severity"))], false);
            showCvss();
            refreshLive();
        }
    }

    private void onTemplateClick() {
        boolean hasText = !etSteps.getText().toString().trim().isEmpty()
                || !etImpact.getText().toString().trim().isEmpty();
        if (!hasText) {
            applyTemplate();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle("Remplacer le contenu ?")
                .setMessage("Les étapes et l'impact actuels seront remplacés par le modèle du type choisi.")
                .setPositiveButton("Remplacer", (d, w) -> applyTemplate())
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void applyTemplate() {
        String type = ddType.getText().toString();
        etSteps.setText(ReportTemplates.steps(type));
        etImpact.setText(ReportTemplates.impact(type));
    }

    /** Construit un objet Finding a partir des champs du formulaire. */
    private Finding readForm() {
        Finding f = new Finding();
        f.setId(findingId > 0 ? findingId : 0);
        f.setProgramId(programId);
        f.setTitle(etTitle.getText().toString().trim());
        f.setAsset(etAsset.getText().toString().trim());
        f.setSteps(etSteps.getText().toString().trim());
        f.setImpact(etImpact.getText().toString().trim());
        f.setBounty(Ui.toInt(etBounty.getText().toString()));
        f.setVulnType(ddType.getText().toString());
        f.setSeverity(ddSeverity.getText().toString());
        f.setStatus(ddStatus.getText().toString());
        f.setCvssVector(cvssVector);
        f.setCvssScore(cvssScore);
        f.setCreatedAt(createdAt);
        return f;
    }

    /** Met a jour le badge de perimetre et le score de qualite pendant la saisie. */
    private void refreshLive() {
        if (scopeItems == null) return;
        Finding f = readForm();
        ScopeChecker.Status scope = f.getAsset().isEmpty() ? ScopeChecker.Status.UNKNOWN
                : ScopeChecker.check(f.getAsset(), scopeItems);
        if (f.getAsset().isEmpty()) {
            tvScopeBadge.setVisibility(View.GONE);
        } else {
            tvScopeBadge.setVisibility(View.VISIBLE);
            Ui.badge(tvScopeBadge, Ui.scopeText(scope), Ui.scopeColor(scope));
        }
        QualityResult q = QualityChecker.evaluate(f, scope);
        pbQuality.setProgress(q.getScore());
        tvQuality.setText("Score de qualité : " + q.getScore() + " / 100");
        if (q.getIssues().isEmpty()) {
            tvIssues.setText("Aucun problème détecté : le rapport est prêt à être soumis.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (String issue : q.getIssues()) sb.append("• ").append(issue).append("\n");
            tvIssues.setText(sb.toString().trim());
        }
    }

    private void onSave() {
        setFieldError(R.id.tilTitle, null);
        final Finding f = readForm();
        if (f.getTitle().isEmpty()) {
            setFieldError(R.id.tilTitle, "Le titre est obligatoire");
            return;
        }
        ScopeChecker.Status scope = ScopeChecker.check(f.getAsset(), scopeItems);
        QualityResult q = QualityChecker.evaluate(f, scope);
        boolean draft = Catalog.STATUS_DRAFT.equals(f.getStatus());
        boolean risky = scope == ScopeChecker.Status.OUTSIDE || q.getScore() < 60;
        if (!draft && risky) {
            StringBuilder sb = new StringBuilder("Score de qualité : " + q.getScore() + " / 100\n\n");
            for (String issue : q.getIssues()) sb.append("• ").append(issue).append("\n");
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Ce rapport n'est pas prêt")
                    .setMessage(sb.toString().trim())
                    .setPositiveButton("Enregistrer quand même", (d, w) -> doSave(f))
                    .setNegativeButton("Corriger", null)
                    .show();
        } else {
            doSave(f);
        }
    }

    private void doSave(Finding f) {
        controller.save(f);
        Toast.makeText(this, "Rapport enregistré", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void copy() {
        Program p = programController.getProgram(programId);
        String text = controller.exportText(readForm(), p == null ? "" : p.getName());
        android.content.ClipboardManager cm =
                (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(android.content.ClipData.newPlainText("rapport", text));
        Toast.makeText(this, "Rapport copié dans le presse-papiers", Toast.LENGTH_SHORT).show();
    }

    private void share() {
        Program p = programController.getProgram(programId);
        String text = controller.exportText(readForm(), p == null ? "" : p.getName());
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_SUBJECT, etTitle.getText().toString());
        send.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(send, "Partager le rapport"));
    }
}
