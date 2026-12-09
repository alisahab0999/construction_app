package com.example.seekhna;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "site.db";
    private static final int DB_VERSION = 1;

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
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS materials");
        onCreate(db);
    }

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
}