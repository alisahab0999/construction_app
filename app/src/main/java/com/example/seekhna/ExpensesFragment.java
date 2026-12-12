package com.example.seekhna;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import java.util.ArrayList;

public class ExpensesFragment extends BaseListFragment {
    ArrayList<DbHelper.Expense> items = new ArrayList<>();

    @Override
    protected void load() {
        items = db.getExpenses();
        for (DbHelper.Expense e : items) {
            ids.add(e.id);
            rows.add(new String[]{e.title, e.date, "Rs " + ReportHelper.money(e.amount)});
        }
        tvHeader.setVisibility(View.VISIBLE);
        tvHeader.setText(getString(R.string.total_spent,
                ReportHelper.money(db.getExpenseTotal())));
    }

    @Override
    protected void onRowClick(int position) {
        DbHelper.Expense e = items.get(position);
        Toast.makeText(requireContext(),
                e.title + ": Rs " + ReportHelper.money(e.amount), Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void deleteRow(int id) {
        db.deleteExpense(id);
    }

    @Override
    protected int emptyTextRes() {
        return R.string.empty_expenses;
    }

    @Override
    public void onAddClicked() {
        View form = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_expense, null);
        EditText etTitle = form.findViewById(R.id.etExpTitle);
        EditText etAmount = form.findViewById(R.id.etExpAmount);
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.dialog_add_expense)
                .setView(form)
                .setPositiveButton(R.string.btn_save, (d, w) -> {
                    String title = etTitle.getText().toString().trim();
                    String amountText = etAmount.getText().toString().trim();
                    if (title.isEmpty() || amountText.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.msg_fill_all,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        db.addExpense(title, Double.parseDouble(amountText));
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