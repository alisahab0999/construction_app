package com.example.seekhna;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;

public class ProjectListFragment extends BaseListFragment {
    static final String[] TYPES = {"House", "School", "Plaza", "Market", "Auditorium", "Other"};
    ArrayList<DbHelper.Project> items = new ArrayList<>();

    @Override
    protected void load() {
        items = db.getProjects();
        for (DbHelper.Project p : items) {
            ids.add(p.id);
            rows.add(new String[]{p.name, p.type + " - " + ReportHelper.money(p.area) + " sq ft",
                    p.date});
        }
    }

    @Override
    protected void onRowClick(int position) {
        Intent i = new Intent(requireContext(), ProjectDetailActivity.class);
        i.putExtra("projectId", items.get(position).id);
        startActivity(i);
    }

    @Override
    protected void deleteRow(int id) {
        db.deleteProject(id);
    }

    @Override
    protected int emptyTextRes() {
        return R.string.empty_full_projects;
    }

    @Override
    public void onAddClicked() {
        View form = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_project, null);
        EditText etName = form.findViewById(R.id.etProjName);
        Spinner spType = form.findViewById(R.id.spProjType);
        EditText etArea = form.findViewById(R.id.etProjArea);
        ArrayAdapter<String> ad = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, TYPES);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(ad);

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.hub_project)
                .setView(form)
                .setPositiveButton(R.string.btn_save, (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.msg_need_project,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    double area = 0;
                    try {
                        area = Double.parseDouble(etArea.getText().toString().trim());
                    } catch (NumberFormatException ex) {
                        // area stays 0
                    }
                    int id = db.addProject(name, TYPES[spType.getSelectedItemPosition()], area);
                    refresh();
                    Intent i = new Intent(requireContext(), ProjectDetailActivity.class);
                    i.putExtra("projectId", id);
                    startActivity(i);
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}