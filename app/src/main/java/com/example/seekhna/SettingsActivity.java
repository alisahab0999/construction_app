package com.example.seekhna;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;

public class SettingsActivity extends AppCompatActivity {
    final String[] MIX = {"1:1.5:3", "1:2:4", "1:3:6"};
    EditText etWaste;
    Spinner spMix, spCity;
    SwitchCompat swNotify;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.title_settings);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        etWaste = findViewById(R.id.etWaste);
        spMix = findViewById(R.id.spMix);
        spCity = findViewById(R.id.spCity);
        swNotify = findViewById(R.id.swNotify);

        ArrayAdapter<String> mixAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, MIX);
        mixAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMix.setAdapter(mixAdapter);

        ArrayAdapter<String> cityAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Prefs.CITIES);
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCity.setAdapter(cityAdapter);

        // load saved values
        etWaste.setText(Prefs.getWaste(this));
        spMix.setSelection(Prefs.getMix(this));
        spCity.setSelection(Prefs.getCity(this));
        swNotify.setChecked(Prefs.getNotify(this));
        ((TextView) findViewById(R.id.tvLastSync))
                .setText(getString(R.string.label_last_sync, Prefs.getLastSync(this)));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    public void save(View v) {
        String w = etWaste.getText().toString().trim();
        if (w.isEmpty()) w = "5";
        Prefs.setWaste(this, w);
        Prefs.setMix(this, spMix.getSelectedItemPosition());
        Prefs.setCity(this, spCity.getSelectedItemPosition());
        Prefs.setNotify(this, swNotify.isChecked());
        Toast.makeText(this, R.string.msg_settings_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}