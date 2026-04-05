package com.example.travelling.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.travelling.database.entity.TouristPlace;

import java.util.List;

@Dao
public interface TouristPlaceDao {
    
    @Query("SELECT * FROM tourist_places WHERE isAvailable = 1 ORDER BY rating DESC")
    LiveData<List<TouristPlace>> getAllPlaces();
    
    @Query("SELECT * FROM tourist_places WHERE id = :id")
    LiveData<TouristPlace> getPlaceById(int id);

    @Query("SELECT * FROM tourist_places WHERE id = :id LIMIT 1")
    TouristPlace getPlaceByIdNow(int id);
    
    @Query("SELECT * FROM tourist_places WHERE name LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%'")
    LiveData<List<TouristPlace>> searchPlaces(String query);
    
    @Query("SELECT * FROM tourist_places WHERE category = :category AND isAvailable = 1")
    LiveData<List<TouristPlace>> getPlacesByCategory(String category);
    
    @Query("SELECT * FROM tourist_places WHERE price BETWEEN :minPrice AND :maxPrice AND isAvailable = 1")
    LiveData<List<TouristPlace>> getPlacesByPriceRange(double minPrice, double maxPrice);
    
    @Query("SELECT DISTINCT category FROM tourist_places WHERE isAvailable = 1")
    LiveData<List<String>> getAllCategories();

    @Query("SELECT COUNT(*) FROM tourist_places")
    int getPlaceCount();
    
    @Insert
    long insertPlace(TouristPlace place);
    
    @Update
    void updatePlace(TouristPlace place);
    
    @Delete
    void deletePlace(TouristPlace place);
    
    @Query("DELETE FROM tourist_places WHERE id = :id")
    void deletePlaceById(int id);
    
    // Admin methods
    @Query("SELECT * FROM tourist_places ORDER BY id DESC")
    LiveData<List<TouristPlace>> getAllPlacesForAdmin();

    @Query("DELETE FROM tourist_places")
    void deleteAll();
}
