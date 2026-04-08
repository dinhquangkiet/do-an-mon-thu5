package com.example.travelling.database.model;

import androidx.room.Embedded;
import androidx.room.Relation;

import com.example.travelling.database.entity.CustomTourDayEntity;
import com.example.travelling.database.entity.CustomTourStopEntity;

import java.util.List;

public class CustomTourDayWithStops {
    @Embedded
    public CustomTourDayEntity day;

    @Relation(parentColumn = "id", entityColumn = "dayId")
    public List<CustomTourStopEntity> stops;
}
