package com.example.travelling.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.travelling.databinding.ActivityAdminDashboardBinding;
import com.example.travelling.ui.auth.LoginActivity;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.viewmodel.TouristPlaceViewModel;
import com.example.travelling.viewmodel.UserViewModel;
import com.example.travelling.viewmodels.AccommodationBookingViewModel;
import com.example.travelling.viewmodels.BookingViewModel;

public class AdminDashboardActivity extends AppCompatActivity {

    private ActivityAdminDashboardBinding binding;
    private SessionManager sessionManager;
    private TouristPlaceViewModel placeViewModel;
    private UserViewModel userViewModel;
    private BookingViewModel bookingViewModel;
    private AccommodationBookingViewModel accommodationBookingViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        placeViewModel = new ViewModelProvider(this).get(TouristPlaceViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        accommodationBookingViewModel = new ViewModelProvider(this).get(AccommodationBookingViewModel.class);

        if (!sessionManager.isAdmin()) {
            Toast.makeText(this, "Ban khong co quyen truy cap!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setupViews();
        setupClickListeners();
        loadStatistics();
    }

    private void setupViews() {
        setSupportActionBar(binding.toolbar);
        binding.textWelcomeAdmin.setText("Xin chao " + sessionManager.getFullName() + "!");
    }

    private void setupClickListeners() {
        binding.cardManagePlaces.setOnClickListener(v ->
                startActivity(new Intent(this, ManagePlacesActivity.class)));

        binding.cardManageUsers.setOnClickListener(v ->
                startActivity(new Intent(this, ManageUsersActivity.class)));

        binding.cardManageBookings.setOnClickListener(v ->
                startActivity(new Intent(this, ManageBookingsActivity.class)));

        binding.cardManageAccommodationBookings.setOnClickListener(v ->
                startActivity(new Intent(this, ManageAccommodationBookingsActivity.class)));

        binding.cardVerifyTicketQr.setOnClickListener(v ->
                startActivity(new Intent(this, VerifyTicketQrActivity.class)));

        binding.btnLogout.setOnClickListener(v -> logout());
    }

    private void loadStatistics() {
        placeViewModel.getAllPlacesForAdmin().observe(this, places -> {
            if (places != null) {
                binding.textTotalPlaces.setText(String.valueOf(places.size()));
            }
        });

        userViewModel.getActiveUserCount().observe(this, count -> {
            if (count != null) {
                binding.textTotalUsers.setText(String.valueOf(count));
            }
        });

        bookingViewModel.getBookingCount().observe(this, count -> {
            if (count != null) {
                binding.textTotalBookings.setText(String.valueOf(count));
            }
        });

        accommodationBookingViewModel.getAccommodationBookingCount().observe(this, count -> {
            if (count != null) {
                binding.textTotalAccommodationBookings.setText(String.valueOf(count));
            }
        });
    }

    private void logout() {
        sessionManager.logoutUser();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
        Toast.makeText(this, "Da dang xuat", Toast.LENGTH_SHORT).show();
    }
}
