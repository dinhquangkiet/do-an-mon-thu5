package com.example.travelling.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.travelling.database.entity.Booking;

import java.util.List;

@Dao
public interface BookingDao {
    
    @Insert
    long insertBooking(Booking booking);

    @Update
    void updateBooking(Booking booking);

    @Delete
    void deleteBooking(Booking booking);

    @Query("SELECT * FROM bookings WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<Booking>> getBookingsByUser(int userId);
    
    @Query("SELECT * FROM bookings WHERE id = :id")
    LiveData<Booking> getBookingById(int id);

    @Query("SELECT * FROM bookings WHERE id = :id LIMIT 1")
    Booking getBookingByIdNow(int id);

    @Query("SELECT * FROM bookings WHERE ticketCode = :ticketCode LIMIT 1")
    Booking getBookingByTicketCodeNow(String ticketCode);
    
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    LiveData<List<Booking>> getAllBookings();

    @Query("SELECT COUNT(*) FROM bookings")
    LiveData<Integer> getBookingsCount();
    
    @Query("SELECT * FROM bookings WHERE status = :status ORDER BY createdAt DESC")
    LiveData<List<Booking>> getBookingsByStatus(String status);
    
    @Query("SELECT * FROM bookings WHERE placeId = :placeId ORDER BY createdAt DESC")
    LiveData<List<Booking>> getBookingsByPlace(int placeId);
    
    @Query("UPDATE bookings SET status = :status WHERE id = :id")
    void updateBookingStatus(int id, String status);

    @Query("DELETE FROM bookings WHERE id = :id")
    void deleteBookingById(int id);
}
