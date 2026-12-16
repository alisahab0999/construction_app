package com.example.seekhna;

import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class SupabaseSync {

    public interface Done {
        void run(boolean ok, String message);
    }

    private static Map<String, String> headers(String prefer) {
        Map<String, String> h = new HashMap<>();
        h.put("apikey", Config.SUPABASE_KEY);
        h.put("Content-Type", "application/json");
        if (prefer != null) h.put("Prefer", prefer);
        return h;
    }

    private static void markSynced(Context ctx) {
        Prefs.setLastSync(ctx, new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US)
                .format(new Date()));
    }

    public static void upload(Context ctx, DbHelper db, Done done) {
        try {
            JSONArray arr = new JSONArray();
            for (Material m : db.getAllMaterials()) {
                JSONObject o = new JSONObject();
                o.put("name", m.name);
                o.put("price", m.price);
                o.put("unit", m.unit);
                arr.put(o);
            }
            int count = arr.length();
            String url = Config.SUPABASE_URL + "/rest/v1/materials?on_conflict=name";
            HttpHelper.request("POST", url,
                    headers("resolution=merge-duplicates,return=minimal"), arr.toString(),
                    (ok, code, body) -> {
                        if (ok) markSynced(ctx);
                        done.run(ok, ok ? "Uploaded " + count + " materials"
                                : "Upload failed (" + code + "): " + body);
                    });
        } catch (Exception e) {
            done.run(false, "Upload error: " + e.getMessage());
        }
    }

    public static void download(Context ctx, DbHelper db, Done done) {
        String url = Config.SUPABASE_URL + "/rest/v1/materials?select=name,price,unit&order=name";
        HttpHelper.request("GET", url, headers(null), null, (ok, code, body) -> {
            if (!ok) {
                done.run(false, "Download failed (" + code + "): " + body);
                return;
            }
            try {
                JSONArray arr = new JSONArray(body);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject o = arr.getJSONObject(i);
                    db.upsertMaterialByName(o.getString("name"),
                            o.getDouble("price"), o.getString("unit"));
                }
                markSynced(ctx);
                done.run(true, "Downloaded " + arr.length() + " materials");
            } catch (Exception e) {
                done.run(false, "Bad data: " + e.getMessage());
            }
        });
    }
}