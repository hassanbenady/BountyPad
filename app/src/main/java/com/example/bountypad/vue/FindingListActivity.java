package com.example.bountypad.vue;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ListView;
import android.widget.TextView;

import com.example.bountypad.R;
import com.example.bountypad.controller.FindingController;
import com.example.bountypad.model.Catalog;
import com.example.bountypad.model.Finding;

import java.util.ArrayList;
import java.util.List;

/** Liste des rapports d'un programme, avec filtre par statut. */
public class FindingListActivity extends BaseActivity {

    private static final String ALL = "Tous les statuts";

    private FindingController controller;
    private ListView lvFindings;
    private TextView tvEmpty;
    private AutoCompleteTextView ddFilter;
    private int programId;
    private final List<Finding> shown = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finding_list);
        setTitle("Rapports");
        enableBack();

        controller = new FindingController(this);
        programId = getIntent().getIntExtra("programId", -1);
        lvFindings = findViewById(R.id.lvFindings);
        tvEmpty = findViewById(R.id.tvEmptyFindings);
        ddFilter = findViewById(R.id.ddFilter);

        String[] filters = new String[Catalog.STATUSES.length + 1];
        filters[0] = ALL;
        System.arraycopy(Catalog.STATUSES, 0, filters, 1, Catalog.STATUSES.length);
        Ui.dropdown(this, ddFilter, filters, 0);
        ddFilter.setOnItemClickListener((parent, view, position, id) -> reload());

        findViewById(R.id.fabAddFinding).setOnClickListener(v -> {
            Intent intent = new Intent(FindingListActivity.this, FindingFormActivity.class);
            intent.putExtra("programId", programId);
            startActivity(intent);
        });
        lvFindings.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(FindingListActivity.this, FindingFormActivity.class);
            intent.putExtra("programId", programId);
            intent.putExtra("findingId", shown.get(position).getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        String filter = ddFilter.getText().toString();
        List<Finding> all = controller.getFindings(programId);
        shown.clear();
        for (Finding f : all) {
            if (ALL.equals(filter) || filter.isEmpty() || filter.equals(f.getStatus())) shown.add(f);
        }
        lvFindings.setAdapter(new FindingAdapter(this, shown));
        if (shown.isEmpty()) {
            tvEmpty.setText(all.isEmpty() ? "Aucun rapport. Appuyez sur + pour en créer un."
                    : "Aucun rapport avec ce statut.");
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }

    private static class FindingAdapter extends ArrayAdapter<Finding> {
        FindingAdapter(Context c, List<Finding> data) { super(c, 0, data); }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView != null ? convertView
                    : LayoutInflater.from(getContext()).inflate(R.layout.item_finding, parent, false);
            Finding f = getItem(position);
            ((TextView) v.findViewById(R.id.tvTitle)).setText(f.getTitle());
            Ui.badge((TextView) v.findViewById(R.id.tvSeverity), f.getSeverity(),
                    Catalog.severityColor(f.getSeverity()));
            ((TextView) v.findViewById(R.id.tvAsset)).setText(
                    f.getAsset() == null || f.getAsset().isEmpty() ? "Actif non précisé" : f.getAsset());
            ((TextView) v.findViewById(R.id.tvStatus)).setText(f.getStatus());
            ((TextView) v.findViewById(R.id.tvBounty)).setText(f.getBounty() > 0 ? Ui.money(f.getBounty()) : "");
            return v;
        }
    }
}
