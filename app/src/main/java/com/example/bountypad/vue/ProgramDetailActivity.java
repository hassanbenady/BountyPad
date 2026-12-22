package com.example.bountypad.vue;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import com.example.bountypad.R;
import com.example.bountypad.controller.ProgramController;
import com.example.bountypad.model.Program;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProgramDetailActivity extends BaseActivity {

    private ProgramController controller;
    private TextView tvPlatform, tvPayout, tvUrl, tvScopeCount, tvFindingCount, tvNotes;
    private int programId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_program_detail);
        enableBack();

        controller = new ProgramController(this);
        programId = getIntent().getIntExtra("programId", -1);
        tvPlatform = findViewById(R.id.tvPlatform);
        tvPayout = findViewById(R.id.tvPayout);
        tvUrl = findViewById(R.id.tvUrl);
        tvScopeCount = findViewById(R.id.tvScopeCount);
        tvFindingCount = findViewById(R.id.tvFindingCount);
        tvNotes = findViewById(R.id.tvNotes);

        findViewById(R.id.btnScope).setOnClickListener(v -> open(ScopeActivity.class));
        findViewById(R.id.btnChecklist).setOnClickListener(v -> open(ChecklistActivity.class));
        findViewById(R.id.btnFindings).setOnClickListener(v -> open(FindingListActivity.class));
        findViewById(R.id.btnEditProgram).setOnClickListener(v -> open(ProgramFormActivity.class));
        findViewById(R.id.btnDeleteProgram).setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("Supprimer le programme ?")
                .setMessage("Son périmètre et tous ses rapports seront aussi supprimés.")
                .setPositiveButton("Supprimer", (d, w) -> {
                    controller.delete(programId);
                    finish();
                })
                .setNegativeButton("Annuler", null)
                .show());
    }

    private void open(Class<?> target) {
        Intent intent = new Intent(ProgramDetailActivity.this, target);
        intent.putExtra("programId", programId);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        final Program p = controller.getProgram(programId);
        if (p == null) { finish(); return; }
        setTitle(p.getName());
        Ui.badge(tvPlatform, p.getPlatform(), 0xFF0B57D0);
        tvPayout.setText("Récompense : " + Ui.money(p.getPayoutMin()) + " - " + Ui.money(p.getPayoutMax()));
        tvScopeCount.setText(String.valueOf(controller.getScope(programId).size()));
        tvFindingCount.setText(String.valueOf(controller.countFindings(programId)));
        tvNotes.setText(p.getNotes() == null || p.getNotes().isEmpty() ? "Aucune note." : p.getNotes());

        String url = p.getUrl() == null ? "" : p.getUrl();
        tvUrl.setText(url);
        // Intent implicite : seulement pour les liens http(s)
        if (url.startsWith("http://") || url.startsWith("https://")) {
            tvUrl.setOnClickListener(v -> {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(p.getUrl())));
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(this, "Aucun navigateur disponible", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            tvUrl.setOnClickListener(null);
        }
    }
}
