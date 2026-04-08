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
import com.example.travelling.databinding.FragmentHomeBinding;
import com.example.travelling.database.entity.Accommodation;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.ui.activities.AccommodationDetailActivity;
import com.example.travelling.ui.activities.PlaceDetailActivity;
import com.example.travelling.ui.adapters.TouristPlaceAdapter;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.viewmodel.TouristPlaceViewModel;
import com.example.travelling.viewmodels.AccommodationViewModel;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private TouristPlaceViewModel placeViewModel;
    private AccommodationViewModel accommodationViewModel;
    private TouristPlaceAdapter placesAdapter;
    private AccommodationAdapter accommodationAdapter;
    private SessionManager sessionManager;

    private List<TouristPlace> allPlaces = new ArrayList<>();
    private List<Accommodation> allAccommodations = new ArrayList<>();
    private String searchQuery = "";
    private int currentTab = 0; // 0 = All, 1 = Places, 2 = Accommodations

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        placeViewModel = new ViewModelProvider(this).get(TouristPlaceViewModel.class);
        accommodationViewModel = new ViewModelProvider(this).get(AccommodationViewModel.class);

        setupViews();
        setupRecyclerViews();
        setupTabLayout();
        setupSearch();
        observeData();
    }

    private void setupViews() {
        binding.textWelcome.setText("Xin chao, " + sessionManager.getFullName() + "!");
        binding.swipeRefresh.setOnRefreshListener(this::refreshData);
    }

    private void setupRecyclerViews() {
        placesAdapter = new TouristPlaceAdapter(place -> {
            Intent intent = new Intent(requireContext(), PlaceDetailActivity.class);
            intent.putExtra("place_id", place.getId());
            startActivity(intent);
        });
        binding.recyclerViewPlaces.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewPlaces.setAdapter(placesAdapter);

        accommodationAdapter = new AccommodationAdapter(requireContext(), new ArrayList<>());
        accommodationAdapter.setOnAccommodationClickListener(accommodation -> {
            Intent intent = new Intent(requireContext(), AccommodationDetailActivity.class);
            intent.putExtra("accommodationId", accommodation.getId());
            startActivity(intent);
        });
        binding.recyclerViewAccommodations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewAccommodations.setAdapter(accommodationAdapter);
    }

    private void setupTabLayout() {
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Tat ca"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Dia diem"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Cho nghi"));

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                updateVisibility();
                filterContent();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupSearch() {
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

    private void observeData() {
        placeViewModel.getAllPlaces().observe(getViewLifecycleOwner(), places -> {
            binding.swipeRefresh.setRefreshing(false);
            if (places != null) {
                allPlaces = places;
                filterContent();
            }
        });

        accommodationViewModel.getAllAvailableAccommodations().observe(getViewLifecycleOwner(), accommodations -> {
            binding.swipeRefresh.setRefreshing(false);
            if (accommodations != null) {
                allAccommodations = accommodations;
                filterContent();
            }
        });
    }

    private void refreshData() {
        binding.swipeRefresh.setRefreshing(true);
    }

    private void updateVisibility() {
        switch (currentTab) {
            case 0:
                binding.textPopularPlaces.setVisibility(View.VISIBLE);
                binding.recyclerViewPlaces.setVisibility(View.VISIBLE);
                binding.textPopularAccommodations.setVisibility(View.VISIBLE);
                binding.recyclerViewAccommodations.setVisibility(View.VISIBLE);
                break;
            case 1:
                binding.textPopularPlaces.setVisibility(View.VISIBLE);
                binding.recyclerViewPlaces.setVisibility(View.VISIBLE);
                binding.textPopularAccommodations.setVisibility(View.GONE);
                binding.recyclerViewAccommodations.setVisibility(View.GONE);
                break;
            case 2:
                binding.textPopularPlaces.setVisibility(View.GONE);
                binding.recyclerViewPlaces.setVisibility(View.GONE);
                binding.textPopularAccommodations.setVisibility(View.VISIBLE);
                binding.recyclerViewAccommodations.setVisibility(View.VISIBLE);
                break;
            default:
                break;
        }
    }

    private void filterContent() {
        List<TouristPlace> filteredPlaces = allPlaces.stream()
                .filter(place -> place.getName().toLowerCase().contains(searchQuery)
                        || place.getLocation().toLowerCase().contains(searchQuery)
                        || place.getCategory().toLowerCase().contains(searchQuery))
                .limit(5)
                .collect(Collectors.toList());

        List<Accommodation> filteredAccommodations = allAccommodations.stream()
                .filter(accommodation -> accommodation.getName().toLowerCase().contains(searchQuery)
                        || accommodation.getAddress().toLowerCase().contains(searchQuery)
                        || accommodation.getType().toLowerCase().contains(searchQuery))
                .limit(5)
                .collect(Collectors.toList());

        placesAdapter.submitList(filteredPlaces);
        accommodationAdapter.updateAccommodations(filteredAccommodations);
        updateVisibility();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
