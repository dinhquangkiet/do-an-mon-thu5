package com.example.travelling.database.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.travelling.database.entity.CustomTour;
import com.example.travelling.database.entity.CustomTourDayEntity;

import java.util.List;

public class CustomTourWithDays {
    @Embedded
    public CustomTour customTour;

    @Relation(entity = CustomTourDayEntity.class, parentColumn = "id", entityColumn = "customTourId")
    public List<CustomTourDayWithStops> days;
}
