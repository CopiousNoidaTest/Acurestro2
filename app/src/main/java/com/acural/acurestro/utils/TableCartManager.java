package com.acural.acurestro.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
public class TableCartManager {

    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;
    private static final String TABLE_PRODUCT_MAP_KEY = "TABLE_PRODUCT_MAP";

    public TableCartManager(Context context) {
        sharedPreferences = context.getSharedPreferences("TABLE_CART_PREF", Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    // Save full tableProductMap
    public void saveTableProductMap(Map<Integer, Map<Integer, String[]>> tableProductMap) {
        Gson gson = new Gson();
        String json = gson.toJson(tableProductMap);
        editor.putString(TABLE_PRODUCT_MAP_KEY, json);
        editor.apply();
        Log.d("SP_SAVE", "TableProductMap saved");
    }

    // Load full tableProductMap
    public Map<Integer, Map<Integer, String[]>> loadTableProductMap() {
        String json = sharedPreferences.getString(TABLE_PRODUCT_MAP_KEY, null);
        if (json == null || json.isEmpty()) return new HashMap<>();
        Gson gson = new Gson();
        Type type = new TypeToken<Map<Integer, Map<Integer, String[]>>>() {}.getType();
        return gson.fromJson(json, type);
    }

    // Get specific table items by tableId
    public Map<Integer, String[]> getTableItems(int tableId) {
        Map<Integer, Map<Integer, String[]>> tableMap = loadTableProductMap();
        if (tableMap.containsKey(tableId)) return tableMap.get(tableId);
        return new HashMap<>();
    }

    // Clear single table cart
    public void clearTable(int tableId) {
        Map<Integer, Map<Integer, String[]>> tableMap = loadTableProductMap();
        tableMap.remove(tableId);
        saveTableProductMap(tableMap);
        Log.d("SP_CLEAR", "Table " + tableId + " cleared");
    }

    // Clear all table carts
    public void clearAllTables() {
        editor.remove(TABLE_PRODUCT_MAP_KEY);
        editor.apply();
        Log.d("SP_CLEAR", "All tables cleared");
    }
}
