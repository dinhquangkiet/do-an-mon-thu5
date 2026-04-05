package com.example.travelling.database.entity;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "tourist_places")
public class TouristPlace implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String name;
    private String description;
    private String location;
    private double price;
    private String imageUrl;
    @NonNull
    private String panorama360Url;
    private float rating;
    private String category;
    private boolean isAvailable;
    
    // Constructors
    public TouristPlace() {
        panorama360Url = "";
    }
    
    @Ignore
    public TouristPlace(String name, String description, String location, double price, 
                       String imageUrl, float rating, String category, boolean isAvailable) {
        this.name = name;
        this.description = description;
        this.location = location;
        this.price = price;
        this.imageUrl = imageUrl;
        this.panorama360Url = "";
        this.rating = rating;
        this.category = category;
        this.isAvailable = isAvailable;
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    @NonNull
    public String getPanorama360Url() { return panorama360Url; }
    public void setPanorama360Url(String panorama360Url) {
        this.panorama360Url = panorama360Url == null ? "" : panorama360Url;
    }
    
    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
}
