package com.example.travelling.ui.admin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.travelling.R;
import com.example.travelling.adapters.AdminPlaceAdapter;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.utils.Panorama360Catalog;
import com.example.travelling.viewmodel.TouristPlaceViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ManagePlacesActivity extends AppCompatActivity implements AdminPlaceAdapter.OnPlaceActionListener {
    private MaterialToolbar toolbar;
    private EditText searchEditText;
    private ChipGroup filterChipGroup;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private TextView emptyTextView;
    private MaterialButton btnAddPlace;
    
    private TouristPlaceViewModel placeViewModel;
    private AdminPlaceAdapter adapter;
    private List<TouristPlace> allPlaces = new ArrayList<>();
    private String currentFilter = "all";
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_places);

        initViews();
        setupToolbar();
        setupClickListeners();
        setupSearch();
        setupFilter();
        setupRecyclerView();
        setupSwipeRefresh();
        setupViewModel();

        loadPlaces();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        searchEditText = findViewById(R.id.searchEditText);
        filterChipGroup = findViewById(R.id.filterChipGroup);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        recyclerView = findViewById(R.id.recyclerViewPlaces);
        emptyTextView = findViewById(R.id.emptyTextView);
        btnAddPlace = findViewById(R.id.btnAddPlace);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Quản lý địa điểm");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupClickListeners() {
        btnAddPlace.setOnClickListener(v -> showAddPlaceDialog());
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().trim();
                filterPlaces();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilter() {
        filterChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip selectedChip = findViewById(checkedIds.get(0));
                String filter = selectedChip.getText().toString().toLowerCase();
                
                switch (filter) {
                    case "tất cả":
                        currentFilter = "all";
                        break;
                    case "hoạt động":
                        currentFilter = "active";
                        break;
                    case "vô hiệu hóa":
                        currentFilter = "inactive";
                        break;
                    case "miễn phí":
                        currentFilter = "free";
                        break;
                    case "có phí":
                        currentFilter = "paid";
                        break;
                    default:
                        currentFilter = "all";
                }
                filterPlaces();
            }
        });

        // Check first chip by default
        if (filterChipGroup.getChildCount() > 0) {
            ((Chip) filterChipGroup.getChildAt(0)).setChecked(true);
        }
    }

    private void setupRecyclerView() {
        adapter = new AdminPlaceAdapter(this, new ArrayList<>());
        adapter.setOnPlaceActionListener(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::loadPlaces);
        swipeRefreshLayout.setColorSchemeResources(
                R.color.primary,
                R.color.primary_variant,
                R.color.secondary
        );
    }

    private void setupViewModel() {
        placeViewModel = new ViewModelProvider(this).get(TouristPlaceViewModel.class);
        
        placeViewModel.getAllPlacesForAdmin().observe(this, places -> {
            swipeRefreshLayout.setRefreshing(false);
            if (places != null) {
                allPlaces = places;
                filterPlaces();
            }
        });
    }

    private void loadPlaces() {
        swipeRefreshLayout.setRefreshing(true);
        // ViewModel will automatically trigger the observer
    }

    private void filterPlaces() {
        List<TouristPlace> filteredPlaces = allPlaces.stream()
                .filter(place -> matchesSearch(place))
                .filter(place -> matchesFilter(place))
                .collect(Collectors.toList());

        adapter.updatePlaces(filteredPlaces);
        updateEmptyState(filteredPlaces.isEmpty());
    }

    private boolean matchesSearch(TouristPlace place) {
        if (currentSearchQuery.isEmpty()) return true;
        
        String query = currentSearchQuery.toLowerCase();
        return place.getName().toLowerCase().contains(query) ||
               place.getLocation().toLowerCase().contains(query) ||
               place.getDescription().toLowerCase().contains(query) ||
               place.getCategory().toLowerCase().contains(query);
    }

    private boolean matchesFilter(TouristPlace place) {
        switch (currentFilter) {
            case "active":
                return place.isAvailable();
            case "inactive":
                return !place.isAvailable();
            case "free":
                return place.getPrice() == 0;
            case "paid":
                return place.getPrice() > 0;
            case "all":
            default:
                return true;
        }
    }

    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            recyclerView.setVisibility(View.GONE);
            emptyTextView.setVisibility(View.VISIBLE);
            emptyTextView.setText("Không tìm thấy địa điểm nào");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyTextView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEditPlace(TouristPlace place) {
        showEditPlaceDialog(place);
    }

    @Override
    public void onTogglePlaceStatus(TouristPlace place) {
        String action = place.isAvailable() ? "vô hiệu hóa" : "kích hoạt";
        String message = "Bạn có chắc chắn muốn " + action + " địa điểm " + place.getName() + "?";
        
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xác nhận")
                .setMessage(message)
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    place.setAvailable(!place.isAvailable());
                    placeViewModel.update(place);
                    Toast.makeText(this, "Đã " + action + " địa điểm thành công", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onDeletePlace(TouristPlace place) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa địa điểm " + place.getName() + "?\nHành động này không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    placeViewModel.delete(place);
                    Toast.makeText(this, "Đã xóa địa điểm thành công", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showAddPlaceDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_edit_place, null);
        
        TextInputEditText editName = dialogView.findViewById(R.id.editPlaceName);
        TextInputEditText editLocation = dialogView.findViewById(R.id.editPlaceLocation);
        TextInputEditText editDescription = dialogView.findViewById(R.id.editPlaceDescription);
        TextInputEditText editCategory = dialogView.findViewById(R.id.editPlaceCategory);
        TextInputEditText editPrice = dialogView.findViewById(R.id.editPlacePrice);
        TextInputEditText editRating = dialogView.findViewById(R.id.editPlaceRating);
        TextInputEditText editImageUrl = dialogView.findViewById(R.id.editPlaceImageUrl);
        TextInputEditText editPanorama360Url = dialogView.findViewById(R.id.editPlacePanorama360Url);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Thêm địa điểm mới")
                .setView(dialogView)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    if (validatePlaceInput(editName, editLocation, editDescription, editCategory, editPrice, editRating)) {
                        TouristPlace newPlace = createPlaceFromInput(editName, editLocation, editDescription,
                                editCategory, editPrice, editRating, editImageUrl, editPanorama360Url);
                        placeViewModel.insert(newPlace);
                        Toast.makeText(this, "Đã thêm địa điểm thành công", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showEditPlaceDialog(TouristPlace place) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_edit_place, null);
        
        TextInputEditText editName = dialogView.findViewById(R.id.editPlaceName);
        TextInputEditText editLocation = dialogView.findViewById(R.id.editPlaceLocation);
        TextInputEditText editDescription = dialogView.findViewById(R.id.editPlaceDescription);
        TextInputEditText editCategory = dialogView.findViewById(R.id.editPlaceCategory);
        TextInputEditText editPrice = dialogView.findViewById(R.id.editPlacePrice);
        TextInputEditText editRating = dialogView.findViewById(R.id.editPlaceRating);
        TextInputEditText editImageUrl = dialogView.findViewById(R.id.editPlaceImageUrl);
        TextInputEditText editPanorama360Url = dialogView.findViewById(R.id.editPlacePanorama360Url);

        // Fill current data
        editName.setText(place.getName());
        editLocation.setText(place.getLocation());
        editDescription.setText(place.getDescription());
        editCategory.setText(place.getCategory());
        editPrice.setText(String.valueOf(place.getPrice()));
        editRating.setText(String.valueOf(place.getRating()));
        editImageUrl.setText(place.getImageUrl());
        editPanorama360Url.setText(place.getPanorama360Url());

        new MaterialAlertDialogBuilder(this)
                .setTitle("Chỉnh sửa địa điểm")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    if (validatePlaceInput(editName, editLocation, editDescription, editCategory, editPrice, editRating)) {
                        updatePlaceFromInput(place, editName, editLocation, editDescription,
                                editCategory, editPrice, editRating, editImageUrl, editPanorama360Url);
                        placeViewModel.update(place);
                        Toast.makeText(this, "Đã cập nhật địa điểm thành công", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private boolean validatePlaceInput(TextInputEditText editName, TextInputEditText editLocation,
                                     TextInputEditText editDescription, TextInputEditText editCategory,
                                     TextInputEditText editPrice, TextInputEditText editRating) {
        String name = editName.getText().toString().trim();
        String location = editLocation.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String category = editCategory.getText().toString().trim();
        String priceStr = editPrice.getText().toString().trim();
        String ratingStr = editRating.getText().toString().trim();

        if (name.isEmpty() || location.isEmpty() || description.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin bắt buộc", Toast.LENGTH_SHORT).show();
            return false;
        }

        try {
            double price = priceStr.isEmpty() ? 0 : Double.parseDouble(priceStr);
            float rating = ratingStr.isEmpty() ? 0 : Float.parseFloat(ratingStr);
            
            if (price < 0) {
                Toast.makeText(this, "Giá vé không được âm", Toast.LENGTH_SHORT).show();
                return false;
            }
            
            if (rating < 0 || rating > 5) {
                Toast.makeText(this, "Đánh giá phải từ 0 đến 5", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá vé và đánh giá phải là số hợp lệ", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private TouristPlace createPlaceFromInput(TextInputEditText editName, TextInputEditText editLocation,
                                            TextInputEditText editDescription, TextInputEditText editCategory,
                                            TextInputEditText editPrice, TextInputEditText editRating,
                                            TextInputEditText editImageUrl, TextInputEditText editPanorama360Url) {
        String name = editName.getText().toString().trim();
        String location = editLocation.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String category = editCategory.getText().toString().trim();
        double price = editPrice.getText().toString().trim().isEmpty() ? 0 : 
                      Double.parseDouble(editPrice.getText().toString().trim());
        float rating = editRating.getText().toString().trim().isEmpty() ? 0 : 
                      Float.parseFloat(editRating.getText().toString().trim());
        String imageUrl = editImageUrl.getText().toString().trim();
        
        if (imageUrl.isEmpty()) {
            imageUrl = "https://example.com/default.jpg";
        }

        String panorama360Url = editPanorama360Url.getText().toString().trim();
        TouristPlace place = new TouristPlace(name, description, location, price, imageUrl, rating, category, true);
        place.setPanorama360Url(panorama360Url.isEmpty()
                ? Panorama360Catalog.getDefaultPanoramaUrl()
                : panorama360Url);
        return place;
    }

    private void updatePlaceFromInput(TouristPlace place, TextInputEditText editName, TextInputEditText editLocation,
                                    TextInputEditText editDescription, TextInputEditText editCategory,
                                    TextInputEditText editPrice, TextInputEditText editRating,
                                    TextInputEditText editImageUrl, TextInputEditText editPanorama360Url) {
        place.setName(editName.getText().toString().trim());
        place.setLocation(editLocation.getText().toString().trim());
        place.setDescription(editDescription.getText().toString().trim());
        place.setCategory(editCategory.getText().toString().trim());
        
        String priceStr = editPrice.getText().toString().trim();
        place.setPrice(priceStr.isEmpty() ? 0 : Double.parseDouble(priceStr));
        
        String ratingStr = editRating.getText().toString().trim();
        place.setRating(ratingStr.isEmpty() ? 0 : Float.parseFloat(ratingStr));
        
        String imageUrl = editImageUrl.getText().toString().trim();
        if (!imageUrl.isEmpty()) {
            place.setImageUrl(imageUrl);
        }

        String panorama360Url = editPanorama360Url.getText().toString().trim();
        place.setPanorama360Url(panorama360Url.isEmpty()
                ? Panorama360Catalog.getDefaultPanoramaUrl()
                : panorama360Url);
    }
}
