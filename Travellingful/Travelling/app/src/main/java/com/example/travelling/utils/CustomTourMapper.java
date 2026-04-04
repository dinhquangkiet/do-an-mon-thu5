package com.example.travelling.utils;

import com.example.travelling.database.entity.CustomTourStopEntity;
import com.example.travelling.database.model.CustomTourDayWithStops;
import com.example.travelling.database.model.CustomTourWithDays;
import com.example.travelling.models.CustomTourDay;
import com.example.travelling.models.CustomTourStop;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class CustomTourMapper {
    private CustomTourMapper() {
    }

    public static List<CustomTourDay> toUiDays(CustomTourWithDays customTourWithDays) {
        List<CustomTourDay> mappedDays = new ArrayList<>();
        if (customTourWithDays == null || customTourWithDays.days == null) {
            return mappedDays;
        }

        List<CustomTourDayWithStops> sortedDays = new ArrayList<>(customTourWithDays.days);
        Collections.sort(sortedDays, Comparator.comparingInt(day -> day.day.getDayNumber()));

        for (CustomTourDayWithStops dayWithStops : sortedDays) {
            CustomTourDay day = new CustomTourDay(dayWithStops.day.getDayNumber());
            if (dayWithStops.stops != null) {
                List<CustomTourStopEntity> sortedStops = new ArrayList<>(dayWithStops.stops);
                Collections.sort(sortedStops, Comparator.comparingInt(CustomTourStopEntity::getStopOrder));
                for (CustomTourStopEntity stopEntity : sortedStops) {
                    day.getStops().add(new CustomTourStop(
                            stopEntity.getTitle(),
                            stopEntity.getTimeLabel(),
                            stopEntity.getNote()
                    ));
                }
            }
            mappedDays.add(day);
        }

        return mappedDays;
    }
}
