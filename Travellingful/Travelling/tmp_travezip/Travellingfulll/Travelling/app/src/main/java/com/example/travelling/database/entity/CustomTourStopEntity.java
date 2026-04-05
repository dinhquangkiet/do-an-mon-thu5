package com.example.travelling.database.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "custom_tour_stops",
        foreignKeys = @ForeignKey(
                entity = CustomTourDayEntity.class,
                parentColumns = "id",
                childColumns = "dayId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index("dayId"),
                @Index(value = {"dayId", "stopOrder"}, unique = true)
        }
)
public class CustomTourStopEntity {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int dayId;
    private int stopOrder;
    private String title;
    private String timeLabel;
    private String note;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getDayId() {
        return dayId;
    }

    public void setDayId(int dayId) {
        this.dayId = dayId;
    }

    public int getStopOrder() {
        return stopOrder;
    }

    public void setStopOrder(int stopOrder) {
        this.stopOrder = stopOrder;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTimeLabel() {
        return timeLabel;
    }

    public void setTimeLabel(String timeLabel) {
        this.timeLabel = timeLabel;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
