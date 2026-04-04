package com.example.travelling.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.travelling.database.entity.TouristPlace;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PlacePriorityManager {
    private static final String PREF_NAME = "place_priority_preferences";
    private static final String KEY_PLACE_ORDER = "place_order";

    private final SharedPreferences preferences;

    public PlacePriorityManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void savePlaceOrder(List<TouristPlace> places) {
        String joinedIds = places.stream()
                .map(place -> String.valueOf(place.getId()))
                .collect(Collectors.joining(","));
        preferences.edit().putString(KEY_PLACE_ORDER, joinedIds).apply();
    }

    public List<TouristPlace> sortPlaces(List<TouristPlace> places) {
        return sortPlacesByOrder(places, getSavedOrder());
    }

    public List<Integer> getSavedOrder() {
        String rawOrder = preferences.getString(KEY_PLACE_ORDER, "");
        if (rawOrder == null || rawOrder.trim().isEmpty()) {
            return Collections.emptyList();
        }

        List<Integer> order = new ArrayList<>();
        String[] parts = rawOrder.split(",");
        for (String part : parts) {
            try {
                order.add(Integer.parseInt(part.trim()));
            } catch (NumberFormatException ignored) {
                // Ignore malformed ids and keep the rest of the order usable.
            }
        }
        return order;
    }

    public static List<TouristPlace> sortPlacesByOrder(List<TouristPlace> places, List<Integer> orderedIds) {
        List<TouristPlace> sortedPlaces = new ArrayList<>(places);
        Map<Integer, Integer> orderMap = new HashMap<>();
        for (int i = 0; i < orderedIds.size(); i++) {
            orderMap.put(orderedIds.get(i), i);
        }

        Map<Integer, Integer> originalIndexMap = new HashMap<>();
        for (int i = 0; i < places.size(); i++) {
            originalIndexMap.put(places.get(i).getId(), i);
        }

        int fallbackBase = orderedIds.size() + 1000;
        sortedPlaces.sort(Comparator
                .comparingInt((TouristPlace place) -> orderMap.getOrDefault(
                        place.getId(),
                        fallbackBase + originalIndexMap.getOrDefault(place.getId(), 0)))
                .thenComparingInt(place -> originalIndexMap.getOrDefault(place.getId(), 0)));
        return sortedPlaces;
    }
}
