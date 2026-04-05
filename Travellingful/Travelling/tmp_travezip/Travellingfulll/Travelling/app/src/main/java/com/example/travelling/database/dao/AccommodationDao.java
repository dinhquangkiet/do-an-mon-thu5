package com.example.travelling.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.travelling.database.entity.Accommodation;
import java.util.List;

@Dao
public interface AccommodationDao {

    @Insert
    long insert(Accommodation accommodation);

    @Update
    void update(Accommodation accommodation);

    @Delete
    void delete(Accommodation accommodation);

    @Query("SELECT * FROM accommodations WHERE id = :id")
    LiveData<Accommodation> getAccommodationById(int id);

    @Query("SELECT * FROM accommodations WHERE isAvailable = 1 ORDER BY rating DESC")
    LiveData<List<Accommodation>> getAllAvailableAccommodations();

    @Query("SELECT * FROM accommodations ORDER BY createdAt DESC")
    LiveData<List<Accommodation>> getAllAccommodations();

    @Query("SELECT * FROM accommodations WHERE type = :type AND isAvailable = 1 ORDER BY rating DESC")
    LiveData<List<Accommodation>> getAccommodationsByType(String type);

    @Query("SELECT * FROM accommodations WHERE pricePerNight BETWEEN :minPrice AND :maxPrice AND isAvailable = 1 ORDER BY pricePerNight ASC")
    LiveData<List<Accommodation>> getAccommodationsByPriceRange(double minPrice, double maxPrice);

    @Query("SELECT * FROM accommodations WHERE name LIKE '%' || :query || '%' OR address LIKE '%' || :query || '%' AND isAvailable = 1")
    LiveData<List<Accommodation>> searchAccommodations(String query);

    @Query("SELECT * FROM accommodations WHERE maxGuests >= :guests AND isAvailable = 1 ORDER BY rating DESC")
    LiveData<List<Accommodation>> getAccommodationsForGuests(int guests);

    @Query("SELECT COUNT(*) FROM accommodations")
    int getAccommodationCount();

    @Query("UPDATE accommodations SET rating = :rating, reviewCount = :reviewCount WHERE id = :id")
    void updateRating(int id, double rating, int reviewCount);

    @Query("DELETE FROM accommodations")
    void deleteAll();
}
