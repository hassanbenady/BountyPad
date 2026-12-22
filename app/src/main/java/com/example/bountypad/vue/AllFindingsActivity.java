package com.example.bountypad.vue;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import com.example.bountypad.R;
import com.example.bountypad.controller.FindingController;
import com.example.bountypad.model.Catalog;
import com.example.bountypad.model.Finding;
import com.example.bountypad.model.FindingFilter;

import java.util.ArrayList;
import java.util.List;

/** Tous les rapports de tous les programmes : recherche, filtre par statut et tri. */
public class AllFindingsActivity extends BaseActivity {

    private static final String ALL = "Tous les statuts";

    private FindingController controller;
    private EditText etSearch;
    private AutoCompleteTextView ddStatus, ddSort;
    private ListView lv;
    private TextView tvCount, tvEmpty;
    private final List<Finding> shown = new ArrayList<>();
    private int sort = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_all_findings);
        setTitle("Tous les rapports");
        enableBack();

        controller = new FindingController(this);
        etSearch = findViewById(R.id.etSearch);
        ddStatus = findViewById(R.id.ddStatusFilter);
        ddSort = findViewById(R.id.ddSort);
        lv = findViewById(R.id.lvAll);
        tvCount = findViewById(R.id.tvCount);
        tvEmpty = findViewById(R.id.tvEmptyAll);

        String[] filters = new String[Catalog.STATUSES.length + 1];
        filters[0] = ALL;
        System.arraycopy(Catalog.STATUSES, 0, filters, 1, Catalog.STATUSES.length);
        Ui.dropdown(this, ddStatus, filters, 0);
        Ui.dropdown(this, ddSort, Catalog.SORTS, 0);
        ddStatus.setOnItemClickListener((p, v, pos, id) -> reload());
        ddSort.setOnItemClickListener((p, v, pos, id) -> { sort = pos; reload(); });
        Ui.onChange(etSearch, this::reload);

        lv.setOnItemClickListener((parent, view, position, id) -> {
            Finding f = shown.get(position);
            Intent intent = new Intent(this, FindingFormActivity.class);
            intent.putExtra("programId", f.getProgramId());
            intent.putExtra("findingId", f.getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        List<Finding> all = controller.getAllFindings();
        String status = ddStatus.getText().toString();
        shown.clear();
        shown.addAll(FindingFilter.apply(all, etSearch.getText().toString(),
                ALL.equals(status) ? "" : status, sort));
        lv.setAdapter(new Adapter(this, shown));
        tvCount.setText(shown.size() + " rapport(s) sur " + all.size());
        tvEmpty.setText(all.isEmpty() ? "Aucun rapport pour le moment." : "Aucun résultat.");
        tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private static class Adapter extends ArrayAdapter<Finding> {
        Adapter(Context c, List<Finding> data) { super(c, 0, data); }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            View v = convertView != null ? convertView
                    : LayoutInflater.from(getContext()).inflate(R.layout.item_finding, parent, false);
            Finding f = getItem(position);
            ((TextView) v.findViewById(R.id.tvTitle)).setText(f.getTitle());
            Ui.badge((TextView) v.findViewById(R.id.tvSeverity), f.getSeverity(),
                    Catalog.severityColor(f.getSeverity()));
            String asset = f.getAsset() == null || f.getAsset().isEmpty() ? "Actif non précisé" : f.getAsset();
            ((TextView) v.findViewById(R.id.tvAsset)).setText(f.getProgramName() + "  ·  " + asset);
            ((TextView) v.findViewById(R.id.tvStatus)).setText(f.getStatus());
            ((TextView) v.findViewById(R.id.tvBounty)).setText(f.getBounty() > 0 ? Ui.money(f.getBounty()) : "");
            return v;
        }
    }
}
