package com.example.seekhna;

import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;

public abstract class BaseListFragment extends Fragment implements Addable {
    protected ListView listView;
    protected TextView tvHeader, tvEmpty;
    protected DbHelper db;
    protected ArrayList<Integer> ids = new ArrayList<>();
    protected ArrayList<String[]> rows = new ArrayList<>();
    protected TwoLineAdapter adapter;

    protected abstract void load();
    protected abstract void onRowClick(int position);
    protected abstract void deleteRow(int id);
    protected abstract int emptyTextRes();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_list, container, false);
        listView = view.findViewById(R.id.listItems);
        tvHeader = view.findViewById(R.id.tvHeader);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        tvEmpty.setText(emptyTextRes());
        listView.setEmptyView(tvEmpty);

        db = new DbHelper(requireContext());
        adapter = new TwoLineAdapter(requireContext(), rows);
        listView.setAdapter(adapter);
        listView.setOnItemClickListener((p, v, position, id) -> onRowClick(position));
        registerForContextMenu(listView);
        refresh();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (adapter != null) refresh();
    }

    protected void refresh() {
        ids.clear();
        rows.clear();
        load();
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        requireActivity().getMenuInflater().inflate(R.menu.menu_delete, menu);
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!isResumed()) return false; // only the visible tab handles it
        if (item.getItemId() == R.id.ctx_delete) {
            AdapterView.AdapterContextMenuInfo info =
                    (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
            int id = ids.get(info.position);
            new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.delete_title)
                    .setPositiveButton(R.string.menu_delete, (d, w) -> {
                        deleteRow(id);
                        refresh();
                    })
                    .setNegativeButton(R.string.btn_cancel, null)
                    .show();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}