package com.example.seekhna;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;

public class TasksFragment extends BaseListFragment {
    ArrayList<DbHelper.Task> items = new ArrayList<>();

    @Override
    protected void load() {
        items = db.getTasks();
        for (DbHelper.Task t : items) {
            ids.add(t.id);
            rows.add(new String[]{t.title,
                    t.progress == 100 ? "Done" : "In progress", t.progress + "%"});
        }
    }

    @Override
    protected void onRowClick(int position) {
        DbHelper.Task t = items.get(position);
        View form = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_progress, null);
        TextView tvPct = form.findViewById(R.id.tvPct);
        SeekBar sb = form.findViewById(R.id.sbProgress);
        sb.setProgress(t.progress);
        tvPct.setText(t.progress + "%");
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar s, int value, boolean fromUser) {
                tvPct.setText(value + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar s) { }

            @Override
            public void onStopTrackingTouch(SeekBar s) { }
        });
        new AlertDialog.Builder(requireContext())
                .setTitle(t.title)
                .setView(form)
                .setPositiveButton(R.string.btn_save, (d, w) -> {
                    db.updateTaskProgress(t.id, sb.getProgress());
                    if (sb.getProgress() == 100) {
                        NotificationHelper.show(requireContext(), "Task completed", t.title);
                    }
                    refresh();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    protected void deleteRow(int id) {
        db.deleteTask(id);
    }

    @Override
    protected int emptyTextRes() {
        return R.string.empty_tasks;
    }

    @Override
    public void onAddClicked() {
        EditText input = new EditText(requireContext());
        input.setHint(R.string.hint_task);
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_add_task)
                .setView(input)
                .setPositiveButton(R.string.btn_save, (d, w) -> {
                    String title = input.getText().toString().trim();
                    if (!title.isEmpty()) {
                        db.addTask(title);
                        refresh();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}