package com.example.travelling.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.travelling.database.entity.TravelPlan;

import java.util.List;

@Dao
public interface TravelPlanDao {
    
    @Query("SELECT * FROM travel_plans WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<TravelPlan>> getPlansByUser(int userId);
    
    @Query("SELECT * FROM travel_plans WHERE id = :id")
    LiveData<TravelPlan> getPlanById(int id);
    
    @Query("SELECT * FROM travel_plans WHERE userId = :userId AND isFavorite = 1 ORDER BY createdAt DESC")
    LiveData<List<TravelPlan>> getFavoritePlansByUser(int userId);
    
    @Query("SELECT * FROM travel_plans ORDER BY createdAt DESC")
    LiveData<List<TravelPlan>> getAllPlans();
    
    @Query("SELECT COUNT(*) FROM travel_plans WHERE userId = :userId")
    LiveData<Integer> getPlanCountByUser(int userId);
    
    @Insert
    long insertPlan(TravelPlan plan);
    
    @Update
    void updatePlan(TravelPlan plan);
    
    @Delete
    void deletePlan(TravelPlan plan);
    
    @Query("UPDATE travel_plans SET isFavorite = :isFavorite WHERE id = :planId")
    void updateFavoriteStatus(int planId, boolean isFavorite);
    
    @Query("DELETE FROM travel_plans WHERE id = :id")
    void deletePlanById(int id);
}