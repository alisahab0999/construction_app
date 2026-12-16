package com.example.seekhna;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.Locale;

public class EstimatorActivity extends AppCompatActivity {
    final String[] TYPE_NAMES = {"Brickwork", "Concrete and Steel", "Plaster"};
    final String[] MIX = {"1:1.5:3", "1:2:4", "1:3:6"};

    Spinner spType, spMix;
    EditText etProject, etL, etH, etT, etSteel, etWaste;
    TextView tvResult;
    View cardResult;
    DbHelper db;
    String lastReport = "";
    double lastTotal = 0;
    int lastType = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_estimator);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.title_estimator);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = new DbHelper(this);
        spType = findViewById(R.id.spType);
        spMix = findViewById(R.id.spMix);
        etProject = findViewById(R.id.etProject);
        etL = findViewById(R.id.etL);
        etH = findViewById(R.id.etH);
        etT = findViewById(R.id.etT);
        etSteel = findViewById(R.id.etSteel);
        etWaste = findViewById(R.id.etWaste);
        tvResult = findViewById(R.id.tvResult);
        cardResult = findViewById(R.id.cardResult);

        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(this,
                R.array.estimator_types, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(typeAdapter);

        ArrayAdapter<String> mixAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, MIX);
        mixAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMix.setAdapter(mixAdapter);
        spMix.setSelection(Prefs.getMix(this));
        etWaste.setText(Prefs.getWaste(this));

        spType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateFields(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
        updateFields(0);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    void updateFields(int type) {
        boolean concrete = (type == 1);
        etSteel.setVisibility(concrete ? View.VISIBLE : View.GONE);
        spMix.setVisibility(concrete ? View.VISIBLE : View.GONE);
        if (type == 0) {
            etL.setHint(R.string.hint_length);
            etH.setHint(R.string.hint_height);
            etT.setHint(R.string.hint_wall_thickness);
        } else if (type == 1) {
            etL.setHint(R.string.hint_length);
            etH.setHint(R.string.hint_width);
            etT.setHint(R.string.hint_depth);
        } else {
            etL.setHint(R.string.hint_length);
            etH.setHint(R.string.hint_height);
            etT.setHint(R.string.hint_plaster_thickness);
        }
        cardResult.setVisibility(View.GONE);
    }

    double num(EditText e) {
        try {
            return Double.parseDouble(e.getText().toString().trim());
        } catch (NumberFormatException ex) {
            return Double.NaN;
        }
    }

    // adds one line "Cement: 6.2 bags - Rs 8,990" and returns its cost
    double addLine(StringBuilder sb, String label, double qty, String unit,
                   String priceName, double perUnit) {
        double price = db.getPrice(priceName);
        String q = String.format(Locale.US, qty >= 100 ? "%,.0f" : "%,.1f", qty);
        sb.append(label).append(": ").append(q).append(" ").append(unit);
        if (price < 0) {
            sb.append(" (price not in Price List)\n");
            return 0;
        }
        double cost = qty / perUnit * price;
        sb.append(" - Rs ").append(ReportHelper.money(cost)).append("\n");
        return cost;
    }

    public void calculate(View v) {
        int type = spType.getSelectedItemPosition();
        double l = num(etL), h = num(etH), t = num(etT), waste = num(etWaste);
        if (Double.isNaN(l) || Double.isNaN(h) || Double.isNaN(t)
                || l <= 0 || h <= 0 || t <= 0) {
            Toast.makeText(this, R.string.msg_fill_all, Toast.LENGTH_SHORT).show();
            return;
        }
        if (Double.isNaN(waste) || waste < 0) waste = 0;
        double f = 1 + waste / 100.0;

        StringBuilder sb = new StringBuilder();
        double total = 0;

        if (type == 0) { // Brickwork, mortar 1:6
            double vol = l * h * (t / 12.0);
            double mortarDry = vol * 0.25 * 1.27;
            sb.append("BRICKWORK ESTIMATE\n");
            sb.append(String.format(Locale.US, "Wall: %.1f x %.1f ft, %.1f in thick\n", l, h, t));
            sb.append(String.format(Locale.US, "Volume: %.1f cft\n", vol));
            sb.append(String.format(Locale.US, "Wastage: %.0f%%\n\n", waste));
            total += addLine(sb, "Bricks", vol * 13.5 * f, "pcs", "Bricks", 1000);
            total += addLine(sb, "Cement", mortarDry / 7 / 1.25 * f, "bags", "Cement", 1);
            total += addLine(sb, "Sand", mortarDry * 6 / 7 * f, "cft", "Sand", 1);
            sb.append("\nAssumed: 13.5 bricks per cft, mortar 1:6.\n");
        } else if (type == 1) { // Concrete and steel
            String[] parts = MIX[spMix.getSelectedItemPosition()].split(":");
            double a = Double.parseDouble(parts[0]);
            double b = Double.parseDouble(parts[1]);
            double c = Double.parseDouble(parts[2]);
            double s = a + b + c;
            double steelPct = num(etSteel);
            if (Double.isNaN(steelPct) || steelPct < 0) steelPct = 0;
            double vol = l * h * (t / 12.0);
            double dry = vol * 1.54;
            sb.append("CONCRETE AND STEEL ESTIMATE\n");
            sb.append(String.format(Locale.US, "Size: %.1f x %.1f ft, %.1f in deep\n", l, h, t));
            sb.append(String.format(Locale.US, "Volume: %.1f cft\n", vol));
            sb.append("Mix: ").append(MIX[spMix.getSelectedItemPosition()]).append("\n");
            sb.append(String.format(Locale.US, "Steel: %.1f%% of volume, wastage: %.0f%%\n\n",
                    steelPct, waste));
            total += addLine(sb, "Cement", dry * (a / s) / 1.25 * f, "bags", "Cement", 1);
            total += addLine(sb, "Sand", dry * (b / s) * f, "cft", "Sand", 1);
            total += addLine(sb, "Crush", dry * (c / s) * f, "cft", "Crush", 1);
            double steelKg = vol * 0.0283168 * (steelPct / 100.0) * 7850 * f;
            total += addLine(sb, "Steel", steelKg, "kg", "Steel Rebar", 1);
            sb.append("\nAssumed: dry volume 1.54 x wet, 1 bag = 1.25 cft.\n");
        } else { // Plaster, mortar 1:4
            double area = l * h;
            double dry = area * (t / 12.0) * 1.27;
            sb.append("PLASTER ESTIMATE\n");
            sb.append(String.format(Locale.US, "Area: %.1f x %.1f ft = %.1f sq ft\n", l, h, area));
            sb.append(String.format(Locale.US, "Thickness: %.2f in, wastage: %.0f%%\n\n", t, waste));
            total += addLine(sb, "Cement", dry / 5 / 1.25 * f, "bags", "Cement", 1);
            total += addLine(sb, "Sand", dry * 4 / 5 * f, "cft", "Sand", 1);
            sb.append("\nAssumed: mortar 1:4, dry volume 1.27 x wet.\n");
        }

        sb.append("\nTOTAL: Rs ").append(ReportHelper.money(total)).append("\n");
        sb.append("\nPrices come from your Price List. This is an approximate estimate "
                + "based on common rules of thumb. Verify quantities and prices before "
                + "buying or building.");

        lastReport = sb.toString();
        lastTotal = total;
        lastType = type;
        tvResult.setText(lastReport);
        cardResult.setVisibility(View.VISIBLE);
    }

    public void saveProject(View v) {
        String name = etProject.getText().toString().trim();
        if (name.isEmpty()) {
            etProject.setError(getString(R.string.msg_need_project));
            return;
        }
        db.addEstimate(name, TYPE_NAMES[lastType], lastReport, lastTotal);
        Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
    }

    public void sharePdf(View v) {
        String name = etProject.getText().toString().trim();
        if (name.isEmpty()) name = TYPE_NAMES[lastType] + " Estimate";
        ReportHelper.sharePdf(this, name, lastReport);
    }
}