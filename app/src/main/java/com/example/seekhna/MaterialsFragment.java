package com.example.seekhna;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;

public class MaterialsFragment extends Fragment implements Addable {
    ListView listView;
    DbHelper db;
    ArrayList<Material> materials;
    MaterialAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_materials, container, false);
        listView = view.findViewById(R.id.listMaterials);
        db = new DbHelper(requireContext());
        loadData();
        registerForContextMenu(listView);

        listView.setOnItemClickListener((parent, v, position, id) -> {
            Material m = materials.get(position);
            Toast.makeText(requireContext(),
                    m.name + ": Rs " + m.price, Toast.LENGTH_SHORT).show();
        });
        return view;
    }

    void loadData() {
        materials = db.getAllMaterials();
        adapter = new MaterialAdapter(requireContext(), materials);
        listView.setAdapter(adapter);
    }

    @Override
    public void onAddClicked() {
        showMaterialDialog(null);
    }

    // existing == null means "add new", otherwise "edit this one"
    void showMaterialDialog(Material existing) {
        View form = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_material, null);
        EditText etName = form.findViewById(R.id.etDlgName);
        EditText etPrice = form.findViewById(R.id.etDlgPrice);
        EditText etUnit = form.findViewById(R.id.etDlgUnit);

        if (existing != null) {
            etName.setText(existing.name);
            etPrice.setText(String.valueOf(existing.price));
            etUnit.setText(existing.unit);
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(existing == null ? R.string.dialog_add_title
                        : R.string.dialog_edit_title)
                .setView(form)
                .setPositiveButton(R.string.btn_save, (d, which) -> {
                    String name = etName.getText().toString().trim();
                    String priceText = etPrice.getText().toString().trim();
                    String unit = etUnit.getText().toString().trim();

                    if (name.isEmpty() || priceText.isEmpty() || unit.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.msg_fill_all,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        double price = Double.parseDouble(priceText);
                        if (existing == null) {
                            db.addMaterial(name, price, unit);
                        } else {
                            db.updateMaterial(existing.id, name, price, unit);
                        }
                        loadData();
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), R.string.msg_fill_all,
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) menuInfo;
        menu.setHeaderTitle(materials.get(info.position).name);
        requireActivity().getMenuInflater().inflate(R.menu.menu_context, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!isResumed()) return false; // only the visible tab handles it
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        Material m = materials.get(info.position);

        if (item.getItemId() == R.id.ctx_edit) {
            showMaterialDialog(m);
            return true;
        } else if (item.getItemId() == R.id.ctx_delete) {
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.delete_title)
                    .setMessage(m.name)
                    .setPositiveButton(R.string.menu_delete, (d, which) -> {
                        db.deleteMaterial(m.id);
                        loadData();
                    })
                    .setNegativeButton(R.string.btn_cancel, null)
                    .show();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}