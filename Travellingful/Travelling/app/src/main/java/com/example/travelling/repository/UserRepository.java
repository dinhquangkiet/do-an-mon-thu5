package com.example.travelling.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.UserDao;
import com.example.travelling.database.entity.User;
import com.example.travelling.utils.PasswordUtils;

import java.util.List;
import java.util.concurrent.Future;

public class UserRepository {
    private UserDao userDao;
    private LiveData<List<User>> allUsers;
    
    public UserRepository(Application application) {
        TravelDatabase db = TravelDatabase.getDatabase(application);
        userDao = db.userDao();
        allUsers = userDao.getAllUsers();
    }
    
    public LiveData<List<User>> getAllUsers() {
        return allUsers;
    }
    
    public LiveData<List<User>> getAllActiveUsers() {
        return userDao.getAllActiveUsers();
    }
    
    public LiveData<User> getUserById(int id) {
        return userDao.getUserById(id);
    }
    
    public LiveData<Integer> getActiveUserCount() {
        return userDao.getActiveUserCount();
    }
    
    public Future<User> login(String username, String password) {
        return TravelDatabase.databaseWriteExecutor.submit(() -> {
            User user = userDao.getActiveUserByUsername(username);
            return verifyAndUpgradePasswordIfNeeded(user, password);
        });
    }
    
    public Future<User> loginWithEmail(String email, String password) {
        return TravelDatabase.databaseWriteExecutor.submit(() -> {
            User user = userDao.getActiveUserByEmail(email);
            return verifyAndUpgradePasswordIfNeeded(user, password);
        });
    }
    
    public Future<User> getUserByUsername(String username) {
        return TravelDatabase.databaseWriteExecutor.submit(() -> {
            return userDao.getUserByUsername(username);
        });
    }
    
    public Future<User> getUserByEmail(String email) {
        return TravelDatabase.databaseWriteExecutor.submit(() -> {
            return userDao.getUserByEmail(email);
        });
    }
    
    public Future<Long> insert(User user) {
        return TravelDatabase.databaseWriteExecutor.submit(() -> {
            return userDao.insertUser(user);
        });
    }
    
    public void update(User user) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            userDao.updateUser(user);
        });
    }
    
    public void delete(User user) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            userDao.deleteUser(user);
        });
    }
    
    public void deactivateUser(int userId) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            userDao.deactivateUser(userId);
        });
    }
    
    public void activateUser(int userId) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            userDao.activateUser(userId);
        });
    }

    private User verifyAndUpgradePasswordIfNeeded(User user, String rawPassword) {
        if (user == null || !PasswordUtils.verify(rawPassword, user.getPassword())) {
            return null;
        }

        if (!PasswordUtils.isHashed(user.getPassword())) {
            String hashed = PasswordUtils.hashPassword(rawPassword);
            userDao.updatePasswordById(user.getId(), hashed);
            user.setPassword(hashed);
        }
        return user;
    }
}
