package com.example.travelling.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.adapters.AccommodationAdapter;
import com.example.travelling.databinding.FragmentPlacesBinding;
import com.example.travelling.database.entity.Accommodation;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.ui.activities.AccommodationDetailActivity;
import com.example.travelling.ui.activities.PlaceDetailActivity;
import com.example.travelling.ui.adapters.TouristPlaceAdapter;
import com.example.travelling.utils.PlacePriorityManager;
import com.example.travelling.utils.PriorityPlaceDraftManager;
import com.example.travelling.viewmodel.TouristPlaceViewModel;
import com.example.travelling.viewmodels.AccommodationViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.tabs.TabLayout;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class PlacesFragment extends Fragment {

    private FragmentPlacesBinding binding;
    private TouristPlaceViewModel placeViewModel;
    private AccommodationViewModel accommodationViewModel;
    private TouristPlaceAdapter placesAdapter;
    private AccommodationAdapter accommodationAdapter;
    private PlacePriorityManager placePriorityManager;
    private PriorityPlaceDraftManager priorityPlaceDraftManager;
    private ItemTouchHelper placePriorityTouchHelper;

    private List<TouristPlace> allPlaces = new ArrayList<>();
    private List<Accommodation> allAccommodations = new ArrayList<>();
    private String searchQuery = "";
    private String selectedCategory = "";
    private int currentTab = 0;
    private boolean dragReordered = false;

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
        placePriorityManager = new PlacePriorityManager(requireContext());
        priorityPlaceDraftManager = new PriorityPlaceDraftManager(requireContext());

        setupTabLayout();
        setupRecyclerView();
        setupPriorityDrag();
        updateCategoryChips();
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
                setupRecyclerView();
                updateCategoryChips();
                filterContent();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
    }

    private void setupRecyclerView() {
        binding.recyclerViewContent.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerViewContent.setHasFixedSize(true);

        if (currentTab == 0) {
            if (placesAdapter == null) {
                placesAdapter = new TouristPlaceAdapter(place -> {
                    Intent intent = new Intent(requireContext(), PlaceDetailActivity.class);
                    intent.putExtra("place_id", place.getId());
                    startActivity(intent);
                });
            }
            placesAdapter.setPriorityModeEnabled(true);
            binding.recyclerViewContent.setAdapter(placesAdapter);
        } else {
            if (accommodationAdapter == null) {
                accommodationAdapter = new AccommodationAdapter(requireContext(), new ArrayList<>());
                accommodationAdapter.setOnAccommodationClickListener(accommodation -> {
                    Intent intent = new Intent(requireContext(), AccommodationDetailActivity.class);
                    intent.putExtra("accommodationId", accommodation.getId());
                    startActivity(intent);
                });
            }
            binding.recyclerViewContent.setAdapter(accommodationAdapter);
        }

        updatePriorityHint();
    }

    private void setupPriorityDrag() {
        placePriorityTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                ItemTouchHelper.UP | ItemTouchHelper.DOWN, 0) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                if (!isPlacePriorityDragEnabled() || placesAdapter == null) {
                    return false;
                }

                dragReordered = true;
                placesAdapter.moveItem(
                        viewHolder.getBindingAdapterPosition(),
                        target.getBindingAdapterPosition()
                );
                return true;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                // no-op
            }

            @Override
            public boolean isLongPressDragEnabled() {
                return isPlacePriorityDragEnabled();
            }

            @Override
            public void clearView(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                super.clearView(recyclerView, viewHolder);
                if (dragReordered && placesAdapter != null && isPlacePriorityDragEnabled()) {
                    dragReordered = false;
                    placePriorityManager.savePlaceOrder(placesAdapter.getCurrentPlaces());
                    Toast.makeText(requireContext(), "Đã cập nhật thứ tự ưu tiên địa điểm", Toast.LENGTH_SHORT).show();
                }
            }
        });
        placePriorityTouchHelper.attachToRecyclerView(binding.recyclerViewContent);
    }

    private void setupSearchView() {
        binding.editTextSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim().toLowerCase(Locale.ROOT);
                filterContent();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        binding.btnCreatePlannerDraft.setOnClickListener(v -> createPlannerDraftFromPriority());
    }

    private void setupCategoryFilter() {
        binding.chipGroupCategories.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedCategory = "";
            } else {
                Chip selectedChip = group.findViewById(checkedIds.get(0));
                selectedCategory = selectedChip == null ? "" : selectedChip.getText().toString();
            }
            filterContent();
        });
    }

    private void updateCategoryChips() {
        binding.chipGroupCategories.removeAllViews();
        binding.chipGroupCategories.addView(createFilterChip("Tất cả", true));

        if (currentTab == 0) {
            String[] placeCategories = {"Thiên nhiên", "Văn hóa", "Biển đảo", "Thành phố"};
            for (String category : placeCategories) {
                binding.chipGroupCategories.addView(createFilterChip(category, false));
            }
        } else {
            String[] accommodationTypes = {"Khách sạn", "Resort", "Villa", "Hostel", "Căn hộ"};
            for (String type : accommodationTypes) {
                binding.chipGroupCategories.addView(createFilterChip(type, false));
            }
        }

        selectedCategory = "";
    }

    private Chip createFilterChip(String label, boolean checked) {
        Chip chip = new Chip(
                new ContextThemeWrapper(requireContext(), com.example.travelling.R.style.Widget_Travelling_FilterChip)
        );
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setChecked(checked);
        return chip;
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener(() -> binding.swipeRefresh.setRefreshing(false));
        binding.swipeRefresh.setColorSchemeResources(
                com.example.travelling.R.color.primary_blue,
                com.example.travelling.R.color.secondary_orange,
                com.example.travelling.R.color.accent_green
        );
    }

    private void observeData() {
        placeViewModel.getAllPlaces().observe(getViewLifecycleOwner(), places -> {
            binding.swipeRefresh.setRefreshing(false);
            if (places != null) {
                allPlaces = places;
                if (currentTab == 0) {
                    filterContent();
                }
            }
        });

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
            List<TouristPlace> filteredPlaces = allPlaces.stream()
                    .filter(place -> {
                        boolean matchesSearch = searchQuery.isEmpty()
                                || place.getName().toLowerCase(Locale.ROOT).contains(searchQuery)
                                || place.getLocation().toLowerCase(Locale.ROOT).contains(searchQuery)
                                || place.getDescription().toLowerCase(Locale.ROOT).contains(searchQuery);

                        boolean matchesCategory = selectedCategory.isEmpty()
                                || toFilterKey(selectedCategory).equals("tat ca")
                                || toFilterKey(place.getCategory()).equals(toFilterKey(selectedCategory));

                        return matchesSearch && matchesCategory;
                    })
                    .collect(Collectors.toList());

            filteredPlaces = placePriorityManager.sortPlaces(filteredPlaces);

            if (placesAdapter != null) {
                placesAdapter.setPriorityModeEnabled(true);
                placesAdapter.submitList(new ArrayList<>(filteredPlaces));
            }
            updatePriorityHint();
            showEmptyState(filteredPlaces.isEmpty());
            return;
        }

        List<Accommodation> filteredAccommodations = allAccommodations.stream()
                .filter(accommodation -> {
                    boolean matchesSearch = searchQuery.isEmpty()
                            || accommodation.getName().toLowerCase(Locale.ROOT).contains(searchQuery)
                            || accommodation.getAddress().toLowerCase(Locale.ROOT).contains(searchQuery)
                            || accommodation.getDescription().toLowerCase(Locale.ROOT).contains(searchQuery);

                    boolean matchesCategory = selectedCategory.isEmpty()
                            || toFilterKey(selectedCategory).equals("tat ca")
                            || toFilterKey(getTypeDisplayName(accommodation.getType())).equals(toFilterKey(selectedCategory));

                    return matchesSearch && matchesCategory;
                })
                .collect(Collectors.toList());

        if (accommodationAdapter != null) {
            accommodationAdapter.updateAccommodations(filteredAccommodations);
        }
        updatePriorityHint();
        showEmptyState(filteredAccommodations.isEmpty());
    }

    private boolean isPlacePriorityDragEnabled() {
        return currentTab == 0
                && searchQuery.isEmpty()
                && (selectedCategory.isEmpty() || "tat ca".equals(toFilterKey(selectedCategory)));
    }

    private void updatePriorityHint() {
        if (currentTab != 0) {
            binding.textPriorityHint.setVisibility(View.GONE);
            binding.btnCreatePlannerDraft.setVisibility(View.GONE);
            if (placesAdapter != null) {
                placesAdapter.setPriorityModeEnabled(false);
            }
            return;
        }

        if (placesAdapter != null) {
            placesAdapter.setPriorityModeEnabled(true);
        }

        binding.textPriorityHint.setVisibility(View.VISIBLE);
        if (isPlacePriorityDragEnabled()) {
            binding.textPriorityHint.setText("Giữ và kéo thẻ địa điểm để sắp xếp thứ tự ưu tiên chuyến đi của bạn.");
        } else {
            binding.textPriorityHint.setText("Bỏ từ khóa tìm kiếm và bộ lọc để kéo-thả sắp xếp thứ tự ưu tiên.");
        }
        binding.btnCreatePlannerDraft.setVisibility(
                placesAdapter != null && !placesAdapter.getCurrentPlaces().isEmpty() ? View.VISIBLE : View.GONE
        );
    }

    private void createPlannerDraftFromPriority() {
        if (placesAdapter == null || placesAdapter.getCurrentPlaces().isEmpty()) {
            Toast.makeText(requireContext(), "Chưa có địa điểm nào để tạo kế hoạch", Toast.LENGTH_SHORT).show();
            return;
        }

        priorityPlaceDraftManager.saveDraft(placesAdapter.getCurrentPlaces());
        Toast.makeText(requireContext(), "Đã chuyển danh sách ưu tiên sang Kế hoạch", Toast.LENGTH_SHORT).show();

        if (requireActivity() instanceof com.example.travelling.ui.main.HomeActivity) {
            ((com.example.travelling.ui.main.HomeActivity) requireActivity()).openPlannerTab();
        }
    }

    private String getTypeDisplayName(String type) {
        switch (type) {
            case "HOTEL":
            case "BOUTIQUE":
                return "Khách sạn";
            case "RESORT":
                return "Resort";
            case "VILLA":
                return "Villa";
            case "HOSTEL":
                return "Hostel";
            case "APARTMENT":
                return "Căn hộ";
            default:
                return type;
        }
    }

    private String toFilterKey(String rawValue) {
        if (rawValue == null) {
            return "";
        }

        String normalized = Normalizer.normalize(rawValue, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .replace('đ', 'd')
                .replace('Đ', 'D')
                .toLowerCase(Locale.ROOT)
                .trim();
        return normalized;
    }

    private void showEmptyState(boolean show) {
        if (show) {
            binding.recyclerViewContent.setVisibility(View.GONE);
            binding.textEmptyState.setVisibility(View.VISIBLE);
            binding.textEmptyState.setText(currentTab == 0
                    ? "Chưa có địa điểm phù hợp. Thử đổi bộ lọc hoặc từ khóa tìm kiếm."
                    : "Chưa có chỗ nghỉ phù hợp. Thử đổi bộ lọc hoặc từ khóa tìm kiếm.");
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
