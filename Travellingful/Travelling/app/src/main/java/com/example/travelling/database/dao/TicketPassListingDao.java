package com.example.travelling.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.travelling.database.entity.TicketPassListing;

import java.util.List;

@Dao
public interface TicketPassListingDao {

    @Insert
    long insertListing(TicketPassListing listing);

    @Update
    void updateListing(TicketPassListing listing);

    @Query("SELECT * FROM ticket_pass_listings WHERE status = 'AVAILABLE' ORDER BY listedAt DESC")
    LiveData<List<TicketPassListing>> getAvailableListings();

    @Query("SELECT * FROM ticket_pass_listings WHERE sellerUserId = :userId ORDER BY listedAt DESC")
    LiveData<List<TicketPassListing>> getListingsBySeller(int userId);

    @Query("SELECT * FROM ticket_pass_listings WHERE bookingId = :bookingId AND status = 'AVAILABLE' LIMIT 1")
    TicketPassListing getActiveListingForBookingSync(int bookingId);

    @Query("SELECT * FROM ticket_pass_listings WHERE id = :listingId LIMIT 1")
    TicketPassListing getListingByIdSync(int listingId);
}
