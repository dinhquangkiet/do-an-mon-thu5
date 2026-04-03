package com.example.travelling.database.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "ticket_pass_listings",
        foreignKeys = {
                @ForeignKey(entity = Booking.class, parentColumns = "id", childColumns = "bookingId"),
                @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "sellerUserId")
        },
        indices = {@Index("bookingId"), @Index("sellerUserId")}
)
public class TicketPassListing {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int bookingId;
    private int sellerUserId;
    private String sellerName;
    private double passPrice;
    private String status; // AVAILABLE, SOLD, CANCELLED
    private long listedAt;

    public TicketPassListing() {}

    @Ignore
    public TicketPassListing(int bookingId, int sellerUserId, String sellerName, double passPrice) {
        this.bookingId = bookingId;
        this.sellerUserId = sellerUserId;
        this.sellerName = sellerName;
        this.passPrice = passPrice;
        this.status = "AVAILABLE";
        this.listedAt = System.currentTimeMillis();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }

    public int getSellerUserId() { return sellerUserId; }
    public void setSellerUserId(int sellerUserId) { this.sellerUserId = sellerUserId; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public double getPassPrice() { return passPrice; }
    public void setPassPrice(double passPrice) { this.passPrice = passPrice; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getListedAt() { return listedAt; }
    public void setListedAt(long listedAt) { this.listedAt = listedAt; }
}
