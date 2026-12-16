package com.example.seekhna;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "site.db";
    private static final int DB_VERSION = 2;

    public static class Estimate {
        public int id;
        public String project, type, details, date;
        public double total;
    }

    public static class Task {
        public int id;
        public String title;
        public int progress;
    }

    public static class Expense {
        public int id;
        public String title, date;
        public double amount;
    }

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE materials (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT, price REAL, unit TEXT)");
        insert(db, "Cement", 1450, "bag");
        insert(db, "Steel Rebar", 270, "kg");
        insert(db, "Bricks", 14000, "1000 pcs");
        insert(db, "Sand", 90, "cft");
        insert(db, "Crush", 120, "cft");
        createExtraTables(db);
    }

    private void createExtraTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS estimates (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "project TEXT, type TEXT, details TEXT, total REAL, date TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS tasks (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT, progress INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS expenses (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "title TEXT, amount REAL, date TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        createExtraTables(db); // keeps the existing materials
    }

    private String today() {
        return new SimpleDateFormat("dd MMM yyyy", Locale.US).format(new Date());
    }

    // ---------- Materials ----------
    private void insert(SQLiteDatabase db, String name, double price, String unit) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("price", price);
        cv.put("unit", unit);
        db.insert("materials", null, cv);
    }

    public void addMaterial(String name, double price, String unit) {
        insert(getWritableDatabase(), name, price, unit);
    }

    public void updateMaterial(int id, String name, double price, String unit) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("price", price);
        cv.put("unit", unit);
        getWritableDatabase().update("materials", cv, "id=?",
                new String[]{String.valueOf(id)});
    }

    public void deleteMaterial(int id) {
        getWritableDatabase().delete("materials", "id=?",
                new String[]{String.valueOf(id)});
    }

    public ArrayList<Material> getAllMaterials() {
        ArrayList<Material> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, price, unit FROM materials ORDER BY name", null);
        while (c.moveToNext()) {
            list.add(new Material(c.getInt(0), c.getString(1),
                    c.getDouble(2), c.getString(3)));
        }
        c.close();
        return list;
    }

    // returns -1 if the material is not in the price list
    public double getPrice(String name) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT price FROM materials WHERE name = ? COLLATE NOCASE",
                new String[]{name});
        double price = -1;
        if (c.moveToFirst()) price = c.getDouble(0);
        c.close();
        return price;
    }

    // ---------- Estimates (Projects) ----------
    public void addEstimate(String project, String type, String details, double total) {
        ContentValues cv = new ContentValues();
        cv.put("project", project);
        cv.put("type", type);
        cv.put("details", details);
        cv.put("total", total);
        cv.put("date", today());
        getWritableDatabase().insert("estimates", null, cv);
    }

    public ArrayList<Estimate> getEstimates() {
        ArrayList<Estimate> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, project, type, details, total, date FROM estimates ORDER BY id DESC",
                null);
        while (c.moveToNext()) {
            Estimate e = new Estimate();
            e.id = c.getInt(0);
            e.project = c.getString(1);
            e.type = c.getString(2);
            e.details = c.getString(3);
            e.total = c.getDouble(4);
            e.date = c.getString(5);
            list.add(e);
        }
        c.close();
        return list;
    }

    public void deleteEstimate(int id) {
        getWritableDatabase().delete("estimates", "id=?", new String[]{String.valueOf(id)});
    }

    // ---------- Tasks ----------
    public void addTask(String title) {
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("progress", 0);
        getWritableDatabase().insert("tasks", null, cv);
    }

    public void updateTaskProgress(int id, int progress) {
        ContentValues cv = new ContentValues();
        cv.put("progress", progress);
        getWritableDatabase().update("tasks", cv, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteTask(int id) {
        getWritableDatabase().delete("tasks", "id=?", new String[]{String.valueOf(id)});
    }

    public ArrayList<Task> getTasks() {
        ArrayList<Task> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, title, progress FROM tasks ORDER BY id DESC", null);
        while (c.moveToNext()) {
            Task t = new Task();
            t.id = c.getInt(0);
            t.title = c.getString(1);
            t.progress = c.getInt(2);
            list.add(t);
        }
        c.close();
        return list;
    }

    // ---------- Expenses ----------
    public void addExpense(String title, double amount) {
        ContentValues cv = new ContentValues();
        cv.put("title", title);
        cv.put("amount", amount);
        cv.put("date", today());
        getWritableDatabase().insert("expenses", null, cv);
    }

    public void deleteExpense(int id) {
        getWritableDatabase().delete("expenses", "id=?", new String[]{String.valueOf(id)});
    }

    public ArrayList<Expense> getExpenses() {
        ArrayList<Expense> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, title, amount, date FROM expenses ORDER BY id DESC", null);
        while (c.moveToNext()) {
            Expense e = new Expense();
            e.id = c.getInt(0);
            e.title = c.getString(1);
            e.amount = c.getDouble(2);
            e.date = c.getString(3);
            list.add(e);
        }
        c.close();
        return list;
    }

    public double getExpenseTotal() {
        Cursor c = getReadableDatabase().rawQuery("SELECT SUM(amount) FROM expenses", null);
        double total = 0;
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        return total;
    }
    public void upsertMaterialByName(String name, double price, String unit) {
        ContentValues cv = new ContentValues();
        cv.put("price", price);
        cv.put("unit", unit);
        int rows = getWritableDatabase().update("materials", cv,
                "name = ? COLLATE NOCASE", new String[]{name});
        if (rows == 0) addMaterial(name, price, unit);
    }
}