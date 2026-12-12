package com.example.seekhna;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class UnitConverterActivity extends AppCompatActivity {
    // marla = 272.25 sq ft (some housing societies use 225 sq ft)
    final String[][] NAMES = {
            {"Feet (ft)", "Meter (m)", "Inch (in)", "Centimeter (cm)", "Yard / Gaz", "Millimeter (mm)"},
            {"Square feet", "Square meter", "Square yard", "Marla (272.25 sq ft)", "Kanal (20 marla)"},
            {"Cubic feet (cft)", "Cubic meter", "Cubic yard", "Liter"},
            {"Kilogram (kg)", "Ton (metric)", "Pound (lb)", "Maund (40 kg)", "Cement bag (50 kg)"}
    };
    final double[][] FACTORS = {
            {0.3048, 1, 0.0254, 0.01, 0.9144, 0.001},
            {0.09290304, 1, 0.83612736, 25.29285, 505.857},
            {0.0283168, 1, 0.764555, 0.001},
            {1, 1000, 0.45359237, 40, 50}
    };

    Spinner spCategory, spFrom, spTo;
    EditText etValue;
    TextView tvResult;

    final AdapterView.OnItemSelectedListener convertListener =
            new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    convert();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) { }
            };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_unit_converter);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.title_converter);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        spCategory = findViewById(R.id.spCategory);
        spFrom = findViewById(R.id.spFrom);
        spTo = findViewById(R.id.spTo);
        etValue = findViewById(R.id.etValue);
        tvResult = findViewById(R.id.tvResult);

        ArrayAdapter<CharSequence> catAdapter = ArrayAdapter.createFromResource(this,
                R.array.converter_categories, android.R.layout.simple_spinner_item);
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(catAdapter);

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                loadUnits(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
        spFrom.setOnItemSelectedListener(convertListener);
        spTo.setOnItemSelectedListener(convertListener);

        etValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                convert();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    void loadUnits(int category) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, NAMES[category]);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFrom.setAdapter(adapter);
        spTo.setAdapter(adapter);
        spTo.setSelection(1);
        convert();
    }

    void convert() {
        int c = spCategory.getSelectedItemPosition();
        int from = spFrom.getSelectedItemPosition();
        int to = spTo.getSelectedItemPosition();
        if (c < 0 || from < 0 || to < 0) return;

        String text = etValue.getText().toString().trim();
        if (text.isEmpty()) {
            tvResult.setText("-");
            return;
        }
        try {
            double value = Double.parseDouble(text);
            double result = value * FACTORS[c][from] / FACTORS[c][to];
            DecimalFormat df = new DecimalFormat("#,##0.####",
                    DecimalFormatSymbols.getInstance(Locale.US));
            tvResult.setText(df.format(result) + " " + NAMES[c][to]);
        } catch (NumberFormatException e) {
            tvResult.setText("-");
        }
    }
}