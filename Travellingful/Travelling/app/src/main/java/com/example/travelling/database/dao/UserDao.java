package com.example.travelling.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.travelling.database.entity.User;

import java.util.List;

@Dao
public interface UserDao {
    
    @Query("SELECT * FROM users WHERE username = :username AND password = :password AND isActive = 1")
    User login(String username, String password);
    
    @Query("SELECT * FROM users WHERE email = :email AND password = :password AND isActive = 1")
    User loginWithEmail(String email, String password);
    
    @Query("SELECT * FROM users WHERE username = :username")
    User getUserByUsername(String username);

    @Query("SELECT * FROM users WHERE username = :username AND isActive = 1 LIMIT 1")
    User getActiveUserByUsername(String username);

    @Query("SELECT * FROM users WHERE email = :email")
    User getUserByEmail(String email);

    @Query("SELECT * FROM users WHERE email = :email AND isActive = 1 LIMIT 1")
    User getActiveUserByEmail(String email);
    
    @Query("SELECT * FROM users WHERE email = :email")
    LiveData<User> getUserByEmailLive(String email);
    
    @Query("SELECT * FROM users WHERE id = :id")
    LiveData<User> getUserById(int id);
    
    @Query("SELECT * FROM users WHERE isActive = 1 ORDER BY createdAt DESC")
    LiveData<List<User>> getAllActiveUsers();
    
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    LiveData<List<User>> getAllUsers();
    
    @Query("SELECT COUNT(*) FROM users WHERE isAdmin = 0 AND isActive = 1")
    LiveData<Integer> getActiveUserCount();

    @Query("SELECT COUNT(*) FROM users")
    int getUserCount();
    
    @Insert
    long insertUser(User user);
    
    @Update
    void updateUser(User user);
    
    @Delete
    void deleteUser(User user);
    
    @Query("DELETE FROM users")
    void deleteAll();

    @Query("UPDATE users SET isActive = 0 WHERE id = :userId")
    void deactivateUser(int userId);

    @Query("UPDATE users SET isActive = 1 WHERE id = :userId")
    void activateUser(int userId);

    @Query("UPDATE users SET password = :hashedPassword WHERE id = :userId")
    void updatePasswordById(int userId, String hashedPassword);
}
