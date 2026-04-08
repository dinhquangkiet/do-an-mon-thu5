package com.example.travelling.database.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "custom_tours",
        foreignKeys = @ForeignKey(
                entity = TravelPlan.class,
                parentColumns = "id",
                childColumns = "travelPlanId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {
                @Index(value = "travelPlanId", unique = true)
        }
)
public class CustomTour {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int travelPlanId;
    private long createdAt;
    private long updatedAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getTravelPlanId() {
        return travelPlanId;
    }

    public void setTravelPlanId(int travelPlanId) {
        this.travelPlanId = travelPlanId;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}
