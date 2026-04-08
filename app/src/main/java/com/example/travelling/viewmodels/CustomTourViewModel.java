package com.example.travelling.viewmodels;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.entity.TravelPlan;
import com.example.travelling.database.model.CustomTourWithDays;
import com.example.travelling.models.CustomTourDay;
import com.example.travelling.repositories.CustomTourRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CustomTourViewModel extends AndroidViewModel {
    private final CustomTourRepository repository;
    private final ExecutorService executor;
    private final Handler mainHandler;

    public CustomTourViewModel(@NonNull Application application) {
        super(application);
        TravelDatabase database = TravelDatabase.getDatabase(application);
        repository = new CustomTourRepository(database);
        executor = Executors.newFixedThreadPool(2);
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public LiveData<CustomTourWithDays> getCustomTour(int travelPlanId) {
        return repository.getCustomTour(travelPlanId);
    }

    public void loadCustomTour(int travelPlanId, OnTourLoadedListener listener) {
        executor.execute(() -> {
            try {
                CustomTourWithDays customTour = repository.getCustomTourSync(travelPlanId);
                mainHandler.post(() -> {
                    if (listener != null) {
                        listener.onLoaded(customTour);
                    }
                });
            } catch (Exception exception) {
                mainHandler.post(() -> {
                    if (listener != null) {
                        listener.onError(exception.getMessage());
                    }
                });
            }
        });
    }

    public void saveCustomTour(TravelPlan plan, List<CustomTourDay> days, OnTourSavedListener listener) {
        executor.execute(() -> {
            try {
                long travelPlanId = repository.saveCustomTour(plan, days);
                mainHandler.post(() -> {
                    if (listener != null) {
                        listener.onSuccess(travelPlanId);
                    }
                });
            } catch (Exception exception) {
                mainHandler.post(() -> {
                    if (listener != null) {
                        listener.onError(exception.getMessage());
                    }
                });
            }
        });
    }

    public void updateCustomTour(int travelPlanId, TravelPlan plan, List<CustomTourDay> days, OnTourSavedListener listener) {
        executor.execute(() -> {
            try {
                repository.updateCustomTour(travelPlanId, plan, days);
                mainHandler.post(() -> {
                    if (listener != null) {
                        listener.onSuccess(travelPlanId);
                    }
                });
            } catch (Exception exception) {
                mainHandler.post(() -> {
                    if (listener != null) {
                        listener.onError(exception.getMessage());
                    }
                });
            }
        });
    }

    public interface OnTourSavedListener {
        void onSuccess(long travelPlanId);
        void onError(String error);
    }

    public interface OnTourLoadedListener {
        void onLoaded(CustomTourWithDays customTour);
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
