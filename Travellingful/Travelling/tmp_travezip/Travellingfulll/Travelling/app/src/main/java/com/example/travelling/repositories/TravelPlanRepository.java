package com.example.travelling.repositories;

import androidx.lifecycle.LiveData;
import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.TravelPlanDao;
import com.example.travelling.database.entity.TravelPlan;
import java.util.List;

public class TravelPlanRepository {
    private TravelPlanDao travelPlanDao;
    private LiveData<List<TravelPlan>> allPlans;

    public TravelPlanRepository(TravelPlanDao travelPlanDao) {
        this.travelPlanDao = travelPlanDao;
        allPlans = travelPlanDao.getAllPlans();
    }

    public LiveData<List<TravelPlan>> getAllPlans() {
        return allPlans;
    }

    public LiveData<List<TravelPlan>> getUserTravelPlans(int userId) {
        return travelPlanDao.getPlansByUser(userId);
    }

    public void insertTravelPlan(TravelPlan plan) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            travelPlanDao.insertPlan(plan);
        });
    }

    public void updateTravelPlan(TravelPlan plan) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            travelPlanDao.updatePlan(plan);
        });
    }

    public void deleteTravelPlan(TravelPlan plan) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            travelPlanDao.deletePlan(plan);
        });
    }
}