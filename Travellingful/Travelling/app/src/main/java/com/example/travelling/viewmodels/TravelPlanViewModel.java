package com.example.travelling.viewmodels;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.entity.TravelPlan;
import com.example.travelling.repositories.TravelPlanRepository;
import java.util.List;

public class TravelPlanViewModel extends AndroidViewModel {
    private TravelPlanRepository repository;
    private LiveData<List<TravelPlan>> allPlans;

    public TravelPlanViewModel(Application application) {
        super(application);
        TravelDatabase database = TravelDatabase.getDatabase(application);
        repository = new TravelPlanRepository(database.travelPlanDao());
        allPlans = repository.getAllPlans();
    }

    public LiveData<List<TravelPlan>> getAllPlans() {
        return allPlans;
    }

    public LiveData<List<TravelPlan>> getUserTravelPlans(int userId) {
        return repository.getUserTravelPlans(userId);
    }

    public void insertTravelPlan(TravelPlan plan) {
        repository.insertTravelPlan(plan);
    }

    public void updateTravelPlan(TravelPlan plan) {
        repository.updateTravelPlan(plan);
    }

    public void deleteTravelPlan(TravelPlan plan) {
        repository.deleteTravelPlan(plan);
    }
}