package com.example.seekhna;

import android.content.Intent;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;

public class ProjectsFragment extends BaseListFragment {
    ArrayList<DbHelper.Estimate> items = new ArrayList<>();

    @Override
    protected void load() {
        items = db.getEstimates();
        for (DbHelper.Estimate e : items) {
            ids.add(e.id);
            rows.add(new String[]{e.project + " - " + e.type, e.date,
                    "Rs " + ReportHelper.money(e.total)});
        }
    }

    @Override
    protected void onRowClick(int position) {
        DbHelper.Estimate e = items.get(position);
        new AlertDialog.Builder(requireContext())
                .setTitle(e.project)
                .setMessage(e.details)
                .setPositiveButton(R.string.btn_share_pdf,
                        (d, w) -> ReportHelper.sharePdf(requireActivity(), e.project, e.details))
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    protected void deleteRow(int id) {
        db.deleteEstimate(id);
    }

    @Override
    protected int emptyTextRes() {
        return R.string.empty_projects;
    }

    @Override
    public void onAddClicked() {
        startActivity(new Intent(requireContext(), EstimatorActivity.class));
    }
}