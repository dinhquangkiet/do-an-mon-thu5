package com.example.travelling.utils;

import com.example.travelling.models.CustomTourDay;
import com.example.travelling.models.CustomTourStop;
import com.example.travelling.models.PriorityPlaceDraftItem;

import java.util.ArrayList;
import java.util.List;

public final class PriorityPlaceImportUtils {
    private static final int DEFAULT_STOPS_PER_DAY = 3;

    private PriorityPlaceImportUtils() {
    }

    public static List<CustomTourDay> buildDays(List<PriorityPlaceDraftItem> places) {
        List<CustomTourDay> days = new ArrayList<>();
        if (places == null || places.isEmpty()) {
            return days;
        }

        int dayCount = (int) Math.ceil((double) places.size() / DEFAULT_STOPS_PER_DAY);
        for (int dayNumber = 1; dayNumber <= dayCount; dayNumber++) {
            days.add(new CustomTourDay(dayNumber));
        }

        for (int i = 0; i < places.size(); i++) {
            PriorityPlaceDraftItem place = places.get(i);
            int dayIndex = i / DEFAULT_STOPS_PER_DAY;
            days.get(dayIndex).getStops().add(new CustomTourStop(
                    place.getName(),
                    "",
                    "Ưu tiên tham quan - " + place.getLocation()
            ));
        }

        return days;
    }

    public static String buildTitle(List<PriorityPlaceDraftItem> places) {
        return "Hành trình ưu tiên (" + places.size() + " địa điểm)";
    }

    public static String buildDestinationLabel(List<PriorityPlaceDraftItem> places) {
        if (places == null || places.isEmpty()) {
            return "";
        }

        String firstLocation = places.get(0).getLocation();
        for (PriorityPlaceDraftItem place : places) {
            if (!firstLocation.equalsIgnoreCase(place.getLocation())) {
                return "Nhiều điểm đến";
            }
        }
        return firstLocation;
    }
}
