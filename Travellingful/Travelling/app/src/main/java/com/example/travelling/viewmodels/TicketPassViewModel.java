package com.example.travelling.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.entity.TicketPassListing;
import com.example.travelling.repositories.TicketPassRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TicketPassViewModel extends AndroidViewModel {
    private final TicketPassRepository repository;
    private final LiveData<List<TicketPassListing>> availableListings;
    private final ExecutorService executor;

    public TicketPassViewModel(@NonNull Application application) {
        super(application);
        TravelDatabase database = TravelDatabase.getDatabase(application);
        repository = new TicketPassRepository(database);
        availableListings = repository.getAvailableListings();
        executor = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<TicketPassListing>> getAvailableListings() {
        return availableListings;
    }

    public void createListing(int bookingId, int sellerUserId, String sellerName, OnListingCreatedListener listener) {
        executor.execute(() -> {
            try {
                long listingId = repository.createListing(bookingId, sellerUserId, sellerName);
                if (listener != null) {
                    listener.onSuccess(listingId);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    public void cancelListing(int listingId, int sellerUserId, OnListingUpdatedListener listener) {
        executor.execute(() -> {
            try {
                repository.cancelListing(listingId, sellerUserId);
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

    public void purchaseListing(
            int listingId,
            int buyerUserId,
            String buyerName,
            String buyerEmail,
            String buyerPhone,
            OnListingUpdatedListener listener
    ) {
        executor.execute(() -> {
            try {
                repository.purchaseListing(listingId, buyerUserId, buyerName, buyerEmail, buyerPhone);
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

    public interface OnListingCreatedListener {
        void onSuccess(long listingId);
        void onError(String error);
    }

    public interface OnListingUpdatedListener {
        void onSuccess();
        void onError(String error);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (!executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
