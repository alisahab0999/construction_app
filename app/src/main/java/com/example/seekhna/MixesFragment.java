package com.example.seekhna;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;
import java.util.Locale;

public class MixesFragment extends BaseListFragment {
    static final String[] KINDS = {"concrete", "mortar"};
    ArrayList<DbHelper.Mix> items = new ArrayList<>();

    @Override
    protected void load() {
        tvHeader.setVisibility(View.VISIBLE);
        tvHeader.setText(R.string.mix_hint);
        tvHeader.setTextSize(13);
        items = db.getMixes();
        for (DbHelper.Mix m : items) {
            ids.add(m.id);
            String ratio = m.kind.equals("mortar")
                    ? EstimateEngine.fmt(m.cement) + ":" + EstimateEngine.fmt(m.sand)
                    : EstimateEngine.fmt(m.cement) + ":" + EstimateEngine.fmt(m.sand) + ":"
                    + EstimateEngine.fmt(m.crush);
            rows.add(new String[]{m.name,
                    ratio + " " + m.kind + ", water "
                            + String.format(Locale.US, "%.0f", EstimateEngine.waterLitersPerCft(m))
                            + " L per cft",
                    "Rs " + ReportHelper.money(EstimateEngine.mixCostPerCft(db, m)) + " /cft"});
        }
    }

    @Override
    protected void onRowClick(int position) {
        showMixDialog(items.get(position));
    }

    @Override
    protected void deleteRow(int id) {
        db.deleteMix(id);
    }

    @Override
    protected int emptyTextRes() {
        return R.string.empty_mixes;
    }

    @Override
    public void onAddClicked() {
        showMixDialog(null);
    }

    void showMixDialog(DbHelper.Mix existing) {
        View form = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_mix, null);
        EditText etName = form.findViewById(R.id.etMixName);
        Spinner spKind = form.findViewById(R.id.spKind);
        EditText etCement = form.findViewById(R.id.etCement);
        EditText etSand = form.findViewById(R.id.etSand);
        EditText etCrush = form.findViewById(R.id.etCrush);
        EditText etWater = form.findViewById(R.id.etWater);

        ArrayAdapter<String> kindAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item, KINDS);
        kindAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spKind.setAdapter(kindAdapter);

        if (existing != null) {
            etName.setText(existing.name);
            spKind.setSelection(existing.kind.equals("mortar") ? 1 : 0);
            etCement.setText(EstimateEngine.fmt(existing.cement));
            etSand.setText(EstimateEngine.fmt(existing.sand));
            etCrush.setText(EstimateEngine.fmt(existing.crush));
            etWater.setText(EstimateEngine.fmt(existing.water));
        } else {
            etCement.setText("1");
            etWater.setText("0.5");
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.title_mixes)
                .setView(form)
                .setPositiveButton(R.string.btn_save, (d, w) -> {
                    String name = etName.getText().toString().trim();
                    try {
                        double cement = Double.parseDouble(etCement.getText().toString().trim());
                        double sand = Double.parseDouble(etSand.getText().toString().trim());
                        double crush = etCrush.getText().toString().trim().isEmpty() ? 0
                                : Double.parseDouble(etCrush.getText().toString().trim());
                        double water = Double.parseDouble(etWater.getText().toString().trim());
                        String kind = KINDS[spKind.getSelectedItemPosition()];
                        if (name.isEmpty() || cement <= 0) {
                            Toast.makeText(requireContext(), R.string.msg_fill_all,
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (existing == null) db.addMix(name, kind, cement, sand, crush, water);
                        else db.updateMix(existing.id, name, kind, cement, sand, crush, water);
                        refresh();
                    } catch (NumberFormatException ex) {
                        Toast.makeText(requireContext(), R.string.msg_fill_all,
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}