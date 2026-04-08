package com.example.travelling.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.example.travelling.database.entity.CustomTour;
import com.example.travelling.database.entity.CustomTourDayEntity;
import com.example.travelling.database.entity.CustomTourStopEntity;
import com.example.travelling.database.model.CustomTourWithDays;

import java.util.List;

@Dao
public interface CustomTourDao {
    @Insert
    long insertCustomTour(CustomTour customTour);

    @Update
    void updateCustomTour(CustomTour customTour);

    @Insert
    long insertDay(CustomTourDayEntity day);

    @Insert
    void insertStops(List<CustomTourStopEntity> stops);

    @Query("DELETE FROM custom_tour_days WHERE customTourId = :customTourId")
    void deleteDaysByCustomTourId(int customTourId);

    @Query("SELECT * FROM custom_tours WHERE travelPlanId = :travelPlanId LIMIT 1")
    CustomTour getCustomTourByTravelPlanIdSync(int travelPlanId);

    @Transaction
    @Query("SELECT * FROM custom_tours WHERE travelPlanId = :travelPlanId LIMIT 1")
    CustomTourWithDays getCustomTourWithDaysSync(int travelPlanId);

    @Transaction
    @Query("SELECT * FROM custom_tours WHERE travelPlanId = :travelPlanId LIMIT 1")
    LiveData<CustomTourWithDays> getCustomTourWithDays(int travelPlanId);
}
