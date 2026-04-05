package com.example.travelling.database.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.Index;

@Entity(tableName = "travel_plans",
        foreignKeys = @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "userId"),
        indices = @Index("userId"))
public class TravelPlan {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private int userId;
    private String title;
    private String destination;
    private int duration; // in days
    private int numberOfPeople;
    private String generatedPlan; // AI generated plan content
    private long createdAt;
    private boolean isFavorite;
    
    // Constructors
    public TravelPlan() {}
    
    @Ignore
    public TravelPlan(int userId, String title, String destination, int duration, 
                     int numberOfPeople, String generatedPlan) {
        this.userId = userId;
        this.title = title;
        this.destination = destination;
        this.duration = duration;
        this.numberOfPeople = numberOfPeople;
        this.generatedPlan = generatedPlan;
        this.createdAt = System.currentTimeMillis();
        this.isFavorite = false;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }
    
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }
    
    public int getNumberOfPeople() { return numberOfPeople; }
    public void setNumberOfPeople(int numberOfPeople) { this.numberOfPeople = numberOfPeople; }
    
    public String getGeneratedPlan() { return generatedPlan; }
    public void setGeneratedPlan(String generatedPlan) { this.generatedPlan = generatedPlan; }
    
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
}