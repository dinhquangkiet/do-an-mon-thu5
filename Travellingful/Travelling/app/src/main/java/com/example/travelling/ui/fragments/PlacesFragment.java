package com.example.travelling.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.travelling.adapters.AccommodationAdapter;
import com.example.travelling.databinding.FragmentPlacesBinding;
import com.example.travelling.database.entity.Accommodation;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.ui.activities.PlaceDetailActivity;
import com.example.travelling.ui.activities.AccommodationDetailActivity;
import com.example.travelling.ui.adapters.TouristPlaceAdapter;
import com.example.travelling.viewmodel.TouristPlaceViewModel;
import com.example.travelling.viewmodels.AccommodationViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class PlacesFragment extends Fragment {
    
    private FragmentPlacesBinding binding;
    private TouristPlaceViewModel placeViewModel;
    private AccommodationViewModel accommodationViewModel;
    private TouristPlaceAdapter placesAdapter;
    private AccommodationAdapter accommodationAdapter;

    private List<TouristPlace> allPlaces = new ArrayList<>();
    private List<Accommodation> allAccommodations = new ArrayList<>();
    private String searchQuery = "";
    private String selectedCategory = "";
    private int currentTab = 0; // 0 = Places, 1 = Accommodations

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentPlacesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        placeViewModel = new ViewModelProvider(this).get(TouristPlaceViewModel.class);
        accommodationViewModel = new ViewModelProvider(this).get(AccommodationViewModel.class);

        setupTabLayout();
        setupRecyclerView();
        setupSearchView();
        setupCategoryFilter();
        setupSwipeRefresh();
        observeData();
    }

    private void setupTabLayout() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Địa điểm"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Chỗ nghỉ"));

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                setupRecyclerView(); // Reset adapter for current tab
                updateCategoryChips(); // Update category chips based on tab
                filterContent();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }
    
    private void setupRecyclerView() {
        if (currentTab == 0) {
            // Tourist Places tab
            placesAdapter = new TouristPlaceAdapter(place -> {
                Intent intent = new Intent(requireContext(), PlaceDetailActivity.class);
                intent.putExtra("place_id", place.getId());
                startActivity(intent);
            });
            binding.recyclerViewContent.setLayoutManager(new LinearLayoutManager(requireContext()));
            binding.recyclerViewContent.setAdapter(placesAdapter);
        } else {
            // Accommodations tab
            accommodationAdapter = new AccommodationAdapter(requireContext(), new ArrayList<>());
            accommodationAdapter.setOnAccommodationClickListener(accommodation -> {
                Intent intent = new Intent(requireContext(), AccommodationDetailActivity.class);
                intent.putExtra("accommodationId", accommodation.getId());
                startActivity(intent);
            });
            binding.recyclerViewContent.setLayoutManager(new LinearLayoutManager(requireContext()));
            binding.recyclerViewContent.setAdapter(accommodationAdapter);
        }
    }
    
    private void setupSearchView() {
        binding.editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase();
                filterContent();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupCategoryFilter() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedCategory = "";
            } else {
                Chip selectedChip = group.findViewById(checkedIds.get(0));
                selectedCategory = selectedChip.getText().toString();
            }
            filterContent();
        });
    }
    
    private void updateCategoryChips() {
        // Clear current chips
        binding.chipGroupCategories.removeAllViews();

        // Add "All" chip
        Chip chipAll = new Chip(requireContext());
        chipAll.setText("Tất cả");
        chipAll.setChecked(true);
        chipAll.setCheckable(true);
        binding.chipGroupCategories.addView(chipAll);

        if (currentTab == 0) {
            // Tourist place categories
            String[] placeCategories = {"Thiên nhiên", "Văn hóa", "Biển đảo", "Thành phố"};
            for (String category : placeCategories) {
                Chip chip = new Chip(requireContext());
                chip.setText(category);
                chip.setCheckable(true);
                binding.chipGroupCategories.addView(chip);
            }
        } else {
            // Accommodation types
            String[] accommodationTypes = {"Khách sạn", "Resort", "Villa", "Hostel", "Căn hộ"};
            for (String type : accommodationTypes) {
                Chip chip = new Chip(requireContext());
                chip.setText(type);
                chip.setCheckable(true);
                binding.chipGroupCategories.addView(chip);
            }
        }

        // Reset selection
        selectedCategory = "";
    }
    
    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(() -> {
            // Refresh data - the observers will automatically update
            binding.swipeRefresh.setRefreshing(false);
        });

        binding.swipeRefresh.setColorSchemeResources(
            com.example.travelling.R.color.primary_blue,
            com.example.travelling.R.color.secondary_orange,
            com.example.travelling.R.color.accent_green
        );
    }
    
    private void observeData() {
        // Observe tourist places
        placeViewModel.getAllPlaces().observe(getViewLifecycleOwner(), places -> {
            binding.swipeRefresh.setRefreshing(false);
            if (places != null) {
                allPlaces = places;
                if (currentTab == 0) {
                    filterContent();
                }
            }
        });

        // Observe accommodations
        accommodationViewModel.getAllAvailableAccommodations().observe(getViewLifecycleOwner(), accommodations -> {
            binding.swipeRefresh.setRefreshing(false);
            if (accommodations != null) {
                allAccommodations = accommodations;
                if (currentTab == 1) {
                    filterContent();
                }
            }
        });
    }

    private void filterContent() {
        if (currentTab == 0) {
            // Filter tourist places
            List<TouristPlace> filteredPlaces = allPlaces.stream()
                    .filter(place -> {
                        boolean matchesSearch = searchQuery.isEmpty() ||
                                place.getName().toLowerCase().contains(searchQuery) ||
                                place.getLocation().toLowerCase().contains(searchQuery) ||
                                place.getDescription().toLowerCase().contains(searchQuery);

                        boolean matchesCategory = selectedCategory.isEmpty() ||
                                selectedCategory.equals("Tất cả") ||
                                place.getCategory().equals(selectedCategory);

                        return matchesSearch && matchesCategory;
                    })
                    .collect(Collectors.toList());

            if (placesAdapter != null) {
                placesAdapter.submitList(filteredPlaces);
            }
            showEmptyState(filteredPlaces.isEmpty());

        } else {
            // Filter accommodations
            List<Accommodation> filteredAccommodations = allAccommodations.stream()
                    .filter(accommodation -> {
                        boolean matchesSearch = searchQuery.isEmpty() ||
                                accommodation.getName().toLowerCase().contains(searchQuery) ||
                                accommodation.getAddress().toLowerCase().contains(searchQuery) ||
                                accommodation.getDescription().toLowerCase().contains(searchQuery);

                        boolean matchesCategory = selectedCategory.isEmpty() ||
                                selectedCategory.equals("Tất cả") ||
                                getTypeDisplayName(accommodation.getType()).equals(selectedCategory);

                        return matchesSearch && matchesCategory;
                    })
                    .collect(Collectors.toList());

            if (accommodationAdapter != null) {
                accommodationAdapter.updateAccommodations(filteredAccommodations);
            }
            showEmptyState(filteredAccommodations.isEmpty());
        }
    }
    
    private String getTypeDisplayName(String type) {
        switch (type) {
            case "HOTEL": return "Khách sạn";
            case "BOUTIQUE": return "Khách sạn";
            case "RESORT": return "Resort";
            case "VILLA": return "Villa";
            case "HOSTEL": return "Hostel";
            case "APARTMENT": return "Căn hộ";
            default: return type;
        }
    }
    
    private void showEmptyState(boolean show) {
        if (show) {
            binding.recyclerViewContent.setVisibility(View.GONE);
            binding.textEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerViewContent.setVisibility(View.VISIBLE);
            binding.textEmptyState.setVisibility(View.GONE);
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}