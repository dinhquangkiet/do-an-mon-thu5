package com.example.travelling.ui.admin;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.travelling.R;
import com.example.travelling.databinding.ActivityManageAccommodationBookingsBinding;
import com.example.travelling.database.entity.AccommodationBooking;
import com.example.travelling.ui.adapters.AdminAccommodationBookingAdapter;
import com.example.travelling.utils.EmailHelper;
import com.example.travelling.viewmodels.AccommodationBookingViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class ManageAccommodationBookingsActivity extends AppCompatActivity implements AdminAccommodationBookingAdapter.OnBookingActionListener {

    private ActivityManageAccommodationBookingsBinding binding;
    private AccommodationBookingViewModel bookingViewModel;
    private AdminAccommodationBookingAdapter adapter;
    private List<AccommodationBooking> allBookings = new ArrayList<>();
    private String currentFilter = "all";
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageAccommodationBookingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        initViews();
        setupViewModel();
        loadBookings();
    }

    private void initViews() {
        // Setup toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Quản lý đặt phòng");
        }
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Setup RecyclerView FIRST before setting up listeners
        adapter = new AdminAccommodationBookingAdapter(this, new ArrayList<>(), this);
        binding.recyclerViewBookings.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewBookings.setAdapter(adapter);

        // Setup search
        binding.searchEditText.addTextChangedListener(new TextWatcher() {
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

        // Setup filter chips
        binding.filterChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip selectedChip = findViewById(checkedIds.get(0));
                String filter = selectedChip.getText().toString().toLowerCase();

                switch (filter) {
                    case "tất cả":
                        currentFilter = "all";
                        break;
                    case "chờ xử lý":
                        currentFilter = "pending";
                        break;
                    case "đã xác nhận":
                        currentFilter = "confirmed";
                        break;
                    case "đã hủy":
                        currentFilter = "cancelled";
                        break;
                    default:
                        currentFilter = "all";
                }
                filterBookings();
            }
        });

        // Check first chip by default AFTER setting up the adapter
        if (binding.filterChipGroup.getChildCount() > 0) {
            ((Chip) binding.filterChipGroup.getChildAt(0)).setChecked(true);
        }

        // Setup SwipeRefresh
        binding.swipeRefreshLayout.setOnRefreshListener(this::loadBookings);
        binding.swipeRefreshLayout.setColorSchemeResources(
                R.color.primary,
                R.color.primary_variant,
                R.color.secondary
        );
    }

    private void setupViewModel() {
        bookingViewModel = new ViewModelProvider(this).get(AccommodationBookingViewModel.class);

        bookingViewModel.getAllAccommodationBookings().observe(this, bookings -> {
            binding.swipeRefreshLayout.setRefreshing(false);
            if (bookings != null) {
                allBookings = bookings;
                filterBookings();
            }
        });
    }

    private void loadBookings() {
        binding.swipeRefreshLayout.setRefreshing(true);
        // The observer will handle the data when it arrives
    }

    private void filterBookings() {
        // Add null check for adapter
        if (adapter == null) {
            return;
        }

        List<AccommodationBooking> filteredBookings = allBookings.stream()
                .filter(booking -> {
                    // Filter by status
                    boolean statusMatch = currentFilter.equals("all") ||
                            booking.getStatus().toLowerCase().equals(currentFilter);

                    // Filter by search query
                    boolean searchMatch = currentSearchQuery.isEmpty() ||
                            booking.getCustomerName().toLowerCase().contains(currentSearchQuery.toLowerCase()) ||
                            booking.getCustomerEmail().toLowerCase().contains(currentSearchQuery.toLowerCase());

                    return statusMatch && searchMatch;
                })
                .collect(Collectors.toList());

        adapter.updateBookings(filteredBookings);

        // Show/hide empty view
        if (filteredBookings.isEmpty()) {
            binding.recyclerViewBookings.setVisibility(View.GONE);
            binding.emptyTextView.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerViewBookings.setVisibility(View.VISIBLE);
            binding.emptyTextView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onConfirmBooking(AccommodationBooking booking) {
        showConfirmDialog("Xác nhận đặt phòng",
                "Bạn có chắc chắn muốn xác nhận đặt phòng này?",
                () -> updateBookingStatus(booking, "confirmed"));
    }

    @Override
    public void onCancelBooking(AccommodationBooking booking) {
        showConfirmDialog("Hủy đặt phòng",
                "Bạn có chắc chắn muốn hủy đặt phòng này?",
                () -> updateBookingStatus(booking, "cancelled"));
    }

    @Override
    public void onViewBookingDetails(AccommodationBooking booking) {
        showBookingDetailsDialog(booking);
    }

    private void showConfirmDialog(String title, String message, Runnable onConfirm) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Xác nhận", (dialog, which) -> onConfirm.run())
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void updateBookingStatus(AccommodationBooking booking, String newStatus) {
        booking.setStatus(newStatus);
        bookingViewModel.updateAccommodationBooking(booking, new AccommodationBookingViewModel.OnBookingUpdatedListener() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    Toast.makeText(ManageAccommodationBookingsActivity.this,
                            "Cập nhật trạng thái thành công", Toast.LENGTH_SHORT).show();
                    filterBookings(); // Refresh the list
                    sendStatusEmail(booking);
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() ->
                    Toast.makeText(ManageAccommodationBookingsActivity.this,
                            "Lỗi: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void sendStatusEmail(AccommodationBooking booking) {
        String statusVi;
        switch (booking.getStatus()) {
            case "confirmed":
                statusVi = "Đã xác nhận";
                break;
            case "cancelled":
                statusVi = "Đã hủy";
                break;
            case "completed":
                statusVi = "Hoàn thành";
                break;
            default:
                statusVi = booking.getStatus();
        }

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        String subject = "Cập nhật đặt phòng #" + booking.getId() + " - " + statusVi;
        String body = "Chào " + booking.getCustomerName() + ",\n\n"
                + "Trạng thái đặt phòng của bạn đã được cập nhật: " + statusVi + ".\n"
                + "Nhận phòng: " + dateFormat.format(new Date(booking.getCheckInDate())) + "\n"
                + "Trả phòng: " + dateFormat.format(new Date(booking.getCheckOutDate())) + "\n"
                + "Số khách: " + booking.getNumberOfGuests() + "\n"
                + "Tổng tiền: " + currencyFormat.format(booking.getTotalPrice()) + "\n\n"
                + "Cảm ơn bạn đã sử dụng Travel App.";

        EmailHelper.sendEmail(booking.getCustomerEmail(), subject, body, new EmailHelper.Callback() {
            @Override
            public void onSuccess() { }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> Toast.makeText(ManageAccommodationBookingsActivity.this,
                        "Không gửi được email cập nhật: " + message, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void showBookingDetailsDialog(AccommodationBooking booking) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        long diffInMillis = booking.getCheckOutDate() - booking.getCheckInDate();
        int numberOfNights = (int) (diffInMillis / (1000 * 60 * 60 * 24));

        String details = "Thông tin chi tiết đặt phòng:\n\n" +
                "Khách hàng: " + booking.getCustomerName() + "\n" +
                "Email: " + booking.getCustomerEmail() + "\n" +
                "Số điện thoại: " + booking.getCustomerPhone() + "\n" +
                "Số khách: " + booking.getNumberOfGuests() + "\n" +
                "Nhận phòng: " + dateFormat.format(new Date(booking.getCheckInDate())) + "\n" +
                "Trả phòng: " + dateFormat.format(new Date(booking.getCheckOutDate())) + "\n" +
                "Số đêm: " + numberOfNights + "\n" +
                "Tổng tiền: " + currencyFormat.format(booking.getTotalPrice()) + "\n" +
                "Trạng thái: " + getStatusDisplayName(booking.getStatus()) + "\n";

        if (booking.getNotes() != null && !booking.getNotes().trim().isEmpty()) {
            details += "Ghi chú: " + booking.getNotes() + "\n";
        }

        if (booking.getSpecialRequests() != null && !booking.getSpecialRequests().trim().isEmpty()) {
            details += "Yêu cầu đặc biệt: " + booking.getSpecialRequests();
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Chi tiết đặt phòng #" + booking.getId())
                .setMessage(details)
                .setPositiveButton("Đóng", null)
                .show();
    }

    private String getStatusDisplayName(String status) {
        switch (status.toLowerCase()) {
            case "pending": return "Chờ xử lý";
            case "confirmed": return "Đã xác nhận";
            case "cancelled": return "Đã hủy";
            case "completed": return "Hoàn thành";
            default: return status;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
