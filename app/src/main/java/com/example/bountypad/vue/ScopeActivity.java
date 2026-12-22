package com.example.bountypad.vue;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.bountypad.R;
import com.example.bountypad.controller.ProgramController;
import com.example.bountypad.model.Catalog;
import com.example.bountypad.model.ScopeChecker;
import com.example.bountypad.model.ScopeItem;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/** Gestion du perimetre d'un programme, avec un testeur d'actif en direct. */
public class ScopeActivity extends BaseActivity {

    private ProgramController controller;
    private LinearLayout llScope;
    private TextView tvEmpty, tvTestResult;
    private EditText etPattern, etTestAsset;
    private AutoCompleteTextView ddType;
    private CompoundButton swInScope;
    private int programId;
    private List<ScopeItem> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scope);
        setTitle("Périmètre");
        enableBack();

        controller = new ProgramController(this);
        programId = getIntent().getIntExtra("programId", -1);
        llScope = findViewById(R.id.llScope);
        tvEmpty = findViewById(R.id.tvEmptyScope);
        tvTestResult = findViewById(R.id.tvTestResult);
        etPattern = findViewById(R.id.etPattern);
        etTestAsset = findViewById(R.id.etTestAsset);
        ddType = findViewById(R.id.ddScopeType);
        swInScope = findViewById(R.id.swInScope);

        Ui.dropdown(this, ddType, Catalog.SCOPE_TYPES, 0);
        findViewById(R.id.btnAddScope).setOnClickListener(v -> addItem());
        Ui.onChange(etTestAsset, this::runTest);
        refresh();
    }

    private void addItem() {
        setFieldError(R.id.tilPattern, null);
        String pattern = etPattern.getText().toString().trim();
        if (pattern.isEmpty()) {
            setFieldError(R.id.tilPattern, "Saisissez un domaine ou un joker");
            return;
        }
        ScopeItem s = new ScopeItem();
        s.setProgramId(programId);
        s.setPattern(pattern);
        s.setType(ddType.getText().toString());
        s.setInScope(swInScope.isChecked());
        controller.addScopeItem(s);
        etPattern.setText("");
        refresh();
    }

    private void runTest() {
        String asset = etTestAsset.getText().toString();
        if (asset.trim().isEmpty()) {
            tvTestResult.setVisibility(View.GONE);
            return;
        }
        ScopeChecker.Status st = ScopeChecker.check(asset, items);
        tvTestResult.setVisibility(View.VISIBLE);
        Ui.badge(tvTestResult, Ui.scopeText(st), Ui.scopeColor(st));
    }

    private void refresh() {
        items = controller.getScope(programId);
        llScope.removeAllViews();
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);
        for (final ScopeItem s : items) {
            View row = inflater.inflate(R.layout.item_scope, llScope, false);
            Ui.badge((TextView) row.findViewById(R.id.tvTag), s.isInScope() ? "DANS" : "HORS",
                    s.isInScope() ? 0xFF2E7D32 : 0xFFC62828);
            ((TextView) row.findViewById(R.id.tvPattern)).setText(s.getPattern());
            ((TextView) row.findViewById(R.id.tvType)).setText(s.getType());
            row.findViewById(R.id.btnDeleteScope).setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                    .setTitle("Supprimer cet élément ?")
                    .setMessage(s.getPattern())
                    .setPositiveButton("Supprimer", (d, w) -> {
                        controller.deleteScopeItem(s.getId());
                        refresh();
                    })
                    .setNegativeButton("Annuler", null)
                    .show());
            llScope.addView(row);
        }
        runTest();
    }
}
