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
    private double originalPrice;
    private double totalPrice;
    private boolean depositRequired;
    private double depositAmount;
    private String ticketCode;
    private boolean qrCheckedIn;
    private long qrCheckedInAt;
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
        this.originalPrice = totalPrice;
        this.totalPrice = totalPrice;
        this.depositRequired = true;
        this.depositAmount = 0d;
        this.ticketCode = "";
        this.qrCheckedIn = false;
        this.qrCheckedInAt = 0L;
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

    public double getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(double originalPrice) { this.originalPrice = originalPrice; }
    
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    public boolean isDepositRequired() { return depositRequired; }
    public void setDepositRequired(boolean depositRequired) { this.depositRequired = depositRequired; }

    public double getDepositAmount() { return depositAmount; }
    public void setDepositAmount(double depositAmount) { this.depositAmount = depositAmount; }

    public String getTicketCode() { return ticketCode; }
    public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }

    public boolean isQrCheckedIn() { return qrCheckedIn; }
    public void setQrCheckedIn(boolean qrCheckedIn) { this.qrCheckedIn = qrCheckedIn; }

    public long getQrCheckedInAt() { return qrCheckedInAt; }
    public void setQrCheckedInAt(long qrCheckedInAt) { this.qrCheckedInAt = qrCheckedInAt; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
