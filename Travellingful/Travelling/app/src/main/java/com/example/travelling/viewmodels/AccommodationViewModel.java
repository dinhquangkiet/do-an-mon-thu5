package com.example.travelling.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.annotation.NonNull;
import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.AccommodationDao;
import com.example.travelling.database.entity.Accommodation;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AccommodationViewModel extends AndroidViewModel {
    private AccommodationDao accommodationDao;
    private ExecutorService executor;

    public AccommodationViewModel(@NonNull Application application) {
        super(application);
        TravelDatabase database = TravelDatabase.getDatabase(application);
        accommodationDao = database.accommodationDao();
        executor = Executors.newFixedThreadPool(4);
    }

    // Get all available accommodations
    public LiveData<List<Accommodation>> getAllAvailableAccommodations() {
        return accommodationDao.getAllAvailableAccommodations();
    }

    // Get all accommodations (for admin)
    public LiveData<List<Accommodation>> getAllAccommodations() {
        return accommodationDao.getAllAccommodations();
    }

    // Get accommodation by ID
    public LiveData<Accommodation> getAccommodationById(int id) {
        return accommodationDao.getAccommodationById(id);
    }

    // Get accommodations by type
    public LiveData<List<Accommodation>> getAccommodationsByType(String type) {
        return accommodationDao.getAccommodationsByType(type);
    }

    // Get accommodations by price range
    public LiveData<List<Accommodation>> getAccommodationsByPriceRange(double minPrice, double maxPrice) {
        return accommodationDao.getAccommodationsByPriceRange(minPrice, maxPrice);
    }

    // Search accommodations
    public LiveData<List<Accommodation>> searchAccommodations(String query) {
        return accommodationDao.searchAccommodations(query);
    }

    // Get accommodations for specific number of guests
    public LiveData<List<Accommodation>> getAccommodationsForGuests(int guests) {
        return accommodationDao.getAccommodationsForGuests(guests);
    }

    // Insert new accommodation
    public void insert(Accommodation accommodation, OnAccommodationSavedListener listener) {
        executor.execute(() -> {
            try {
                long id = accommodationDao.insert(accommodation);
                if (listener != null) {
                    listener.onSuccess(id);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    // Update accommodation
    public void update(Accommodation accommodation, OnAccommodationUpdatedListener listener) {
        executor.execute(() -> {
            try {
                accommodationDao.update(accommodation);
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

    // Delete accommodation
    public void delete(Accommodation accommodation, OnAccommodationDeletedListener listener) {
        executor.execute(() -> {
            try {
                accommodationDao.delete(accommodation);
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

    // Update rating
    public void updateRating(int id, double rating, int reviewCount) {
        executor.execute(() -> {
            accommodationDao.updateRating(id, rating, reviewCount);
        });
    }

    // Listener interfaces
    public interface OnAccommodationSavedListener {
        void onSuccess(long accommodationId);
        void onError(String error);
    }

    public interface OnAccommodationUpdatedListener {
        void onSuccess();
        void onError(String error);
    }

    public interface OnAccommodationDeletedListener {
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
