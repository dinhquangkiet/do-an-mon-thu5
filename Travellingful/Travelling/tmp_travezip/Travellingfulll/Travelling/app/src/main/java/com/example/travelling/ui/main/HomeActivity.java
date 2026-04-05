package com.example.travelling.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.fragment.app.Fragment;

import com.example.travelling.R;
import com.example.travelling.databinding.ActivityHomeBinding;
import com.example.travelling.ui.auth.LoginActivity;
import com.example.travelling.ui.chat.ChatGroupsActivity;
import com.example.travelling.ui.fragments.AiPlanFragment;
import com.example.travelling.ui.fragments.BookingsFragment;
import com.example.travelling.ui.fragments.HomeFragment;
import com.example.travelling.ui.fragments.PlacesFragment;
import com.example.travelling.ui.fragments.ProfileFragment;
import com.example.travelling.utils.SessionManager;
import com.google.android.material.navigation.NavigationView;

public class HomeActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {
    
    private ActivityHomeBinding binding;
    private SessionManager sessionManager;
    private ActionBarDrawerToggle toggle;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        sessionManager = new SessionManager(this);
        
        setupToolbar();
        setupNavigationDrawer();
        setupBottomNavigation();
        
        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
            binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        }
        
        updateNavigationHeader();
    }
    
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
    }
    
    private void setupNavigationDrawer() {
        toggle = new ActionBarDrawerToggle(
                this, binding.drawerLayout, binding.toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        
        binding.navView.setNavigationItemSelectedListener(this);
    }
    
    private void setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            
            if (item.getItemId() == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (item.getItemId() == R.id.nav_places) {
                fragment = new PlacesFragment();
            } else if (item.getItemId() == R.id.nav_bookings) {
                fragment = new BookingsFragment();
            } else if (item.getItemId() == R.id.nav_ai_plan) {
                fragment = new AiPlanFragment();
            } else if (item.getItemId() == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }
            
            return loadFragment(fragment);
        });
    }
    
    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.nav_host_fragment, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    public void openPlannerTab() {
        binding.bottomNavigation.setSelectedItemId(R.id.nav_ai_plan);
    }
    
    private void updateNavigationHeader() {
        View headerView = binding.navView.getHeaderView(0);
        TextView textViewName = headerView.findViewById(R.id.textViewName);
        TextView textViewEmail = headerView.findViewById(R.id.textViewEmail);
        
        textViewName.setText(sessionManager.getFullName());
        textViewEmail.setText(sessionManager.getUserEmail());
    }
    
    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == R.id.nav_home) {
            loadFragment(new HomeFragment());
            binding.bottomNavigation.setSelectedItemId(R.id.nav_home);
        } else if (id == R.id.nav_my_bookings) {
            loadFragment(new BookingsFragment());
            binding.bottomNavigation.setSelectedItemId(R.id.nav_bookings);
        } else if (id == R.id.nav_my_plans) {
            loadFragment(new AiPlanFragment());
            binding.bottomNavigation.setSelectedItemId(R.id.nav_ai_plan);
        } else if (id == R.id.nav_group_chat) {
            startActivity(new Intent(this, ChatGroupsActivity.class));
        } else if (id == R.id.nav_profile) {
            loadFragment(new ProfileFragment());
            binding.bottomNavigation.setSelectedItemId(R.id.nav_profile);
        } else if (id == R.id.nav_logout) {
            logout();
        }
        
        binding.drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }
    
    private void logout() {
        sessionManager.logoutUser();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
    
    @Override
    public void onBackPressed() {
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }
}
