package com.example.travelling.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.travelling.R;
import com.example.travelling.adapters.UserBookingAdapter;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.database.entity.AccommodationBooking;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.database.entity.Accommodation;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.utils.TicketPassPolicy;
import com.example.travelling.utils.Utils;
import com.example.travelling.viewmodels.BookingViewModel;
import com.example.travelling.viewmodels.AccommodationBookingViewModel;
import com.example.travelling.viewmodel.TouristPlaceViewModel;
import com.example.travelling.viewmodels.AccommodationViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class BookingsFragment extends Fragment implements UserBookingAdapter.OnBookingActionListener {
    private RecyclerView recyclerViewBookings;
    private UserBookingAdapter bookingAdapter;
    private BookingViewModel viewModel;
    private AccommodationBookingViewModel accommodationBookingViewModel;
    private TouristPlaceViewModel placeViewModel;
    private AccommodationViewModel accommodationViewModel;
    private SwipeRefreshLayout swipeRefresh;
    private TextView textEmptyState;
    private ChipGroup chipGroupStatus;
    private TabLayout tabLayout;
    private SessionManager sessionManager;

    private List<Booking> allTouristBookings = new ArrayList<>();
    private List<AccommodationBooking> allAccommodationBookings = new ArrayList<>();
    private String selectedStatus = "ALL";
    private int currentTab = 0; // 0 = Tourist Places, 1 = Accommodations

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bookings, container, false);

        initViews(view);
        setupSessionManager();
        setupViewModel();
        setupRecyclerView();
        setupTabLayout();
        setupChipGroup();
        setupSwipeRefresh();
        observeData();

        return view;
    }

    private void initViews(View view) {
        recyclerViewBookings = view.findViewById(R.id.recyclerViewBookings);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        textEmptyState = view.findViewById(R.id.textEmptyState);
        chipGroupStatus = view.findViewById(R.id.chipGroupStatus);
        tabLayout = view.findViewById(R.id.tabLayout);
    }

    private void setupSessionManager() {
        sessionManager = new SessionManager(requireContext());
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        accommodationBookingViewModel = new ViewModelProvider(this).get(AccommodationBookingViewModel.class);
        placeViewModel = new ViewModelProvider(this).get(TouristPlaceViewModel.class);
        accommodationViewModel = new ViewModelProvider(this).get(AccommodationViewModel.class);
    }

    private void setupRecyclerView() {
        bookingAdapter = new UserBookingAdapter(requireContext(), new ArrayList<>());
        bookingAdapter.setOnBookingActionListener(this);
        recyclerViewBookings.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewBookings.setAdapter(bookingAdapter);
    }

    private void setupTabLayout() {
        tabLayout.addTab(tabLayout.newTab().setText("Vé tham quan"));
        tabLayout.addTab(tabLayout.newTab().setText("Phòng nghỉ"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                filterBookings();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupChipGroup() {
        chipGroupStatus.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                selectedStatus = "ALL";
            } else {
                Chip selectedChip = group.findViewById(checkedIds.get(0));
                selectedStatus = selectedChip.getText().toString();
            }
            filterBookings();
        });
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener(this::refreshBookings);
        swipeRefresh.setColorSchemeResources(
                R.color.primary_blue,
                R.color.secondary_orange,
                R.color.accent_green
        );
    }

    private void observeData() {
        if (!sessionManager.isLoggedIn()) {
            showEmptyState(true);
            return;
        }

        // Observe tourist place bookings
        viewModel.getUserBookings(sessionManager.getUserId()).observe(getViewLifecycleOwner(), bookings -> {
            swipeRefresh.setRefreshing(false);
            if (bookings != null) {
                allTouristBookings = bookings;
            } else {
                allTouristBookings.clear();
            }
            filterBookings();
        });

        // Observe accommodation bookings
        accommodationBookingViewModel.getUserAccommodationBookings(sessionManager.getUserId()).observe(getViewLifecycleOwner(), bookings -> {
            swipeRefresh.setRefreshing(false);
            if (bookings != null) {
                allAccommodationBookings = bookings;
            } else {
                allAccommodationBookings.clear();
            }
            filterBookings();
        });
    }

    private void refreshBookings() {
        if (!sessionManager.isLoggedIn()) {
            swipeRefresh.setRefreshing(false);
            showEmptyState(true);
        }
    }

    private void filterBookings() {
        if (currentTab == 0) {
            // Tourist place bookings
            List<Booking> filteredBookings = allTouristBookings;

            if (!"ALL".equals(selectedStatus)) {
                filteredBookings = allTouristBookings.stream()
                        .filter(booking -> {
                            String status = booking.getStatus();
                            switch (selectedStatus) {
                                case "Chờ xác nhận":
                                    return "PENDING".equals(status);
                                case "Đã xác nhận":
                                    return "CONFIRMED".equals(status);
                                case "Đã hoàn thành":
                                    return "COMPLETED".equals(status);
                                case "Đã hủy":
                                    return "CANCELLED".equals(status);
                                default:
                                    return true;
                            }
                        })
                        .collect(Collectors.toList());
            }

            bookingAdapter.updateTouristBookings(filteredBookings);
            showEmptyState(filteredBookings.isEmpty());
        } else {
            // Accommodation bookings
            List<AccommodationBooking> filteredBookings = allAccommodationBookings;

            if (!"ALL".equals(selectedStatus)) {
                filteredBookings = allAccommodationBookings.stream()
                        .filter(booking -> {
                            String status = booking.getStatus();
                            switch (selectedStatus) {
                                case "Chờ xác nhận":
                                    return "PENDING".equals(status);
                                case "Đã xác nhận":
                                    return "CONFIRMED".equals(status);
                                case "Đã hoàn thành":
                                    return "COMPLETED".equals(status);
                                case "Đã hủy":
                                    return "CANCELLED".equals(status);
                                default:
                                    return true;
                            }
                        })
                        .collect(Collectors.toList());
            }

            bookingAdapter.updateAccommodationBookings(filteredBookings);
            showEmptyState(filteredBookings.isEmpty());
        }
    }

    private void showEmptyState(boolean show) {
        if (show) {
            recyclerViewBookings.setVisibility(View.GONE);
            textEmptyState.setVisibility(View.VISIBLE);
            if (currentTab == 0) {
                textEmptyState.setText("Chưa có booking vé tham quan nào");
            } else {
                textEmptyState.setText("Chưa có booking phòng nghỉ nào");
            }
        } else {
            recyclerViewBookings.setVisibility(View.VISIBLE);
            textEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onViewBookingDetails(Booking booking) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        StringBuilder message = new StringBuilder();
        message.append("Mã booking: #").append(booking.getId()).append("\n\n");
        message.append("Khách hàng: ").append(booking.getCustomerName()).append("\n");
        message.append("Điện thoại: ").append(booking.getCustomerPhone()).append("\n");
        message.append("Email: ").append(booking.getCustomerEmail()).append("\n\n");
        message.append("Địa điểm: ID #").append(booking.getPlaceId()).append("\n");
        message.append("Số người: ").append(booking.getNumberOfPeople()).append("\n\n");
        message.append("Ngày đặt: ").append(dateFormat.format(new Date(booking.getBookingDate()))).append("\n");
        message.append("Ngày thăm: ").append(dateFormat.format(new Date(booking.getVisitDate()))).append("\n\n");
        message.append("Tổng tiền: ").append(currencyFormat.format(booking.getTotalPrice())).append("\n");
        message.append("Trạng thái: ").append(getStatusText(booking.getStatus())).append("\n");

        if (booking.getNotes() != null && !booking.getNotes().isEmpty()) {
            message.append("\nGhi chú: ").append(booking.getNotes());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chi tiết đặt vé")
                .setMessage(message.toString())
                .setPositiveButton("Đóng", null)
                .show();
    }

    public void onViewAccommodationBookingDetails(AccommodationBooking booking) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

        StringBuilder message = new StringBuilder();
        message.append("Mã booking: #").append(booking.getId()).append("\n\n");
        message.append("Khách hàng: ").append(booking.getCustomerName()).append("\n");
        message.append("Điện thoại: ").append(booking.getCustomerPhone()).append("\n");
        message.append("Email: ").append(booking.getCustomerEmail()).append("\n\n");
        message.append("Chỗ nghỉ: ID #").append(booking.getAccommodationId()).append("\n");
        message.append("Số khách: ").append(booking.getNumberOfGuests()).append("\n");
        message.append("Số đêm: ").append(booking.getNumberOfNights()).append("\n\n");
        message.append("Ngày đặt: ").append(dateFormat.format(new Date(booking.getBookingDate()))).append("\n");
        message.append("Ngày nhận phòng: ").append(dateFormat.format(new Date(booking.getCheckInDate()))).append("\n");
        message.append("Ngày trả phòng: ").append(dateFormat.format(new Date(booking.getCheckOutDate()))).append("\n\n");
        message.append("Tổng tiền: ").append(currencyFormat.format(booking.getTotalPrice())).append("\n");
        message.append("Trạng thái: ").append(getStatusText(booking.getStatus())).append("\n");

        if (booking.getNotes() != null && !booking.getNotes().isEmpty()) {
            message.append("\nGhi chú: ").append(booking.getNotes());
        }

        if (booking.getSpecialRequests() != null && !booking.getSpecialRequests().isEmpty()) {
            message.append("\nYêu cầu đặc biệt: ").append(booking.getSpecialRequests());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chi tiết đặt phòng")
                .setMessage(message.toString())
                .setPositiveButton("Đóng", null)
                .show();
    }

    private String getStatusText(String status) {
        switch (status) {
            case "PENDING":
                return "Chờ xác nhận";
            case "CONFIRMED":
                return "Đã xác nhận";
            case "COMPLETED":
                return "Đã hoàn thành";
            case "CANCELLED":
                return "Đã hủy";
            default:
                return status;
        }
    }

    @Override
    public void onEditBooking(Booking booking) {
        if (!"PENDING".equals(booking.getStatus())) {
            Toast.makeText(requireContext(), "Chỉ có thể chỉnh sửa booking khi đang chờ xác nhận. " +
                    "Booking đã " + getStatusText(booking.getStatus()).toLowerCase() +
                    " không thể chỉnh sửa.", Toast.LENGTH_LONG).show();
            return;
        }
        showEditBookingDialog(booking);
    }

    public void onEditAccommodationBooking(AccommodationBooking booking) {
        if (!"PENDING".equals(booking.getStatus())) {
            Toast.makeText(requireContext(), "Chỉ có thể chỉnh sửa booking khi đang chờ xác nhận. " +
                    "Booking đã " + getStatusText(booking.getStatus()).toLowerCase() +
                    " không thể chỉnh sửa.", Toast.LENGTH_LONG).show();
            return;
        }
        showEditAccommodationBookingDialog(booking);
    }

    private void showEditBookingDialog(Booking booking) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_booking, null, false);

        com.google.android.material.textfield.TextInputEditText editNumberOfPeople =
                dialogView.findViewById(R.id.editNumberOfPeople);
        com.google.android.material.textfield.TextInputEditText editVisitDate =
                dialogView.findViewById(R.id.editVisitDate);
        com.google.android.material.textfield.TextInputEditText editNotes =
                dialogView.findViewById(R.id.editNotes);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        editNumberOfPeople.setText(String.valueOf(booking.getNumberOfPeople()));
        editVisitDate.setText(dateFormat.format(new Date(booking.getVisitDate())));
        editNotes.setText(booking.getNotes());

        editVisitDate.setOnClickListener(v -> {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.setTimeInMillis(booking.getVisitDate());

            new android.app.DatePickerDialog(requireContext(),
                    (view, year, month, dayOfMonth) -> {
                        calendar.set(year, month, dayOfMonth);
                        editVisitDate.setText(dateFormat.format(calendar.getTime()));
                    },
                    calendar.get(java.util.Calendar.YEAR),
                    calendar.get(java.util.Calendar.MONTH),
                    calendar.get(java.util.Calendar.DAY_OF_MONTH)
            ).show();
        });

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chỉnh sửa đặt vé")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    try {
                        int numberOfPeople = Integer.parseInt(editNumberOfPeople.getText().toString());
                        String visitDateStr = editVisitDate.getText().toString();
                        String notes = editNotes.getText().toString();

                        if (numberOfPeople <= 0) {
                            Toast.makeText(requireContext(), "Số người phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        java.util.Date visitDate = dateFormat.parse(visitDateStr);

                        placeViewModel.getPlaceById(booking.getPlaceId()).observe(getViewLifecycleOwner(), place -> {
                            if (place != null) {
                                booking.setNumberOfPeople(numberOfPeople);
                                booking.setVisitDate(visitDate.getTime());
                                booking.setNotes(notes);
                                booking.setTotalPrice(place.getPrice() * numberOfPeople);

                                viewModel.updateBooking(booking, new BookingViewModel.OnBookingUpdatedListener() {
                                    @Override
                                    public void onSuccess() {
                                        requireActivity().runOnUiThread(() -> {
                                            Toast.makeText(requireContext(), "Cập nhật booking thành công", Toast.LENGTH_SHORT).show();
                                        });
                                    }

                                    @Override
                                    public void onError(String error) {
                                        requireActivity().runOnUiThread(() -> {
                                            Toast.makeText(requireContext(), "Lỗi: " + error, Toast.LENGTH_LONG).show();
                                        });
                                    }
                                });
                            }
                        });

                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showEditAccommodationBookingDialog(AccommodationBooking booking) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_accommodation_booking, null, false);

        com.google.android.material.textfield.TextInputEditText editNumberOfGuests =
                dialogView.findViewById(R.id.editNumberOfGuests);
        com.google.android.material.textfield.TextInputEditText editCheckInDate =
                dialogView.findViewById(R.id.editCheckInDate);
        com.google.android.material.textfield.TextInputEditText editCheckOutDate =
                dialogView.findViewById(R.id.editCheckOutDate);
        com.google.android.material.textfield.TextInputEditText editNotes =
                dialogView.findViewById(R.id.editNotes);
        com.google.android.material.textfield.TextInputEditText editSpecialRequests =
                dialogView.findViewById(R.id.editSpecialRequests);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        editNumberOfGuests.setText(String.valueOf(booking.getNumberOfGuests()));
        editCheckInDate.setText(dateFormat.format(new Date(booking.getCheckInDate())));
        editCheckOutDate.setText(dateFormat.format(new Date(booking.getCheckOutDate())));
        editNotes.setText(booking.getNotes());
        editSpecialRequests.setText(booking.getSpecialRequests());

        editCheckInDate.setOnClickListener(v -> showDatePicker(editCheckInDate, dateFormat));
        editCheckOutDate.setOnClickListener(v -> showDatePicker(editCheckOutDate, dateFormat));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chỉnh sửa đặt phòng")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    try {
                        int numberOfGuests = Integer.parseInt(editNumberOfGuests.getText().toString());
                        String checkInDateStr = editCheckInDate.getText().toString();
                        String checkOutDateStr = editCheckOutDate.getText().toString();
                        String notes = editNotes.getText().toString();
                        String specialRequests = editSpecialRequests.getText().toString();

                        if (numberOfGuests <= 0) {
                            Toast.makeText(requireContext(), "Số khách phải lớn hơn 0", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        java.util.Date checkInDate = dateFormat.parse(checkInDateStr);
                        java.util.Date checkOutDate = dateFormat.parse(checkOutDateStr);

                        if (checkOutDate.getTime() <= checkInDate.getTime()) {
                            Toast.makeText(requireContext(), "Ngày trả phòng phải sau ngày nhận phòng", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        accommodationViewModel.getAccommodationById(booking.getAccommodationId()).observe(getViewLifecycleOwner(), accommodation -> {
                            if (accommodation != null) {
                                long diffInMillis = checkOutDate.getTime() - checkInDate.getTime();
                                int numberOfNights = (int) (diffInMillis / (1000 * 60 * 60 * 24));

                                booking.setNumberOfGuests(numberOfGuests);
                                booking.setCheckInDate(checkInDate.getTime());
                                booking.setCheckOutDate(checkOutDate.getTime());
                                booking.setNumberOfNights(numberOfNights);
                                booking.setNotes(notes);
                                booking.setSpecialRequests(specialRequests);
                                booking.setTotalPrice(accommodation.getPricePerNight() * numberOfNights);

                                accommodationBookingViewModel.updateAccommodationBooking(booking, new AccommodationBookingViewModel.OnBookingUpdatedListener() {
                                    @Override
                                    public void onSuccess() {
                                        requireActivity().runOnUiThread(() -> {
                                            Toast.makeText(requireContext(), "Cập nhật booking thành công", Toast.LENGTH_SHORT).show();
                                        });
                                    }

                                    @Override
                                    public void onError(String error) {
                                        requireActivity().runOnUiThread(() -> {
                                            Toast.makeText(requireContext(), "Lỗi: " + error, Toast.LENGTH_LONG).show();
                                        });
                                    }
                                });
                            }
                        });

                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showDatePicker(com.google.android.material.textfield.TextInputEditText editText, SimpleDateFormat dateFormat) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();

        new android.app.DatePickerDialog(requireContext(),
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    editText.setText(dateFormat.format(calendar.getTime()));
                },
                calendar.get(java.util.Calendar.YEAR),
                calendar.get(java.util.Calendar.MONTH),
                calendar.get(java.util.Calendar.DAY_OF_MONTH)
        ).show();
    }

    @Override
    public void onCancelBooking(Booking booking) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xác nhận hủy booking")
                .setMessage("Bạn có chắc chắn muốn hủy booking này?")
                .setPositiveButton("Hủy booking", (dialog, which) -> {
                    viewModel.cancelBooking(booking.getId(), new BookingViewModel.OnBookingCancelledListener() {
                        @Override
                        public void onSuccess() {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Đã hủy booking thành công", Toast.LENGTH_SHORT).show();
                            });
                        }

                        @Override
                        public void onError(String error) {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Lỗi: " + error, Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Không", null)
                .show();
    }

    public void onCancelAccommodationBooking(AccommodationBooking booking) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xác nhận hủy booking")
                .setMessage("Bạn có chắc chắn muốn hủy booking phòng nghỉ này?")
                .setPositiveButton("Hủy booking", (dialog, which) -> {
                    accommodationBookingViewModel.cancelAccommodationBooking(booking.getId(), new AccommodationBookingViewModel.OnBookingCancelledListener() {
                        @Override
                        public void onSuccess() {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Đã hủy booking thành công", Toast.LENGTH_SHORT).show();
                            });
                        }

                        @Override
                        public void onError(String error) {
                            requireActivity().runOnUiThread(() -> {
                                Toast.makeText(requireContext(), "Lỗi: " + error, Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                })
                .setNegativeButton("Không", null)
                .show();
    }

    @Override
    public void onPassBooking(Booking booking) {
        if (!"CONFIRMED".equals(booking.getStatus())) {
            Toast.makeText(requireContext(), "Chỉ vé đã xác nhận mới được pass.", Toast.LENGTH_LONG).show();
            return;
        }

        if (!TicketPassPolicy.isEligibleForPass(booking)) {
            Toast.makeText(
                    requireContext(),
                    "Chỉ vé còn tối đa " + TicketPassPolicy.PASS_WINDOW_DAYS + " ngày mới được pass.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        double passPrice = TicketPassPolicy.calculatePassPrice(booking);

        String msg = "Vé đủ điều kiện pass.\n"
                + "Giá pass = 70% giá gốc.\n"
                + "Giá pass: " + Utils.formatPrice(passPrice);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Pass vé")
                .setMessage(msg)
                .setPositiveButton("Đăng pass", (dialog, which) -> {
                    // TODO: nối TicketPassViewModel.createListing(...) nếu bạn đã copy module pass market
                    Toast.makeText(requireContext(), "Sẵn sàng đăng pass (chưa nối repository)", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Đóng", null)
                .show();
    }
}