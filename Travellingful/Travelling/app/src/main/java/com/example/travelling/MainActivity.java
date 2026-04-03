package com.example.travelling;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.travelling.ui.auth.LoginActivity;
import com.example.travelling.ui.main.HomeActivity;
import com.example.travelling.utils.SessionManager;

public class MainActivity extends AppCompatActivity {
    
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        sessionManager = new SessionManager(this);
        
        // Check if user is already logged in
        if (sessionManager.isLoggedIn()) {
            // User is logged in, go to home
            startActivity(new Intent(this, HomeActivity.class));
        } else {
            // User not logged in, go to login
            startActivity(new Intent(this, LoginActivity.class));
        }
        
        finish(); // Close this activity
    }
}