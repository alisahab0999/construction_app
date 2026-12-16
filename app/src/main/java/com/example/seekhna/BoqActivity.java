package com.example.seekhna;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;

public class BoqActivity extends AppCompatActivity {
    String report = "";
    String projectName = "Project";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_boq);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle(R.string.menu_boq);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        DbHelper db = new DbHelper(this);
        DbHelper.Project p = db.getProject(getIntent().getIntExtra("projectId", -1));
        if (p == null) {
            finish();
            return;
        }
        projectName = p.name;
        report = build(db, p);
        ((TextView) findViewById(R.id.tvBoq)).setText(report);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    String qtyText(double q) {
        return String.format(Locale.US, q >= 100 ? "%,.0f" : "%,.1f", q);
    }

    String build(DbHelper db, DbHelper.Project p) {
        double waste = 5;
        try {
            waste = Double.parseDouble(Prefs.getWaste(this));
        } catch (NumberFormatException ex) {
            // keep 5
        }
        ArrayList<DbHelper.Element> elements = db.getElements(p.id);
        StringBuilder sb = new StringBuilder();
        sb.append("BILL OF QUANTITIES\n");
        sb.append("Project: ").append(p.name).append(" (").append(p.type).append(")\n");
        if (p.area > 0) {
            sb.append("Covered area: ").append(ReportHelper.money(p.area)).append(" sq ft\n");
        }
        sb.append("Wastage allowance: ").append(EstimateEngine.fmt(waste)).append("%\n");
        sb.append("Date: ").append(p.date).append("\n");

        LinkedHashMap<String, double[]> totals = new LinkedHashMap<>();
        LinkedHashMap<String, Double> groups = new LinkedHashMap<>();
        groups.put("Structure", 0.0);
        groups.put("Masonry and plaster", 0.0);
        groups.put("Finishing", 0.0);
        groups.put("Other items", 0.0);
        LinkedHashSet<String> missing = new LinkedHashSet<>();
        double grand = 0;
        int currentFloor = Integer.MIN_VALUE;

        for (DbHelper.Element e : elements) {
            if (e.floor != currentFloor) {
                currentFloor = e.floor;
                sb.append("\n=== FLOOR ").append(currentFloor).append(" ===\n");
            }
            EstimateEngine.Result r = EstimateEngine.compute(db, e, waste);
            sb.append("\n").append(e.category).append(": ").append(e.name).append("\n");
            sb.append("  ").append(EstimateEngine.describe(e)).append("\n");
            for (EstimateEngine.Line l : r.lines) {
                sb.append("  ").append(l.label).append(": ").append(qtyText(l.qty))
                        .append(" ").append(l.unit);
                if (l.priceMissing) {
                    sb.append(" (price missing)");
                    missing.add(l.label);
                } else {
                    sb.append(" - Rs ").append(ReportHelper.money(l.cost));
                }
                sb.append("\n");
                String key = l.label + " (" + l.unit + ")";
                double[] t = totals.get(key);
                if (t == null) {
                    t = new double[2];
                    totals.put(key, t);
                }
                t[0] += l.qty;
                t[1] += l.cost;
            }
            sb.append("  Subtotal: Rs ").append(ReportHelper.money(r.total)).append("\n");
            String g = EstimateEngine.group(e.category);
            groups.put(g, groups.get(g) + r.total);
            grand += r.total;
        }

        sb.append("\n=== MATERIAL TOTALS ===\n");
        for (String key : totals.keySet()) {
            double[] t = totals.get(key);
            sb.append(key).append(": ").append(qtyText(t[0])).append(" - Rs ")
                    .append(ReportHelper.money(t[1])).append("\n");
        }

        sb.append("\n=== COST BY GROUP ===\n");
        for (String g : groups.keySet()) {
            if (groups.get(g) > 0) {
                sb.append(g).append(": Rs ").append(ReportHelper.money(groups.get(g))).append("\n");
            }
        }
        sb.append("\nGRAND TOTAL: Rs ").append(ReportHelper.money(grand)).append("\n");
        if (p.area > 0) {
            sb.append("Cost per sq ft: Rs ").append(ReportHelper.money(grand / p.area)).append("\n");
        }
        if (!missing.isEmpty()) {
            sb.append("\nPrices missing in your Price List for: ")
                    .append(missing.toString()).append("\n");
        }
        sb.append("\nPreliminary estimate based on the dimensions entered and common rules of "
                + "thumb. Member sizes and steel must come from the structural drawings. "
                + "Verify quantities and prices before buying or building.");
        return sb.toString();
    }

    public void sharePdf(View v) {
        ReportHelper.sharePdf(this, projectName + " - BOQ", report);
    }
}