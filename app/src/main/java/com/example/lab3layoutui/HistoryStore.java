package com.example.lab3layoutui;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

/** Nguồn lịch sử duy nhất cho mọi màn hình, lưu bằng SharedPreferences. */
public final class HistoryStore {
    private static HistoryStore instance;
    private final SharedPreferences prefs;
    private final ArrayList<Calculation> items = new ArrayList<>();
    private long nextId = 1;

    public static HistoryStore get(Context context) {
        if (instance == null) instance = new HistoryStore(context.getApplicationContext());
        return instance;
    }

    private HistoryStore(Context appContext) {
        prefs = appContext.getSharedPreferences("history", Context.MODE_PRIVATE);
        load();
    }

    public ArrayList<Calculation> getAll() { return items; }

    public void add(double a, double b, String op, double result) {
        items.add(new Calculation(nextId++, a, b, op, result, System.currentTimeMillis()));
        save();
    }

    public void delete(long id) {
        items.removeIf(c -> c.id == id);
        save();
    }

    public void clear() { items.clear(); save(); }

    private void save() {
        JSONArray array = new JSONArray();
        try {
            for (Calculation c : items) {
                array.put(new JSONObject().put("id", c.id).put("a", c.numberA).put("b", c.numberB)
                        .put("op", c.operation).put("r", c.result).put("t", c.time));
            }
        } catch (JSONException e) { throw new IllegalStateException(e); }
        prefs.edit().putString("items", array.toString()).apply();
    }

    private void load() {
        try {
            JSONArray array = new JSONArray(prefs.getString("items", "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                // Bỏ qua bản ghi cũ có phép toán mà app không còn hỗ trợ.
                if (!Operation.isSupported(o.getString("op"))) continue;
                items.add(new Calculation(o.getLong("id"), o.getDouble("a"), o.getDouble("b"),
                        o.getString("op"), o.getDouble("r"), o.getLong("t")));
                nextId = Math.max(nextId, o.getLong("id") + 1);
            }
        } catch (JSONException e) { items.clear(); }
    }
}
