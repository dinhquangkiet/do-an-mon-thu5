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
import com.example.travelling.adapters.AdminBookingAdapter;
import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.utils.EmailHelper;
import com.example.travelling.utils.TicketQrEmailHelper;
import com.example.travelling.utils.TicketQrUtils;
import com.example.travelling.utils.Utils;
import com.example.travelling.viewmodels.BookingViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ManageBookingsActivity extends AppCompatActivity implements AdminBookingAdapter.OnBookingActionListener {
    private MaterialToolbar toolbar;
    private EditText searchEditText;
    private ChipGroup filterChipGroup;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private TextView emptyTextView;

    private BookingViewModel bookingViewModel;
    private AdminBookingAdapter adapter;
    private List<Booking> allBookings = new ArrayList<>();
    private String currentFilter = "all";
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_bookings);

        initViews();
        setupToolbar();
        setupSearch();
        setupFilter();
        setupRecyclerView();
        setupSwipeRefresh();
        setupViewModel();

        loadBookings();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        searchEditText = findViewById(R.id.searchEditText);
        filterChipGroup = findViewById(R.id.filterChipGroup);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        recyclerView = findViewById(R.id.recyclerViewBookings);
        emptyTextView = findViewById(R.id.emptyTextView);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Quan ly dat cho");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().trim();
                filterBookings();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilter() {
        currentFilter = "all";
        filterChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int chipId = checkedIds.get(0);
                if (chipId == R.id.chipPending) {
                    currentFilter = "pending";
                } else if (chipId == R.id.chipConfirmed) {
                    currentFilter = "confirmed";
                } else if (chipId == R.id.chipCancelled) {
                    currentFilter = "cancelled";
                } else {
                    currentFilter = "all";
                }
                filterBookings();
            }
        });

        if (filterChipGroup.getChildCount() > 0) {
            ((Chip) filterChipGroup.getChildAt(0)).setChecked(true);
        }
    }

    private void setupRecyclerView() {
        adapter = new AdminBookingAdapter(this, new ArrayList<>());
        adapter.setOnBookingActionListener(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::loadBookings);
        swipeRefreshLayout.setColorSchemeResources(
                R.color.primary,
                R.color.primary_variant,
                R.color.secondary
        );
    }

    private void setupViewModel() {
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);

        bookingViewModel.getAllBookings().observe(this, bookings -> {
            swipeRefreshLayout.setRefreshing(false);
            if (bookings != null) {
                allBookings = bookings;
                filterBookings();
            }
        });
    }

    private void loadBookings() {
        swipeRefreshLayout.setRefreshing(true);
    }

    private void filterBookings() {
        List<Booking> filteredBookings = allBookings.stream()
                .filter(this::matchesSearch)
                .filter(this::matchesFilter)
                .collect(Collectors.toList());

        adapter.updateBookings(filteredBookings);
        updateEmptyState(filteredBookings.isEmpty());
    }

    private boolean matchesSearch(Booking booking) {
        if (currentSearchQuery.isEmpty()) {
            return true;
        }

        String query = currentSearchQuery.toLowerCase();
        return booking.getCustomerName().toLowerCase().contains(query)
                || booking.getCustomerEmail().toLowerCase().contains(query)
                || (booking.getCustomerPhone() != null && booking.getCustomerPhone().contains(query));
    }

    private boolean matchesFilter(Booking booking) {
        switch (currentFilter) {
            case "pending":
                return "PENDING".equals(booking.getStatus());
            case "confirmed":
                return "CONFIRMED".equals(booking.getStatus());
            case "cancelled":
                return "CANCELLED".equals(booking.getStatus());
            case "all":
            default:
                return true;
        }
    }

    private void updateEmptyState(boolean isEmpty) {
        recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        emptyTextView.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onUpdateBookingStatus(Booking booking, String newStatus) {
        String message = "Chuyen trang thai booking tu " + booking.getStatus() + " thanh " + newStatus + "?";

        new MaterialAlertDialogBuilder(this)
                .setTitle("Xac nhan")
                .setMessage(message)
                .setPositiveButton("Xac nhan", (dialog, which) -> {
                    if ("CONFIRMED".equals(newStatus)) {
                        TicketQrUtils.ensureTicketCode(booking);
                    }
                    booking.setStatus(newStatus);
                    bookingViewModel.updateBooking(booking, new BookingViewModel.OnBookingUpdatedListener() {
                        @Override
                        public void onSuccess() {
                            runOnUiThread(() -> {
                                Toast.makeText(ManageBookingsActivity.this, "Da cap nhat trang thai booking", Toast.LENGTH_SHORT).show();
                                sendStatusEmail(booking);
                            });
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() ->
                                    Toast.makeText(ManageBookingsActivity.this, "Loi: " + error, Toast.LENGTH_LONG).show());
                        }
                    });
                })
                .setNegativeButton("Huy", null)
                .show();
    }

    private void sendStatusEmail(Booking booking) {
        if ("CONFIRMED".equals(booking.getStatus())) {
            TravelDatabase.databaseWriteExecutor.execute(() -> {
                TouristPlace place = TravelDatabase.getDatabase(getApplicationContext())
                        .touristPlaceDao()
                        .getPlaceByIdNow(booking.getPlaceId());
                String placeName = place != null ? place.getName() : "Dia diem #" + booking.getPlaceId();
                TicketQrEmailHelper.sendTicketEmail(booking, placeName, new EmailHelper.Callback() {
                    @Override
                    public void onSuccess() {}

                    @Override
                    public void onError(String message) {
                        runOnUiThread(() -> Toast.makeText(
                                ManageBookingsActivity.this,
                                "Khong gui duoc ve QR: " + message,
                                Toast.LENGTH_SHORT
                        ).show());
                    }
                });
            });
            return;
        }

        String statusVi;
        switch (booking.getStatus()) {
            case "CANCELLED":
                statusVi = "Da huy";
                break;
            default:
                statusVi = booking.getStatus();
        }

        String subject = "Cap nhat trang thai booking #" + booking.getId() + " - " + statusVi;
        String body = "Chao " + booking.getCustomerName() + ",\n\n"
                + "Don dat tour cua ban da duoc cap nhat trang thai: " + statusVi + ".\n"
                + "Tour: " + booking.getPlaceId() + "\n"
                + "Ngay di: " + Utils.formatDate(booking.getVisitDate()) + "\n"
                + "So nguoi: " + booking.getNumberOfPeople() + "\n"
                + "Tong tien: " + Utils.formatPrice(booking.getTotalPrice()) + "\n\n"
                + "Cam on ban da su dung Travel App.";

        EmailHelper.sendEmail(booking.getCustomerEmail(), subject, body, new EmailHelper.Callback() {
            @Override
            public void onSuccess() {}

            @Override
            public void onError(String message) {
                runOnUiThread(() -> Toast.makeText(ManageBookingsActivity.this,
                        "Khong gui duoc email cap nhat: " + message, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public void onDeleteBooking(Booking booking) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xac nhan xoa")
                .setMessage("Ban co chac chan muon xoa booking nay?\nHanh dong nay khong the hoan tac.")
                .setPositiveButton("Xoa", (dialog, which) -> {
                    bookingViewModel.deleteBooking(booking);
                    Toast.makeText(this, "Da xoa booking thanh cong", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Huy", null)
                .show();
    }
}
