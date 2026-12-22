package com.example.bountypad.vue;

import android.os.Bundle;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;

import com.example.bountypad.R;
import com.example.bountypad.controller.ProgramController;
import com.example.bountypad.model.Catalog;
import com.example.bountypad.model.Program;

/** Ajout ou modification d'un programme (modification si l'extra "programId" est present). */
public class ProgramFormActivity extends BaseActivity {

    private EditText etName, etUrl, etPayoutMin, etPayoutMax, etNotes;
    private AutoCompleteTextView ddPlatform;
    private ProgramController controller;
    private int programId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_program_form);
        enableBack();

        controller = new ProgramController(this);
        etName = findViewById(R.id.etName);
        etUrl = findViewById(R.id.etUrl);
        etPayoutMin = findViewById(R.id.etPayoutMin);
        etPayoutMax = findViewById(R.id.etPayoutMax);
        etNotes = findViewById(R.id.etNotes);
        ddPlatform = findViewById(R.id.ddPlatform);
        Ui.dropdown(this, ddPlatform, Catalog.PLATFORMS, 0);

        programId = getIntent().getIntExtra("programId", -1);
        if (programId > 0) {
            setTitle("Modifier le programme");
            Program p = controller.getProgram(programId);
            if (p != null) {
                etName.setText(p.getName());
                ddPlatform.setText(Catalog.PLATFORMS[Ui.indexOf(Catalog.PLATFORMS, p.getPlatform())], false);
                etUrl.setText(p.getUrl());
                etPayoutMin.setText(String.valueOf(p.getPayoutMin()));
                etPayoutMax.setText(String.valueOf(p.getPayoutMax()));
                etNotes.setText(p.getNotes());
            }
        } else {
            setTitle("Nouveau programme");
        }
        findViewById(R.id.btnSaveProgram).setOnClickListener(v -> save());
    }

    private void save() {
        setFieldError(R.id.tilName, null);
        setFieldError(R.id.tilPayoutMax, null);
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            setFieldError(R.id.tilName, "Le nom est obligatoire");
            return;
        }
        int min = Ui.toInt(etPayoutMin.getText().toString());
        int max = Ui.toInt(etPayoutMax.getText().toString());
        if (max < min) {
            setFieldError(R.id.tilPayoutMax, "Le maximum doit être supérieur au minimum");
            return;
        }
        Program p = new Program();
        p.setId(programId > 0 ? programId : 0);
        p.setName(name);
        p.setPlatform(ddPlatform.getText().toString());
        p.setUrl(etUrl.getText().toString().trim());
        p.setPayoutMin(min);
        p.setPayoutMax(max);
        p.setNotes(etNotes.getText().toString().trim());
        controller.save(p);
        finish();
    }
}
