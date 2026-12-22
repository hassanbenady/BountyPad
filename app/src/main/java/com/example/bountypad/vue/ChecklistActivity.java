package com.example.bountypad.vue;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.bountypad.R;
import com.example.bountypad.controller.ChecklistController;
import com.example.bountypad.data.DBHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

/** Liste de methodologie d'un programme : on coche ce qui a deja ete teste. */
public class ChecklistActivity extends BaseActivity {

    private ChecklistController controller;
    private ListView lv;
    private TextView tvProgress;
    private ProgressBar pb;
    private int programId;
    private List<DBHelper.CheckItem> items = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checklist);
        setTitle("Méthodologie");
        enableBack();

        controller = new ChecklistController(this);
        programId = getIntent().getIntExtra("programId", -1);
        lv = findViewById(R.id.lvChecklist);
        tvProgress = findViewById(R.id.tvProgress);
        pb = findViewById(R.id.pbChecklist);
        lv.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

        lv.setOnItemClickListener((parent, view, position, id) -> {
            controller.setDone(items.get(position).id, lv.isItemChecked(position));
            items.get(position).done = lv.isItemChecked(position);
            updateProgress();
        });
        lv.setOnItemLongClickListener((parent, view, position, id) -> {
            final DBHelper.CheckItem it = items.get(position);
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Supprimer cette étape ?")
                    .setMessage(it.label)
                    .setPositiveButton("Supprimer", (d, w) -> { controller.delete(it.id); reload(); })
                    .setNegativeButton("Annuler", null)
                    .show();
            return true;
        });
        findViewById(R.id.fabAddCheck).setOnClickListener(v -> {
            final EditText et = new EditText(this);
            et.setHint("Ex. : tester l'API /v2/users");
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Nouvelle étape")
                    .setView(et)
                    .setPositiveButton("Ajouter", (d, w) -> {
                        String label = et.getText().toString().trim();
                        if (!label.isEmpty()) { controller.add(programId, label); reload(); }
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        });
        reload();
    }

    private void reload() {
        items = controller.items(programId);
        List<String> labels = new ArrayList<>();
        for (DBHelper.CheckItem it : items) labels.add(it.label);
        lv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_multiple_choice, labels));
        for (int i = 0; i < items.size(); i++) lv.setItemChecked(i, items.get(i).done);
        updateProgress();
    }

    private void updateProgress() {
        int done = 0;
        for (DBHelper.CheckItem it : items) if (it.done) done++;
        int total = Math.max(1, items.size());
        pb.setProgress(100 * done / total);
        tvProgress.setText(done + " / " + items.size() + " étapes terminées");
    }
}
