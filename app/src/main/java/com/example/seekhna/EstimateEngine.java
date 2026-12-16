package com.example.seekhna;

import java.util.ArrayList;
import java.util.Locale;

public class EstimateEngine {
    public static final String[] CATEGORIES = {"Footing", "Column", "Beam", "Slab",
            "Wall", "Plaster", "Flooring", "Paint", "Custom"};

    public static class Line {
        public String label, unit;
        public double qty, cost;
        public boolean priceMissing;
    }

    public static class Result {
        public ArrayList<Line> lines = new ArrayList<>();
        public double total;
    }

    public static boolean isConcrete(String category) {
        return category.equals("Footing") || category.equals("Column")
                || category.equals("Beam") || category.equals("Slab");
    }

    public static String group(String category) {
        if (isConcrete(category)) return "Structure";
        if (category.equals("Wall") || category.equals("Plaster")) return "Masonry and plaster";
        if (category.equals("Flooring") || category.equals("Paint")) return "Finishing";
        return "Other items";
    }

    public static String fmt(double v) {
        String s = String.format(Locale.US, "%.2f", v);
        if (s.contains(".")) {
            s = s.replaceAll("0+$", "");
            s = s.replaceAll("\\.$", "");
        }
        return s;
    }

    // quantity from the Price List, cost = qty / perUnit * price
    private static void add(Result r, DbHelper db, String label, double qty, String unit,
                            String priceName, double perUnit, boolean optional) {
        Line l = new Line();
        l.label = label;
        l.qty = qty;
        l.unit = unit;
        double price = db.getPrice(priceName);
        if (price < 0) {
            l.priceMissing = !optional;
            l.cost = 0;
        } else {
            l.cost = qty / perUnit * price;
        }
        r.lines.add(l);
        r.total += l.cost;
    }

    // quantity with a rate typed by the user
    private static void addRate(Result r, String label, double qty, String unit, double rate) {
        Line l = new Line();
        l.label = label;
        l.qty = qty;
        l.unit = unit;
        l.cost = qty * rate;
        r.lines.add(l);
        r.total += l.cost;
    }

    public static Result compute(DbHelper db, DbHelper.Element e, double wastePct) {
        Result r = new Result();
        double f = 1 + wastePct / 100.0;

        switch (e.category) {
            case "Footing":
            case "Column":
            case "Beam":
            case "Slab": {
                double vol;
                if (e.category.equals("Footing")) {
                    vol = e.qty * e.a * e.b * (e.c / 12.0);          // count, L ft, W ft, depth in
                } else if (e.category.equals("Column")) {
                    vol = e.qty * (e.a / 12.0) * (e.b / 12.0) * e.c; // count, W in, D in, height ft
                } else if (e.category.equals("Beam")) {
                    vol = e.qty * e.a * (e.b / 12.0) * (e.c / 12.0); // count, L ft, W in, D in
                } else {
                    vol = e.qty * e.a * e.b * (e.c / 12.0);          // count, L ft, W ft, thickness in
                }
                DbHelper.Mix mix = db.getMix(e.mixId);
                if (mix == null) {
                    mix = new DbHelper.Mix();
                    mix.cement = 1;
                    mix.sand = 2;
                    mix.crush = 4;
                    mix.water = 0.5;
                }
                double s = mix.cement + mix.sand + mix.crush;
                double dry = vol * 1.54;
                double bags = dry * (mix.cement / s) / 1.25 * f;
                add(r, db, "Cement", bags, "bags", "Cement", 1, false);
                add(r, db, "Sand", dry * (mix.sand / s) * f, "cft", "Sand", 1, false);
                add(r, db, "Crush", dry * (mix.crush / s) * f, "cft", "Crush", 1, false);
                add(r, db, "Steel", vol * 0.0283168 * (e.extra / 100.0) * 7850 * f,
                        "kg", "Steel Rebar", 1, false);
                add(r, db, "Water", bags * 50 * mix.water, "liters", "Water", 1, true);
                break;
            }
            case "Wall": {
                double vol = e.qty * e.a * e.b * (e.c / 12.0);       // count, L ft, H ft, thickness in
                double mortarDry = vol * 0.25 * 1.27;                // mortar 1:6
                add(r, db, "Bricks", vol * 13.5 * f, "pcs", "Bricks", 1000, false);
                add(r, db, "Cement", mortarDry / 7 / 1.25 * f, "bags", "Cement", 1, false);
                add(r, db, "Sand", mortarDry * 6 / 7 * f, "cft", "Sand", 1, false);
                break;
            }
            case "Plaster": {
                double area = e.qty * e.a * e.b;                     // sides, L ft, H ft
                double dry = area * (e.c / 12.0) * 1.27;             // mortar 1:4
                add(r, db, "Cement", dry / 5 / 1.25 * f, "bags", "Cement", 1, false);
                add(r, db, "Sand", dry * 4 / 5 * f, "cft", "Sand", 1, false);
                break;
            }
            case "Flooring":
                addRate(r, "Flooring", e.qty * e.a * e.b * f, "sq ft", e.extra);
                break;
            case "Paint":
                addRate(r, "Paint", e.qty * e.a * e.b, "sq ft", e.extra);
                break;
            default:
                addRate(r, e.name, e.qty, "units", e.extra);
        }
        return r;
    }

    public static String describe(DbHelper.Element e) {
        switch (e.category) {
            case "Footing":
                return fmt(e.qty) + " x " + fmt(e.a) + " x " + fmt(e.b) + " ft, "
                        + fmt(e.c) + " in deep";
            case "Column":
                return fmt(e.qty) + " x " + fmt(e.a) + " x " + fmt(e.b) + " in, "
                        + fmt(e.c) + " ft high";
            case "Beam":
                return fmt(e.qty) + " x " + fmt(e.a) + " ft long, " + fmt(e.b) + " x "
                        + fmt(e.c) + " in";
            case "Slab":
                return fmt(e.qty) + " x " + fmt(e.a) + " x " + fmt(e.b) + " ft, "
                        + fmt(e.c) + " in thick";
            case "Wall":
                return fmt(e.qty) + " x " + fmt(e.a) + " ft long, " + fmt(e.b)
                        + " ft high, " + fmt(e.c) + " in thick";
            case "Plaster":
                return fmt(e.qty) + " side(s), " + fmt(e.a) + " x " + fmt(e.b) + " ft, "
                        + fmt(e.c) + " in";
            case "Flooring":
            case "Paint":
                return fmt(e.qty) + " x " + fmt(e.a) + " x " + fmt(e.b) + " ft at Rs "
                        + fmt(e.extra) + "/sq ft";
            default:
                return fmt(e.qty) + " units at Rs " + fmt(e.extra);
        }
    }

    // ---------- Mixes ----------
    public static double mixCostPerCft(DbHelper db, DbHelper.Mix m) {
        double dryFactor = m.kind.equals("mortar") ? 1.27 : 1.54;
        double s = m.cement + m.sand + m.crush;
        if (s <= 0) return 0;
        double pc = Math.max(db.getPrice("Cement"), 0);
        double ps = Math.max(db.getPrice("Sand"), 0);
        double pk = Math.max(db.getPrice("Crush"), 0);
        double pw = Math.max(db.getPrice("Water"), 0);
        double bags = dryFactor * (m.cement / s) / 1.25;
        return bags * pc + dryFactor * (m.sand / s) * ps
                + dryFactor * (m.crush / s) * pk + waterLitersPerCft(m) * pw;
    }

    public static double waterLitersPerCft(DbHelper.Mix m) {
        double dryFactor = m.kind.equals("mortar") ? 1.27 : 1.54;
        double s = m.cement + m.sand + m.crush;
        if (s <= 0) return 0;
        double bags = dryFactor * (m.cement / s) / 1.25;
        return bags * 50 * m.water;
    }
}