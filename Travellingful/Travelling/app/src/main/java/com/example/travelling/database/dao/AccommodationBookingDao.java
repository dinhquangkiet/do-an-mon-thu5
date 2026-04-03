package com.example.travelling.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.travelling.database.entity.AccommodationBooking;
import java.util.List;

@Dao
public interface AccommodationBookingDao {

    @Insert
    long insert(AccommodationBooking accommodationBooking);

    @Update
    void update(AccommodationBooking accommodationBooking);

    @Delete
    void delete(AccommodationBooking accommodationBooking);

    @Query("SELECT * FROM accommodation_bookings WHERE id = :id")
    LiveData<AccommodationBooking> getAccommodationBookingById(int id);

    @Query("SELECT * FROM accommodation_bookings WHERE userId = :userId ORDER BY bookingDate DESC")
    LiveData<List<AccommodationBooking>> getUserAccommodationBookings(int userId);

    @Query("SELECT * FROM accommodation_bookings ORDER BY bookingDate DESC")
    LiveData<List<AccommodationBooking>> getAllAccommodationBookings();

    @Query("SELECT * FROM accommodation_bookings WHERE status = :status ORDER BY bookingDate DESC")
    LiveData<List<AccommodationBooking>> getAccommodationBookingsByStatus(String status);

    @Query("SELECT * FROM accommodation_bookings WHERE accommodationId = :accommodationId ORDER BY bookingDate DESC")
    LiveData<List<AccommodationBooking>> getBookingsForAccommodation(int accommodationId);

    @Query("SELECT * FROM accommodation_bookings WHERE userId = :userId AND status = :status ORDER BY bookingDate DESC")
    LiveData<List<AccommodationBooking>> getUserAccommodationBookingsByStatus(int userId, String status);

    @Query("DELETE FROM accommodation_bookings WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT COUNT(*) FROM accommodation_bookings")
    LiveData<Integer> getAccommodationBookingCount();

    @Query("UPDATE accommodation_bookings SET status = :status WHERE id = :id")
    void updateStatus(int id, String status);

    // Check for conflicts with existing bookings
    @Query("SELECT COUNT(*) FROM accommodation_bookings WHERE accommodationId = :accommodationId " +
           "AND status != 'CANCELLED' " +
           "AND ((checkInDate <= :checkInDate AND checkOutDate > :checkInDate) " +
           "OR (checkInDate < :checkOutDate AND checkOutDate >= :checkOutDate) " +
           "OR (checkInDate >= :checkInDate AND checkOutDate <= :checkOutDate))")
    int checkBookingConflict(int accommodationId, long checkInDate, long checkOutDate);
}
