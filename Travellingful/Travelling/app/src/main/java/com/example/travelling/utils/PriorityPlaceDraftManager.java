package com.example.travelling.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.models.PriorityPlaceDraftItem;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class PriorityPlaceDraftManager {
    private static final String PREF_NAME = "priority_place_draft";
    private static final String KEY_DRAFT = "draft_places";

    private final SharedPreferences preferences;

    public PriorityPlaceDraftManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveDraft(List<TouristPlace> places) {
        JSONArray array = new JSONArray();
        for (TouristPlace place : places) {
            try {
                JSONObject item = new JSONObject();
                item.put("placeId", place.getId());
                item.put("name", place.getName());
                item.put("location", place.getLocation());
                array.put(item);
            } catch (Exception ignored) {
                // Ignore malformed items and keep the rest of the draft.
            }
        }
        preferences.edit().putString(KEY_DRAFT, array.toString()).apply();
    }

    public List<PriorityPlaceDraftItem> consumeDraft() {
        List<PriorityPlaceDraftItem> items = getDraft();
        clearDraft();
        return items;
    }

    public List<PriorityPlaceDraftItem> getDraft() {
        String rawDraft = preferences.getString(KEY_DRAFT, "");
        List<PriorityPlaceDraftItem> items = new ArrayList<>();
        if (rawDraft == null || rawDraft.trim().isEmpty()) {
            return items;
        }

        try {
            JSONArray array = new JSONArray(rawDraft);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                items.add(new PriorityPlaceDraftItem(
                        item.optInt("placeId"),
                        item.optString("name"),
                        item.optString("location")
                ));
            }
        } catch (Exception ignored) {
            // If draft parsing fails, return an empty list and clear on next consume.
        }
        return items;
    }

    public void clearDraft() {
        preferences.edit().remove(KEY_DRAFT).apply();
    }
}
