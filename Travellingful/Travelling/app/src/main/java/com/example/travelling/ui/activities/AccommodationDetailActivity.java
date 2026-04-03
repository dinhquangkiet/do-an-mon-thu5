package com.example.travelling.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.travelling.R;
import com.example.travelling.databinding.ActivityAccommodationDetailBinding;
import com.example.travelling.database.entity.Accommodation;
import com.example.travelling.ui.activities.BookAccommodationActivity;
import com.example.travelling.ui.adapters.AccommodationImageAdapter;
import com.example.travelling.ui.auth.LoginActivity;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.viewmodels.AccommodationViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AccommodationDetailActivity extends AppCompatActivity {

    private ActivityAccommodationDetailBinding binding;
    private AccommodationViewModel accommodationViewModel;
    private SessionManager sessionManager;
    private Accommodation currentAccommodation;
    private int accommodationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAccommodationDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Get accommodation ID from intent
        accommodationId = getIntent().getIntExtra("accommodationId", -1);
        if (accommodationId == -1) {
            Toast.makeText(this, "Accommodation not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupViewModel();
        loadAccommodationDetails();
    }

    private void initViews() {
        sessionManager = new SessionManager(this);

        // Setup toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chi tiết chỗ nghỉ");
        }

        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Setup booking button
        binding.buttonBookNow.setOnClickListener(v -> {
            if (!sessionManager.isLoggedIn()) {
                showLoginRequiredDialog();
                return;
            }

            if (currentAccommodation != null) {
                Intent intent = new Intent(this, BookAccommodationActivity.class);
                intent.putExtra("accommodationId", currentAccommodation.getId());
                intent.putExtra("accommodationName", currentAccommodation.getName());
                intent.putExtra("pricePerNight", currentAccommodation.getPricePerNight());
                intent.putExtra("maxGuests", currentAccommodation.getMaxGuests());
                startActivity(intent);
            }
        });
    }

    private void setupViewModel() {
        accommodationViewModel = new ViewModelProvider(this).get(AccommodationViewModel.class);
    }

    private void loadAccommodationDetails() {
        accommodationViewModel.getAccommodationById(accommodationId).observe(this, accommodation -> {
            if (accommodation != null) {
                currentAccommodation = accommodation;
                displayAccommodationDetails(accommodation);
            } else {
                Toast.makeText(this, "Accommodation not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void displayAccommodationDetails(Accommodation accommodation) {
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        // Set accommodation details
        binding.textAccommodationName.setText(accommodation.getName());
        binding.textAccommodationType.setText(getTypeDisplayName(accommodation.getType()));
        binding.textAddress.setText(accommodation.getAddress());
        binding.textDescription.setText(accommodation.getDescription());
        binding.textPricePerNight.setText(currencyFormat.format(accommodation.getPricePerNight()) + "/đêm");
        binding.textMaxGuests.setText("Tối đa " + accommodation.getMaxGuests() + " khách");
        binding.textRating.setText(String.format("%.1f", accommodation.getRating()));
        binding.textReviewCount.setText("(" + accommodation.getReviewCount() + " đánh giá)");

        // Set amenities if available
        if (accommodation.getAmenities() != null && !accommodation.getAmenities().isEmpty()) {
            binding.textAmenities.setText(parseAmenities(accommodation.getAmenities()));
        } else {
            binding.textAmenities.setText("Không có thông tin tiện ích");
        }

        // Load accommodation images
        loadAccommodationImages(accommodation.getImageUrls());

        // Enable/disable booking button based on availability
        binding.buttonBookNow.setEnabled(accommodation.isAvailable());
        if (!accommodation.isAvailable()) {
            binding.buttonBookNow.setText("Hết phòng");
        }
    }

    private void loadAccommodationImages(String imageUrlsJson) {
        try {
            if (imageUrlsJson != null && !imageUrlsJson.trim().isEmpty()) {
                Gson gson = new Gson();
                Type listType = new TypeToken<ArrayList<String>>() {}.getType();
                List<String> imageUrls = gson.fromJson(imageUrlsJson, listType);

                if (imageUrls != null && !imageUrls.isEmpty()) {
                    // Show ViewPager2 with images
                    binding.viewPagerImages.setVisibility(View.VISIBLE);
                    binding.imageAccommodation.setVisibility(View.GONE);

                    AccommodationImageAdapter adapter = new AccommodationImageAdapter(this, imageUrls);
                    binding.viewPagerImages.setAdapter(adapter);

                    // Setup image indicators
                    setupImageIndicators(imageUrls.size());
                    return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Fallback to default image if no valid URLs
        binding.viewPagerImages.setVisibility(View.GONE);
        binding.imageAccommodation.setVisibility(View.VISIBLE);
        binding.imageAccommodation.setImageResource(getTypeImageResource(currentAccommodation.getType()));
    }

    private void setupImageIndicators(int imageCount) {
        if (imageCount <= 1) {
            binding.layoutImageIndicators.setVisibility(View.GONE);
            return;
        }

        binding.layoutImageIndicators.setVisibility(View.VISIBLE);
        binding.layoutImageIndicators.removeAllViews();

        ImageView[] indicators = new ImageView[imageCount];
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.setMargins(8, 0, 8, 0);

        for (int i = 0; i < imageCount; i++) {
            indicators[i] = new ImageView(this);
            indicators[i].setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_indicator_inactive));
            indicators[i].setLayoutParams(layoutParams);
            binding.layoutImageIndicators.addView(indicators[i]);
        }

        // Set first indicator as active
        if (indicators.length > 0) {
            indicators[0].setImageDrawable(ContextCompat.getDrawable(this, R.drawable.ic_indicator_active));
        }

        // Update indicators when page changes
        binding.viewPagerImages.registerOnPageChangeCallback(new androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                for (int i = 0; i < indicators.length; i++) {
                    if (i == position) {
                        indicators[i].setImageDrawable(ContextCompat.getDrawable(AccommodationDetailActivity.this, R.drawable.ic_indicator_active));
                    } else {
                        indicators[i].setImageDrawable(ContextCompat.getDrawable(AccommodationDetailActivity.this, R.drawable.ic_indicator_inactive));
                    }
                }
            }
        });
    }

    private String getTypeDisplayName(String type) {
        switch (type) {
            case "HOTEL": return "Khách sạn";
            case "BOUTIQUE": return "Khách sạn Boutique";
            case "HOSTEL": return "Hostel";
            case "RESORT": return "Resort";
            case "VILLA": return "Villa";
            case "APARTMENT": return "Căn hộ";
            default: return type;
        }
    }

    private int getTypeImageResource(String type) {
        switch (type) {
            case "HOTEL":
            case "BOUTIQUE":
                return R.drawable.ic_hotel;
            case "RESORT":
                return R.drawable.ic_resort;
            case "VILLA":
                return R.drawable.ic_villa;
            case "HOSTEL":
                return R.drawable.ic_hostel;
            case "APARTMENT":
                return R.drawable.ic_apartment;
            default:
                return R.drawable.ic_hotel;
        }
    }

    private String parseAmenities(String amenitiesJson) {
        try {
            // Simple parsing for JSON array string
            String cleaned = amenitiesJson.replace("[", "").replace("]", "").replace("\"", "");
            return cleaned.replace(",", " • ");
        } catch (Exception e) {
            return "Không có thông tin tiện ích";
        }
    }

    private void showLoginRequiredDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Yêu cầu đăng nhập")
                .setMessage("Bạn cần đăng nhập để đặt chỗ nghỉ. Bạn có muốn đăng nhập ngay không?")
                .setPositiveButton("Đăng nhập", (dialog, which) -> {
                    Intent intent = new Intent(this, LoginActivity.class);
                    startActivity(intent);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
