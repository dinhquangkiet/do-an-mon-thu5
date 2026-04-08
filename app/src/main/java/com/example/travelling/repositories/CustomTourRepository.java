package com.example.travelling.repositories;

import androidx.lifecycle.LiveData;

import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.CustomTourDao;
import com.example.travelling.database.dao.TravelPlanDao;
import com.example.travelling.database.entity.CustomTour;
import com.example.travelling.database.entity.CustomTourDayEntity;
import com.example.travelling.database.entity.CustomTourStopEntity;
import com.example.travelling.database.entity.TravelPlan;
import com.example.travelling.database.model.CustomTourWithDays;
import com.example.travelling.models.CustomTourDay;
import com.example.travelling.models.CustomTourStop;

import java.util.ArrayList;
import java.util.List;

public class CustomTourRepository {
    private final TravelDatabase database;
    private final TravelPlanDao travelPlanDao;
    private final CustomTourDao customTourDao;

    public CustomTourRepository(TravelDatabase database) {
        this.database = database;
        this.travelPlanDao = database.travelPlanDao();
        this.customTourDao = database.customTourDao();
    }

    public LiveData<CustomTourWithDays> getCustomTour(int travelPlanId) {
        return customTourDao.getCustomTourWithDays(travelPlanId);
    }

    public CustomTourWithDays getCustomTourSync(int travelPlanId) {
        return customTourDao.getCustomTourWithDaysSync(travelPlanId);
    }

    public long saveCustomTour(TravelPlan plan, List<CustomTourDay> days) {
        final long[] travelPlanId = {-1L};
        database.runInTransaction(() -> {
            travelPlanId[0] = travelPlanDao.insertPlan(plan);
            insertStructuredTour((int) travelPlanId[0], days);
        });
        return travelPlanId[0];
    }

    public void updateCustomTour(int travelPlanId, TravelPlan updatedPlan, List<CustomTourDay> days) {
        database.runInTransaction(() -> {
            updatedPlan.setId(travelPlanId);
            travelPlanDao.updatePlan(updatedPlan);

            CustomTour existingTour = customTourDao.getCustomTourByTravelPlanIdSync(travelPlanId);
            if (existingTour == null) {
                insertStructuredTour(travelPlanId, days);
                return;
            }

            existingTour.setUpdatedAt(System.currentTimeMillis());
            customTourDao.updateCustomTour(existingTour);
            customTourDao.deleteDaysByCustomTourId(existingTour.getId());
            insertDaysAndStops(existingTour.getId(), days);
        });
    }

    private void insertStructuredTour(int travelPlanId, List<CustomTourDay> days) {
        CustomTour customTour = new CustomTour();
        customTour.setTravelPlanId(travelPlanId);
        customTour.setCreatedAt(System.currentTimeMillis());
        customTour.setUpdatedAt(System.currentTimeMillis());
        long customTourId = customTourDao.insertCustomTour(customTour);
        insertDaysAndStops((int) customTourId, days);
    }

    private void insertDaysAndStops(int customTourId, List<CustomTourDay> days) {
        for (CustomTourDay day : days) {
            CustomTourDayEntity dayEntity = new CustomTourDayEntity();
            dayEntity.setCustomTourId(customTourId);
            dayEntity.setDayNumber(day.getDayNumber());
            long dayId = customTourDao.insertDay(dayEntity);

            List<CustomTourStopEntity> stopEntities = new ArrayList<>();
            for (int i = 0; i < day.getStops().size(); i++) {
                CustomTourStop stop = day.getStops().get(i);
                CustomTourStopEntity stopEntity = new CustomTourStopEntity();
                stopEntity.setDayId((int) dayId);
                stopEntity.setStopOrder(i + 1);
                stopEntity.setTitle(stop.getTitle());
                stopEntity.setTimeLabel(stop.getTimeLabel());
                stopEntity.setNote(stop.getNote());
                stopEntities.add(stopEntity);
            }

            if (!stopEntities.isEmpty()) {
                customTourDao.insertStops(stopEntities);
            }
        }
    }
}
