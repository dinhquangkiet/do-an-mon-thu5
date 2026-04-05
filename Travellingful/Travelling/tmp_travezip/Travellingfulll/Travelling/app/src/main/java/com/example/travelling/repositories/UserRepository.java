package com.example.travelling.repositories;

import androidx.lifecycle.LiveData;
import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.UserDao;
import com.example.travelling.database.entity.User;
import java.util.List;

public class UserRepository {
    private UserDao userDao;
    private LiveData<List<User>> allUsers;

    public UserRepository(UserDao userDao) {
        this.userDao = userDao;
        allUsers = userDao.getAllUsers();
    }

    public LiveData<List<User>> getAllUsers() {
        return allUsers;
    }

    public LiveData<User> getUserByEmail(String email) {
        return userDao.getUserByEmailLive(email);
    }

    public LiveData<User> getUserById(int id) {
        return userDao.getUserById(id);
    }

    public void insertUser(User user) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            userDao.insertUser(user);
        });
    }

    public void updateUser(User user) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            userDao.updateUser(user);
        });
    }

    public void deleteUser(User user) {
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            userDao.deleteUser(user);
        });
    }
}