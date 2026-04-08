package com.example.travelling.database.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "custom_tour_days",
        foreignKeys = @ForeignKey(
                entity = CustomTour.class,
                parentColumns = "id",
                childColumns = "customTourId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index("customTourId"),
                @Index(value = {"customTourId", "dayNumber"}, unique = true)
        }
)
public class CustomTourDayEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int customTourId;
    private int dayNumber;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomTourId() {
        return customTourId;
    }

    public void setCustomTourId(int customTourId) {
        this.customTourId = customTourId;
    }

    public int getDayNumber() {
        return dayNumber;
    }

    public void setDayNumber(int dayNumber) {
        this.dayNumber = dayNumber;
    }
}
