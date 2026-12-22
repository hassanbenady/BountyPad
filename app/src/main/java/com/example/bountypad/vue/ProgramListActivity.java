package com.example.bountypad.vue;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import com.example.bountypad.R;
import com.example.bountypad.controller.ProgramController;
import com.example.bountypad.model.Program;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Liste des programmes (cartes), avec recherche par nom. */
public class ProgramListActivity extends BaseActivity {

    private ProgramController controller;
    private ListView lvPrograms;
    private TextView tvEmpty;
    private EditText etSearch;
    private final List<Program> shown = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_program_list);
        setTitle("Programmes");
        enableBack();

        controller = new ProgramController(this);
        lvPrograms = findViewById(R.id.lvPrograms);
        tvEmpty = findViewById(R.id.tvEmptyPrograms);
        etSearch = findViewById(R.id.etSearch);

        findViewById(R.id.fabAddProgram).setOnClickListener(v ->
                startActivity(new Intent(ProgramListActivity.this, ProgramFormActivity.class)));
        lvPrograms.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(ProgramListActivity.this, ProgramDetailActivity.class);
            intent.putExtra("programId", shown.get(position).getId());
            startActivity(intent);
        });
        Ui.onChange(etSearch, this::reload);
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        String q = etSearch.getText().toString().trim().toLowerCase(Locale.ROOT);
        List<Program> all = controller.getPrograms();
        shown.clear();
        for (Program p : all) {
            if (q.isEmpty() || p.getName().toLowerCase(Locale.ROOT).contains(q)) shown.add(p);
        }
        lvPrograms.setAdapter(new ProgramAdapter(this, shown, controller));
        if (shown.isEmpty()) {
            tvEmpty.setText(all.isEmpty() ? "Aucun programme. Appuyez sur + pour en ajouter un."
                    : "Aucun résultat pour cette recherche.");
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private static class ProgramAdapter extends ArrayAdapter<Program> {
        private final ProgramController controller;

        ProgramAdapter(Context c, List<Program> data, ProgramController controller) {
            super(c, 0, data);
            this.controller = controller;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView != null ? convertView
                    : LayoutInflater.from(getContext()).inflate(R.layout.item_program, parent, false);
            Program p = getItem(position);
            ((TextView) v.findViewById(R.id.tvName)).setText(p.getName());
            ((TextView) v.findViewById(R.id.tvSub)).setText(p.getPlatform()
                    + "  ·  " + Ui.money(p.getPayoutMin()) + " - " + Ui.money(p.getPayoutMax()));
            int n = controller.countFindings(p.getId());
            Ui.badge((TextView) v.findViewById(R.id.tvCount), n + (n > 1 ? " rapports" : " rapport"), 0xFF0B57D0);
            return v;
        }
    }
}
