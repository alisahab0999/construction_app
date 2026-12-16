package com.example.seekhna;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;

public class ElementsFragment extends BaseListFragment {
    // order matches EstimateEngine.CATEGORIES: qty, a, b, c, extra
    static final String[][] HINTS = {
            {"Number of footings", "Length (ft)", "Width (ft)", "Depth (inch)", "Steel (% of volume)"},
            {"Number of columns", "Width (inch)", "Depth (inch)", "Height (ft)", "Steel (% of volume)"},
            {"Number of beams", "Length of each (ft)", "Width (inch)", "Depth (inch)", "Steel (% of volume)"},
            {"Number of slabs", "Length (ft)", "Width (ft)", "Thickness (inch)", "Steel (% of volume)"},
            {"Number of walls", "Length of each (ft)", "Height (ft)", "Thickness (inch)", "(not used)"},
            {"Sides (1 or 2)", "Length (ft)", "Height (ft)", "Thickness (inch)", "(not used)"},
            {"Number of rooms", "Length (ft)", "Width (ft)", "(not used)", "Rate (Rs per sq ft)"},
            {"Number of surfaces", "Length (ft)", "Height (ft)", "(not used)", "Rate (Rs per sq ft)"},
            {"Quantity", "(not used)", "(not used)", "(not used)", "Rate (Rs per unit)"}
    };
    static final double[] DEFAULT_STEEL = {0.8, 2, 2, 1, 0, 0, 0, 0, 0};

    int projectId;
    ArrayList<DbHelper.Element> items = new ArrayList<>();

    public static ElementsFragment newInstance(int projectId) {
        Bundle b = new Bundle();
        b.putInt("projectId", projectId);
        ElementsFragment f = new ElementsFragment();
        f.setArguments(b);
        return f;
    }

    double waste() {
        try {
            return Double.parseDouble(Prefs.getWaste(requireContext()));
        } catch (NumberFormatException ex) {
            return 5;
        }
    }

    @Override
    protected void load() {
        projectId = requireArguments().getInt("projectId");
        double waste = waste();
        items = db.getElements(projectId);
        for (DbHelper.Element e : items) {
            EstimateEngine.Result r = EstimateEngine.compute(db, e, waste);
            ids.add(e.id);
            rows.add(new String[]{"Floor " + e.floor + " - " + e.category + ": " + e.name,
                    EstimateEngine.describe(e), "Rs " + ReportHelper.money(r.total)});
        }
    }

    @Override
    protected void onRowClick(int position) {
        showElementDialog(items.get(position));
    }

    @Override
    protected void deleteRow(int id) {
        db.deleteElement(id);
    }

    @Override
    protected int emptyTextRes() {
        return R.string.empty_elements;
    }

    @Override
    public void onAddClicked() {
        showElementDialog(null);
    }

    double val(EditText v) {
        if (v.getVisibility() == View.GONE) return 0;
        return Double.parseDouble(v.getText().toString().trim()); // throws if empty
    }

    int indexOf(String[] array, String value) {
        for (int i = 0; i < array.length; i++) if (array[i].equals(value)) return i;
        return 0;
    }

    void showElementDialog(DbHelper.Element existing) {
        View form = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_element, null);
        Spinner spCategory = form.findViewById(R.id.spCategory);
        Spinner spMix = form.findViewById(R.id.spMix);
        EditText etFloor = form.findViewById(R.id.etFloor);
        EditText etName = form.findViewById(R.id.etName);
        EditText etQty = form.findViewById(R.id.etQty);
        EditText etA = form.findViewById(R.id.etA);
        EditText etB = form.findViewById(R.id.etB);
        EditText etC = form.findViewById(R.id.etC);
        EditText etExtra = form.findViewById(R.id.etExtra);
        EditText[] fields = {etQty, etA, etB, etC, etExtra};

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, EstimateEngine.CATEGORIES);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);

        ArrayList<DbHelper.Mix> concreteMixes = new ArrayList<>();
        ArrayList<String> mixNames = new ArrayList<>();
        for (DbHelper.Mix m : db.getMixes()) {
            if (m.kind.equals("concrete")) {
                concreteMixes.add(m);
                mixNames.add(m.name);
            }
        }
        ArrayAdapter<String> mixAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, mixNames);
        mixAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMix.setAdapter(mixAdapter);
        if (concreteMixes.size() > 1) spMix.setSelection(1); // 1:2:4

        final boolean[] skipDefaults = {existing != null};
        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                for (int i = 0; i < 5; i++) {
                    fields[i].setHint(HINTS[position][i]);
                    fields[i].setVisibility(
                            HINTS[position][i].startsWith("(") ? View.GONE : View.VISIBLE);
                }
                spMix.setVisibility(EstimateEngine.isConcrete(EstimateEngine.CATEGORIES[position])
                        ? View.VISIBLE : View.GONE);
                if (!skipDefaults[0]) {
                    etExtra.setText(DEFAULT_STEEL[position] > 0
                            ? String.valueOf(DEFAULT_STEEL[position]) : "");
                    if (position == 4) etC.setText("9");
                    else if (position == 5) etC.setText("0.5");
                    else etC.setText("");
                }
                skipDefaults[0] = false;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        if (existing != null) {
            spCategory.setSelection(indexOf(EstimateEngine.CATEGORIES, existing.category));
            etFloor.setText(String.valueOf(existing.floor));
            etName.setText(existing.name);
            etQty.setText(EstimateEngine.fmt(existing.qty));
            etA.setText(EstimateEngine.fmt(existing.a));
            etB.setText(EstimateEngine.fmt(existing.b));
            etC.setText(EstimateEngine.fmt(existing.c));
            etExtra.setText(EstimateEngine.fmt(existing.extra));
            for (int i = 0; i < concreteMixes.size(); i++) {
                if (concreteMixes.get(i).id == existing.mixId) spMix.setSelection(i);
            }
        } else {
            etFloor.setText("1");
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.menu_add_element)
                .setView(form)
                .setPositiveButton(R.string.btn_save, (d, w) -> {
                    DbHelper.Element e = existing != null ? existing : new DbHelper.Element();
                    e.projectId = projectId;
                    e.category = EstimateEngine.CATEGORIES[spCategory.getSelectedItemPosition()];
                    e.name = etName.getText().toString().trim();
                    try {
                        e.floor = Integer.parseInt(etFloor.getText().toString().trim());
                        e.qty = val(etQty);
                        e.a = val(etA);
                        e.b = val(etB);
                        e.c = val(etC);
                        e.extra = val(etExtra);
                    } catch (NumberFormatException ex) {
                        Toast.makeText(requireContext(), R.string.msg_fill_all,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (EstimateEngine.isConcrete(e.category) && !concreteMixes.isEmpty()) {
                        e.mixId = concreteMixes.get(spMix.getSelectedItemPosition()).id;
                    }
                    if (e.name.isEmpty()) e.name = e.category;
                    if (existing == null) db.addElement(e);
                    else db.updateElement(e);
                    refresh();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}