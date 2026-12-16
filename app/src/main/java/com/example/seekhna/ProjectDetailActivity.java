package com.example.seekhna;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ProjectDetailActivity extends AppCompatActivity {
    int projectId;
    ElementsFragment fragment;
    DbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_host);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = new DbHelper(this);
        projectId = getIntent().getIntExtra("projectId", -1);
        DbHelper.Project p = db.getProject(projectId);
        getSupportActionBar().setTitle(p != null ? p.name : "Project");

        fragment = ElementsFragment.newInstance(projectId);
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer, fragment).commit();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_project_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_add_element) {
            fragment.onAddClicked();
            return true;
        } else if (id == R.id.action_copy_floor) {
            copyFloorDialog();
            return true;
        } else if (id == R.id.action_boq) {
            Intent i = new Intent(this, BoqActivity.class);
            i.putExtra("projectId", projectId);
            startActivity(i);
            return true;
        } else if (id == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    void copyFloorDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(48, 24, 48, 0);
        EditText from = new EditText(this);
        from.setHint(R.string.hint_copy_from);
        from.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText to = new EditText(this);
        to.setHint(R.string.hint_copy_to);
        to.setInputType(InputType.TYPE_CLASS_NUMBER);
        box.addView(from);
        box.addView(to);

        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_copy_floor)
                .setView(box)
                .setPositiveButton(R.string.btn_save, (d, w) -> {
                    try {
                        int f = Integer.parseInt(from.getText().toString().trim());
                        int t = Integer.parseInt(to.getText().toString().trim());
                        db.copyFloor(projectId, f, t);
                        fragment.refresh();
                        Toast.makeText(this, R.string.msg_floor_copied, Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException ex) {
                        Toast.makeText(this, R.string.msg_fill_all, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }
}