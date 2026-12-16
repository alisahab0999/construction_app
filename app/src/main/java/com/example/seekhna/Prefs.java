package com.example.seekhna;

import android.content.Context;
import android.content.SharedPreferences;

public class Prefs {
    public static final String[] CITIES = {"Rawalpindi", "Islamabad", "Lahore", "Karachi",
            "Peshawar", "Multan", "Faisalabad", "Quetta"};
    public static final double[] LAT = {33.60, 33.68, 31.52, 24.86, 34.02, 30.16, 31.45, 30.18};
    public static final double[] LON = {73.05, 73.05, 74.36, 67.00, 71.52, 71.52, 73.14, 66.98};

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("taameer_prefs", Context.MODE_PRIVATE);
    }

    public static String getWaste(Context c) { return sp(c).getString("waste", "5"); }
    public static void setWaste(Context c, String v) { sp(c).edit().putString("waste", v).apply(); }

    public static int getMix(Context c) { return sp(c).getInt("mix", 1); }
    public static void setMix(Context c, int v) { sp(c).edit().putInt("mix", v).apply(); }

    public static int getCity(Context c) { return sp(c).getInt("city", 0); }
    public static void setCity(Context c, int v) { sp(c).edit().putInt("city", v).apply(); }

    public static boolean getNotify(Context c) { return sp(c).getBoolean("notify", true); }
    public static void setNotify(Context c, boolean v) { sp(c).edit().putBoolean("notify", v).apply(); }

    public static String getLastSync(Context c) { return sp(c).getString("last_sync", "never"); }
    public static void setLastSync(Context c, String v) { sp(c).edit().putString("last_sync", v).apply(); }
}