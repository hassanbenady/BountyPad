package com.example.bountypad.vue;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.example.bountypad.R;
import com.example.bountypad.controller.DashboardController;
import com.example.bountypad.model.Catalog;
import com.example.bountypad.model.Stats;

/** Tableau de bord : chiffres cles, repartition par statut et acces rapides. */
public class HomeActivity extends BaseActivity {

    private DashboardController controller;
    private TextView tvPrograms, tvFindings, tvRate, tvBounty;
    private LinearLayout llStatus;
    private View cardEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        setTitle("BountyPad");

        controller = new DashboardController(this);
        tvPrograms = findViewById(R.id.tvStatPrograms);
        tvFindings = findViewById(R.id.tvStatFindings);
        tvRate = findViewById(R.id.tvStatRate);
        tvBounty = findViewById(R.id.tvStatBounty);
        llStatus = findViewById(R.id.llStatus);
        cardEmpty = findViewById(R.id.cardEmpty);

        findViewById(R.id.btnPrograms).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ProgramListActivity.class)));
        findViewById(R.id.btnAllFindings).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, AllFindingsActivity.class)));
        findViewById(R.id.btnTools).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, ToolsActivity.class)));
        findViewById(R.id.btnCvss).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, CvssActivity.class)));
        findViewById(R.id.btnSettings).setOnClickListener(v ->
                startActivity(new Intent(HomeActivity.this, SettingsActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        Stats st = controller.getStats();
        tvPrograms.setText(String.valueOf(st.getPrograms()));
        tvFindings.setText(String.valueOf(st.totalFindings()));
        tvRate.setText(st.acceptanceRate() + " %");
        tvBounty.setText(Ui.money(st.getBountyTotal()));
        cardEmpty.setVisibility(st.getPrograms() == 0 ? View.VISIBLE : View.GONE);

        TextView tvStale = findViewById(R.id.tvStale), tvTop = findViewById(R.id.tvTop);
        tvStale.setVisibility(st.getStaleCount() > 0 ? View.VISIBLE : View.GONE);
        tvStale.setText("⏰ " + st.getStaleCount() + " rapport(s) soumis sans réponse depuis plus de "
                + Catalog.STALE_DAYS + " jours : pensez à relancer.");
        boolean hasTop = !st.getTopProgram().isEmpty();
        tvTop.setVisibility(hasTop ? View.VISIBLE : View.GONE);
        tvTop.setText("🏆 Meilleur programme : " + st.getTopProgram() + " (" + Ui.money(st.getTopProgramBounty()) + ")");
        findViewById(R.id.cardInsights).setVisibility(st.getStaleCount() > 0 || hasTop ? View.VISIBLE : View.GONE);

        llStatus.removeAllViews();
        int total = Math.max(1, st.totalFindings());
        LayoutInflater inflater = LayoutInflater.from(this);
        for (String status : Catalog.STATUSES) {
            View row = inflater.inflate(R.layout.item_status_row, llStatus, false);
            int n = st.count(status);
            ((TextView) row.findViewById(R.id.tvStatusName)).setText(status);
            ((TextView) row.findViewById(R.id.tvStatusCount)).setText(String.valueOf(n));
            ((ProgressBar) row.findViewById(R.id.pbStatus)).setProgress(100 * n / total);
            llStatus.addView(row);
        }
    }
}
