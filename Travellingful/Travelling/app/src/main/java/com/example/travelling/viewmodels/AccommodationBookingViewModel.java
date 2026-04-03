package com.example.travelling.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.annotation.NonNull;
import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.AccommodationBookingDao;
import com.example.travelling.database.entity.AccommodationBooking;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AccommodationBookingViewModel extends AndroidViewModel {
    private AccommodationBookingDao accommodationBookingDao;
    private ExecutorService executor;

    public AccommodationBookingViewModel(@NonNull Application application) {
        super(application);
        TravelDatabase database = TravelDatabase.getDatabase(application);
        accommodationBookingDao = database.accommodationBookingDao();
        executor = Executors.newFixedThreadPool(4);
    }

    // Get user's accommodation bookings
    public LiveData<List<AccommodationBooking>> getUserAccommodationBookings(int userId) {
        return accommodationBookingDao.getUserAccommodationBookings(userId);
    }

    // Get all accommodation bookings (for admin)
    public LiveData<List<AccommodationBooking>> getAllAccommodationBookings() {
        return accommodationBookingDao.getAllAccommodationBookings();
    }

    // Get accommodation booking by ID
    public LiveData<AccommodationBooking> getAccommodationBookingById(int id) {
        return accommodationBookingDao.getAccommodationBookingById(id);
    }

    // Get accommodation bookings by status
    public LiveData<List<AccommodationBooking>> getAccommodationBookingsByStatus(String status) {
        return accommodationBookingDao.getAccommodationBookingsByStatus(status);
    }

    // Get user's accommodation bookings by status
    public LiveData<List<AccommodationBooking>> getUserAccommodationBookingsByStatus(int userId, String status) {
        return accommodationBookingDao.getUserAccommodationBookingsByStatus(userId, status);
    }

    // Get bookings for specific accommodation
    public LiveData<List<AccommodationBooking>> getBookingsForAccommodation(int accommodationId) {
        return accommodationBookingDao.getBookingsForAccommodation(accommodationId);
    }

    // Count all accommodation bookings
    public LiveData<Integer> getAccommodationBookingCount() {
        return accommodationBookingDao.getAccommodationBookingCount();
    }

    // Create new accommodation booking
    public void createAccommodationBooking(AccommodationBooking booking, OnBookingCreatedListener listener) {
        executor.execute(() -> {
            try {
                // Check for booking conflicts first
                int conflicts = accommodationBookingDao.checkBookingConflict(
                    booking.getAccommodationId(),
                    booking.getCheckInDate(),
                    booking.getCheckOutDate()
                );

                if (conflicts > 0) {
                    if (listener != null) {
                        listener.onError("Accommodation is not available for the selected dates");
                    }
                    return;
                }

                long bookingId = accommodationBookingDao.insert(booking);
                if (listener != null) {
                    listener.onSuccess(bookingId);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    // Update accommodation booking
    public void updateAccommodationBooking(AccommodationBooking booking, OnBookingUpdatedListener listener) {
        executor.execute(() -> {
            try {
                accommodationBookingDao.update(booking);
                if (listener != null) {
                    listener.onSuccess();
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    // Cancel accommodation booking
    public void cancelAccommodationBooking(int bookingId, OnBookingCancelledListener listener) {
        executor.execute(() -> {
            try {
                accommodationBookingDao.updateStatus(bookingId, "CANCELLED");
                if (listener != null) {
                    listener.onSuccess();
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    // Update booking status (for admin)
    public void updateBookingStatus(int bookingId, String status, OnBookingStatusUpdatedListener listener) {
        executor.execute(() -> {
            try {
                accommodationBookingDao.updateStatus(bookingId, status);
                if (listener != null) {
                    listener.onSuccess();
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    // Delete accommodation booking
    public void deleteAccommodationBooking(int bookingId, OnBookingDeletedListener listener) {
        executor.execute(() -> {
            try {
                accommodationBookingDao.deleteById(bookingId);
                if (listener != null) {
                    listener.onSuccess();
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    // Check availability for dates
    public void checkAvailability(int accommodationId, long checkInDate, long checkOutDate, OnAvailabilityCheckedListener listener) {
        executor.execute(() -> {
            try {
                int conflicts = accommodationBookingDao.checkBookingConflict(accommodationId, checkInDate, checkOutDate);
                if (listener != null) {
                    listener.onResult(conflicts == 0);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    // Listener interfaces
    public interface OnBookingCreatedListener {
        void onSuccess(long bookingId);
        void onError(String error);
    }

    public interface OnBookingUpdatedListener {
        void onSuccess();
        void onError(String error);
    }

    public interface OnBookingCancelledListener {
        void onSuccess();
        void onError(String error);
    }

    public interface OnBookingStatusUpdatedListener {
        void onSuccess();
        void onError(String error);
    }

    public interface OnBookingDeletedListener {
        void onSuccess();
        void onError(String error);
    }

    public interface OnAvailabilityCheckedListener {
        void onResult(boolean isAvailable);
        void onError(String error);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
