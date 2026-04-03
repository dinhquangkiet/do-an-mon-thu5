package com.example.travelling.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.repositories.BookingRepository;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class BookingViewModel extends AndroidViewModel {
    private BookingRepository repository;
    private LiveData<List<Booking>> allBookings;
    private ExecutorService executor;

    public BookingViewModel(Application application) {
        super(application);
        TravelDatabase database = TravelDatabase.getDatabase(application);
        repository = new BookingRepository(database.bookingDao());
        allBookings = repository.getAllBookings();
        executor = Executors.newFixedThreadPool(4);
    }

    public LiveData<List<Booking>> getAllBookings() {
        return allBookings;
    }

    public LiveData<Integer> getBookingCount() {
        return repository.getBookingCount();
    }

    public LiveData<List<Booking>> getUserBookings(int userId) {
        return repository.getUserBookings(userId);
    }

    public void insertBooking(Booking booking) {
        repository.insertBooking(booking);
    }

    public void insertBooking(Booking booking, OnBookingCreatedListener listener) {
        executor.execute(() -> {
            try {
                long bookingId = repository.insertBookingSync(booking);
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

    public void updateBooking(Booking booking, OnBookingUpdatedListener listener) {
        executor.execute(() -> {
            try {
                repository.updateBooking(booking);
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

    public void deleteBooking(Booking booking) {
        repository.deleteBooking(booking);
    }

    public void cancelBooking(int bookingId, OnBookingCancelledListener listener) {
        executor.execute(() -> {
            try {
                repository.updateBookingStatus(bookingId, "CANCELLED");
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

    @Override
    protected void onCleared() {
        super.onCleared();
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
