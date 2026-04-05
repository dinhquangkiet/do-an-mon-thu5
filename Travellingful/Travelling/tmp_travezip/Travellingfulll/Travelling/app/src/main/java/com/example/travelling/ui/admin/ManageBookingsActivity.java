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
            getSupportActionBar().setTitle("Quản lý đặt chỗ");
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

        // Check first chip by default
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
        // ViewModel will automatically trigger the observer
    }

    private void filterBookings() {
        List<Booking> filteredBookings = allBookings.stream()
                .filter(booking -> matchesSearch(booking))
                .filter(booking -> matchesFilter(booking))
                .collect(Collectors.toList());

        adapter.updateBookings(filteredBookings);
        updateEmptyState(filteredBookings.isEmpty());
    }

    private boolean matchesSearch(Booking booking) {
        if (currentSearchQuery.isEmpty()) return true;
        
        String query = currentSearchQuery.toLowerCase();
        return booking.getCustomerName().toLowerCase().contains(query) ||
               booking.getCustomerEmail().toLowerCase().contains(query) ||
               (booking.getCustomerPhone() != null && booking.getCustomerPhone().contains(query));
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
        if (isEmpty) {
            recyclerView.setVisibility(View.GONE);
            emptyTextView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyTextView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onUpdateBookingStatus(Booking booking, String newStatus) {
        String message = "Chuyển trạng thái booking từ " + booking.getStatus() + " thành " + newStatus + "?";
        
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xác nhận")
                .setMessage(message)
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    if ("CONFIRMED".equals(newStatus)) {
                        TicketQrUtils.ensureTicketCode(booking);
                    }
                    booking.setStatus(newStatus);
                    bookingViewModel.updateBooking(booking, new BookingViewModel.OnBookingUpdatedListener() {
                        @Override
                        public void onSuccess() {
                            runOnUiThread(() -> {
                                Toast.makeText(ManageBookingsActivity.this, "Đã cập nhật trạng thái booking", Toast.LENGTH_SHORT).show();
                                sendStatusEmail(booking);
                            });
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                Toast.makeText(ManageBookingsActivity.this, "Lỗi: " + error, Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Hủy", null)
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
                    public void onSuccess() { /* no-op */ }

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
            case "CONFIRMED":
                statusVi = "Đã xác nhận";
                break;
            case "CANCELLED":
                statusVi = "Đã hủy";
                break;
            default:
                statusVi = booking.getStatus();
        }

        String subject = "Cập nhật trạng thái booking #" + booking.getId() + " - " + statusVi;
        String body = "Chào " + booking.getCustomerName() + ",\n\n"
                + "Đơn đặt tour của bạn đã được cập nhật trạng thái: " + statusVi + ".\n"
                + "Tour: " + booking.getPlaceId() + "\n"
                + "Ngày đi: " + Utils.formatDate(booking.getVisitDate()) + "\n"
                + "Số người: " + booking.getNumberOfPeople() + "\n"
                + "Tổng tiền: " + Utils.formatPrice(booking.getTotalPrice()) + "\n\n"
                + "Cảm ơn bạn đã sử dụng Travel App.";

        EmailHelper.sendEmail(booking.getCustomerEmail(), subject, body, new EmailHelper.Callback() {
            @Override
            public void onSuccess() { /* no-op */ }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> Toast.makeText(ManageBookingsActivity.this,
                        "Không gửi được email cập nhật: " + message, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public void onDeleteBooking(Booking booking) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa booking này?\nHành động này không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    bookingViewModel.deleteBooking(booking);
                    Toast.makeText(this, "Đã xóa booking thành công", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
