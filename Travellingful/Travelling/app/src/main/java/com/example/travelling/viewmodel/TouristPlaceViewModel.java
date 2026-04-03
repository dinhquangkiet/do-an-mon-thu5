package com.example.travelling.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.repository.TouristPlaceRepository;

import java.util.List;

public class TouristPlaceViewModel extends AndroidViewModel {
    private TouristPlaceRepository repository;
    private LiveData<List<TouristPlace>> allPlaces;
    
    public TouristPlaceViewModel(@NonNull Application application) {
        super(application);
        repository = new TouristPlaceRepository(application);
        allPlaces = repository.getAllPlaces();
    }
    
    public LiveData<List<TouristPlace>> getAllPlaces() {
        return allPlaces;
    }
    
    public LiveData<TouristPlace> getPlaceById(int id) {
        return repository.getPlaceById(id);
    }
    
    public LiveData<List<TouristPlace>> searchPlaces(String query) {
        return repository.searchPlaces(query);
    }
    
    public LiveData<List<TouristPlace>> getPlacesByCategory(String category) {
        return repository.getPlacesByCategory(category);
    }
    
    public LiveData<List<TouristPlace>> getPlacesByPriceRange(double minPrice, double maxPrice) {
        return repository.getPlacesByPriceRange(minPrice, maxPrice);
    }
    
    public LiveData<List<String>> getAllCategories() {
        return repository.getAllCategories();
    }
    
    public LiveData<List<TouristPlace>> getAllPlacesForAdmin() {
        return repository.getAllPlacesForAdmin();
    }
    
    public void insert(TouristPlace place) {
        repository.insert(place);
    }
    
    public void update(TouristPlace place) {
        repository.update(place);
    }
    
    public void delete(TouristPlace place) {
        repository.delete(place);
    }
    
    public void deleteById(int id) {
        repository.deleteById(id);
    }
}