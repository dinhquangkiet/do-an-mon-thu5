package com.example.travelling.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.TouristPlaceDao;
import com.example.travelling.database.entity.TouristPlace;

import java.util.List;
import java.util.concurrent.Future;

public class TouristPlaceRepository {
    private TouristPlaceDao touristPlaceDao;
    private LiveData<List<TouristPlace>> allPlaces;
    
    public TouristPlaceRepository(Application application) {
        TravelDatabase db = TravelDatabase.getDatabase(application);
        touristPlaceDao = db.touristPlaceDao();
        allPlaces = touristPlaceDao.getAllPlaces();
    }
    
    public LiveData<List<TouristPlace>> getAllPlaces() {
        return allPlaces;
    }
    
    public LiveData<TouristPlace> getPlaceById(int id) {
        return touristPlaceDao.getPlaceById(id);
    }
    
    public LiveData<List<TouristPlace>> searchPlaces(String query) {
        return touristPlaceDao.searchPlaces(query);
    }
    
    public LiveData<List<TouristPlace>> getPlacesByCategory(String category) {
        return touristPlaceDao.getPlacesByCategory(category);
    }
    
    public LiveData<List<TouristPlace>> getPlacesByPriceRange(double minPrice, double maxPrice) {
        return touristPlaceDao.getPlacesByPriceRange(minPrice, maxPrice);
    }
    
    public LiveData<List<String>> getAllCategories() {
        return touristPlaceDao.getAllCategories();
    }
    
    public LiveData<List<TouristPlace>> getAllPlacesForAdmin() {
        return touristPlaceDao.getAllPlacesForAdmin();
    }
    
    public void insert(TouristPlace place) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            touristPlaceDao.insertPlace(place);
        });
    }
    
    public void update(TouristPlace place) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            touristPlaceDao.updatePlace(place);
        });
    }
    
    public void delete(TouristPlace place) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            touristPlaceDao.deletePlace(place);
        });
    }
    
    public void deleteById(int id) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            touristPlaceDao.deletePlaceById(id);
        });
    }
}