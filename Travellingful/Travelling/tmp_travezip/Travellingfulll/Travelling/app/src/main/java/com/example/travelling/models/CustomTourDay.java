package com.example.travelling.models;

import java.util.ArrayList;
import java.util.List;

public class CustomTourDay {
    private final int dayNumber;
    private final List<CustomTourStop> stops;

    public CustomTourDay(int dayNumber) {
        this.dayNumber = dayNumber;
        this.stops = new ArrayList<>();
    }

    public int getDayNumber() {
        return dayNumber;
    }

    public List<CustomTourStop> getStops() {
        return stops;
    }
}
