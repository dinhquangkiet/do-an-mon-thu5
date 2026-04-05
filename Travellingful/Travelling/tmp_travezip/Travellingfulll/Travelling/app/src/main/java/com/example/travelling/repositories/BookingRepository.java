package com.example.travelling.repositories;

import androidx.lifecycle.LiveData;
import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.BookingDao;
import com.example.travelling.database.entity.Booking;
import java.util.List;

public class BookingRepository {
    private BookingDao bookingDao;
    private LiveData<List<Booking>> allBookings;

    public BookingRepository(BookingDao bookingDao) {
        this.bookingDao = bookingDao;
        allBookings = bookingDao.getAllBookings();
    }

    public LiveData<List<Booking>> getAllBookings() {
        return allBookings;
    }

    public LiveData<Integer> getBookingCount() {
        return bookingDao.getBookingsCount();
    }

    public LiveData<List<Booking>> getUserBookings(int userId) {
        return bookingDao.getBookingsByUser(userId);
    }

    public void insertBooking(Booking booking) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            bookingDao.insertBooking(booking);
        });
    }

    public long insertBookingSync(Booking booking) {
        return bookingDao.insertBooking(booking);
    }

    public Booking getBookingByIdSync(int bookingId) {
        return bookingDao.getBookingByIdNow(bookingId);
    }

    public Booking getBookingByTicketCodeSync(String ticketCode) {
        return bookingDao.getBookingByTicketCodeNow(ticketCode);
    }

    public void updateBooking(Booking booking) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            bookingDao.updateBooking(booking);
        });
    }

    public void updateBookingSync(Booking booking) {
        bookingDao.updateBooking(booking);
    }

    public void deleteBooking(Booking booking) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            bookingDao.deleteBooking(booking);
        });
    }

    public void updateBookingStatus(int bookingId, String status) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            bookingDao.updateBookingStatus(bookingId, status);
        });
    }

    public void updateBookingStatusSync(int bookingId, String status) {
        bookingDao.updateBookingStatus(bookingId, status);
    }
}
