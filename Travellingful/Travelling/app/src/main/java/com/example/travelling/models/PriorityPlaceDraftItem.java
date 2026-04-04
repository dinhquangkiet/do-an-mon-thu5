package com.example.travelling.models;

public class PriorityPlaceDraftItem {
    private final int placeId;
    private final String name;
    private final String location;

    public PriorityPlaceDraftItem(int placeId, String name, String location) {
        this.placeId = placeId;
        this.name = name;
        this.location = location;
    }

    public int getPlaceId() {
        return placeId;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }
}
