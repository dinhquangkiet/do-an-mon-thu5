package com.example.travelling.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.travelling.database.entity.User;
import com.example.travelling.repository.UserRepository;

import java.util.List;
import java.util.concurrent.Future;

public class UserViewModel extends AndroidViewModel {
    private UserRepository repository;
    private LiveData<List<User>> allUsers;
    private LiveData<List<User>> allActiveUsers;
    private LiveData<Integer> activeUserCount;
    
    public UserViewModel(@NonNull Application application) {
        super(application);
        repository = new UserRepository(application);
        allUsers = repository.getAllUsers();
        allActiveUsers = repository.getAllActiveUsers();
        activeUserCount = repository.getActiveUserCount();
    }
    
    public LiveData<List<User>> getAllUsers() {
        return allUsers;
    }
    
    public LiveData<List<User>> getAllActiveUsers() {
        return allActiveUsers;
    }
    
    public LiveData<Integer> getActiveUserCount() {
        return activeUserCount;
    }
    
    public LiveData<User> getUserById(int id) {
        return repository.getUserById(id);
    }
    
    public Future<User> login(String username, String password) {
        return repository.login(username, password);
    }
    
    public Future<User> loginWithEmail(String email, String password) {
        return repository.loginWithEmail(email, password);
    }
    
    public Future<User> getUserByUsername(String username) {
        return repository.getUserByUsername(username);
    }
    
    public Future<User> getUserByEmail(String email) {
        return repository.getUserByEmail(email);
    }
    
    public Future<Long> insert(User user) {
        return repository.insert(user);
    }
    
    public void update(User user) {
        repository.update(user);
    }
    
    public void delete(User user) {
        repository.delete(user);
    }
    
    public void deactivateUser(int userId) {
        repository.deactivateUser(userId);
    }
    
    public void activateUser(int userId) {
        repository.activateUser(userId);
    }
}