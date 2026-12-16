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
    private static final int DB_VERSION = 3;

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
    public static class Mix {
        public int id;
        public String name, kind;
        public double cement, sand, crush, water;
    }

    public static class Project {
        public int id;
        public String name, type, date;
        public double area;
    }

    public static class Element {
        public int id, projectId, floor, mixId;
        public String category, name;
        public double qty, a, b, c, extra;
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
        db.execSQL("CREATE TABLE IF NOT EXISTS mixes (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT, kind TEXT, cement REAL, sand REAL, crush REAL, water REAL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS projects (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT, type TEXT, area REAL, date TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS elements (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "project_id INTEGER, floor INTEGER, category TEXT, name TEXT, qty REAL, "
                + "a REAL, b REAL, c REAL, extra REAL, mix_id INTEGER)");

        Cursor c = db.rawQuery("SELECT COUNT(*) FROM mixes", null);
        c.moveToFirst();
        boolean empty = c.getInt(0) == 0;
        c.close();
        if (empty) {
            insertMix(db, "Concrete 1:1.5:3", "concrete", 1, 1.5, 3, 0.45);
            insertMix(db, "Concrete 1:2:4", "concrete", 1, 2, 4, 0.5);
            insertMix(db, "Concrete 1:3:6", "concrete", 1, 3, 6, 0.6);
            insertMix(db, "Mortar 1:4", "mortar", 1, 4, 0, 0.5);
            insertMix(db, "Mortar 1:6", "mortar", 1, 6, 0, 0.55);
        }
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
    // ---------- Mixes ----------
    private void insertMix(SQLiteDatabase db, String name, String kind,
                           double cement, double sand, double crush, double water) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("kind", kind);
        cv.put("cement", cement);
        cv.put("sand", sand);
        cv.put("crush", crush);
        cv.put("water", water);
        db.insert("mixes", null, cv);
    }

    public void addMix(String name, String kind, double cement, double sand,
                       double crush, double water) {
        insertMix(getWritableDatabase(), name, kind, cement, sand, crush, water);
    }

    public void updateMix(int id, String name, String kind, double cement, double sand,
                          double crush, double water) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("kind", kind);
        cv.put("cement", cement);
        cv.put("sand", sand);
        cv.put("crush", crush);
        cv.put("water", water);
        getWritableDatabase().update("mixes", cv, "id=?", new String[]{String.valueOf(id)});
    }

    public void deleteMix(int id) {
        getWritableDatabase().delete("mixes", "id=?", new String[]{String.valueOf(id)});
    }

    private Mix readMix(Cursor c) {
        Mix m = new Mix();
        m.id = c.getInt(0);
        m.name = c.getString(1);
        m.kind = c.getString(2);
        m.cement = c.getDouble(3);
        m.sand = c.getDouble(4);
        m.crush = c.getDouble(5);
        m.water = c.getDouble(6);
        return m;
    }

    public ArrayList<Mix> getMixes() {
        ArrayList<Mix> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, kind, cement, sand, crush, water FROM mixes ORDER BY id", null);
        while (c.moveToNext()) list.add(readMix(c));
        c.close();
        return list;
    }

    public Mix getMix(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, kind, cement, sand, crush, water FROM mixes WHERE id=?",
                new String[]{String.valueOf(id)});
        Mix m = c.moveToFirst() ? readMix(c) : null;
        c.close();
        return m;
    }

    // ---------- Projects ----------
    public int addProject(String name, String type, double area) {
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("type", type);
        cv.put("area", area);
        cv.put("date", today());
        return (int) getWritableDatabase().insert("projects", null, cv);
    }

    private Project readProject(Cursor c) {
        Project p = new Project();
        p.id = c.getInt(0);
        p.name = c.getString(1);
        p.type = c.getString(2);
        p.area = c.getDouble(3);
        p.date = c.getString(4);
        return p;
    }

    public ArrayList<Project> getProjects() {
        ArrayList<Project> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, type, area, date FROM projects ORDER BY id DESC", null);
        while (c.moveToNext()) list.add(readProject(c));
        c.close();
        return list;
    }

    public Project getProject(int id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, name, type, area, date FROM projects WHERE id=?",
                new String[]{String.valueOf(id)});
        Project p = c.moveToFirst() ? readProject(c) : null;
        c.close();
        return p;
    }

    public void deleteProject(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("elements", "project_id=?", new String[]{String.valueOf(id)});
        db.delete("projects", "id=?", new String[]{String.valueOf(id)});
    }

    // ---------- Elements ----------
    private ContentValues elementValues(Element e) {
        ContentValues cv = new ContentValues();
        cv.put("project_id", e.projectId);
        cv.put("floor", e.floor);
        cv.put("category", e.category);
        cv.put("name", e.name);
        cv.put("qty", e.qty);
        cv.put("a", e.a);
        cv.put("b", e.b);
        cv.put("c", e.c);
        cv.put("extra", e.extra);
        cv.put("mix_id", e.mixId);
        return cv;
    }

    public void addElement(Element e) {
        getWritableDatabase().insert("elements", null, elementValues(e));
    }

    public void updateElement(Element e) {
        getWritableDatabase().update("elements", elementValues(e), "id=?",
                new String[]{String.valueOf(e.id)});
    }

    public void deleteElement(int id) {
        getWritableDatabase().delete("elements", "id=?", new String[]{String.valueOf(id)});
    }

    public ArrayList<Element> getElements(int projectId) {
        ArrayList<Element> list = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, project_id, floor, category, name, qty, a, b, c, extra, mix_id "
                        + "FROM elements WHERE project_id=? ORDER BY floor, id",
                new String[]{String.valueOf(projectId)});
        while (c.moveToNext()) {
            Element e = new Element();
            e.id = c.getInt(0);
            e.projectId = c.getInt(1);
            e.floor = c.getInt(2);
            e.category = c.getString(3);
            e.name = c.getString(4);
            e.qty = c.getDouble(5);
            e.a = c.getDouble(6);
            e.b = c.getDouble(7);
            e.c = c.getDouble(8);
            e.extra = c.getDouble(9);
            e.mixId = c.getInt(10);
            list.add(e);
        }
        c.close();
        return list;
    }

    public void copyFloor(int projectId, int fromFloor, int toFloor) {
        for (Element e : getElements(projectId)) {
            if (e.floor == fromFloor) {
                e.id = 0;
                e.floor = toFloor;
                addElement(e);
            }
        }
    }
}