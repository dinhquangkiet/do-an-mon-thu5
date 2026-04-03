package com.example.travelling.database.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import androidx.room.Index;

@Entity(tableName = "bookings",
        foreignKeys = {
                @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "userId"),
                @ForeignKey(entity = TouristPlace.class, parentColumns = "id", childColumns = "placeId")
        },
        indices = {@Index("userId"), @Index("placeId")})
public class Booking {
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private int userId;
    private int placeId;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private int numberOfPeople;
    private long bookingDate;
    private long visitDate;
    private double totalPrice;
    private String status; // PENDING, CONFIRMED, CANCELLED
    private String notes;
    private long createdAt;
    
    // Constructors
    public Booking() {}
    
    @Ignore
    public Booking(int userId, int placeId, String customerName, String customerEmail, 
                  String customerPhone, int numberOfPeople, long visitDate, double totalPrice) {
        this.userId = userId;
        this.placeId = placeId;
        this.customerName = customerName;
        this.customerEmail = customerEmail;
        this.customerPhone = customerPhone;
        this.numberOfPeople = numberOfPeople;
        this.visitDate = visitDate;
        this.totalPrice = totalPrice;
        this.status = "PENDING";
        this.createdAt = System.currentTimeMillis();
        this.bookingDate = System.currentTimeMillis();
    }
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public int getPlaceId() { return placeId; }
    public void setPlaceId(int placeId) { this.placeId = placeId; }
    
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    
    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }
    
    public int getNumberOfPeople() { return numberOfPeople; }
    public void setNumberOfPeople(int numberOfPeople) { this.numberOfPeople = numberOfPeople; }
    
    public long getBookingDate() { return bookingDate; }
    public void setBookingDate(long bookingDate) { this.bookingDate = bookingDate; }
    
    public long getVisitDate() { return visitDate; }
    public void setVisitDate(long visitDate) { this.visitDate = visitDate; }
    
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}