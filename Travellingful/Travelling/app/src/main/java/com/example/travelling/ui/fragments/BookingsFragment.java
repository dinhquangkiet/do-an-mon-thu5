package com.example.travelling.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.travelling.R;
import com.example.travelling.adapters.TicketPassListingAdapter;
import com.example.travelling.adapters.UserBookingAdapter;
import com.example.travelling.database.entity.AccommodationBooking;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.database.entity.TicketPassListing;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.database.entity.User;
import com.example.travelling.utils.BookingPaymentPolicy;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.utils.TicketPassPolicy;
import com.example.travelling.utils.TicketQrUtils;
import com.example.travelling.utils.Utils;
import com.example.travelling.viewmodel.TouristPlaceViewModel;
import com.example.travelling.viewmodels.AccommodationBookingViewModel;
import com.example.travelling.viewmodels.AccommodationViewModel;
import com.example.travelling.viewmodels.BookingViewModel;
import com.example.travelling.viewmodels.TicketPassViewModel;
import com.example.travelling.viewmodels.UserViewModel;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class BookingsFragment extends Fragment
        implements UserBookingAdapter.OnBookingActionListener,
        TicketPassListingAdapter.OnTicketPassActionListener {

    private static final int TAB_TOURIST = 0;
    private static final int TAB_ACCOMMODATION = 1;
    private static final int TAB_PASS_MARKET = 2;

    private static final int FILTER_ALL = 0;
    private static final int FILTER_PENDING = 1;
    private static final int FILTER_CONFIRMED = 2;
    private static final int FILTER_COMPLETED = 3;
    private static final int FILTER_CANCELLED = 4;

    private RecyclerView recyclerViewBookings;
    private SwipeRefreshLayout swipeRefresh;
    private TextView textEmptyState;
    private ChipGroup chipGroupStatus;
    private TabLayout tabLayout;

    private UserBookingAdapter bookingAdapter;
    private TicketPassListingAdapter ticketPassAdapter;
    private BookingViewModel bookingViewModel;
    private AccommodationBookingViewModel accommodationBookingViewModel;
    private TicketPassViewModel ticketPassViewModel;
    private TouristPlaceViewModel placeViewModel;
    private AccommodationViewModel accommodationViewModel;
    private UserViewModel userViewModel;
    private SessionManager sessionManager;

    private List<Booking> allUserTouristBookings = new ArrayList<>();
    private List<Booking> allTouristBookings = new ArrayList<>();
    private List<AccommodationBooking> allAccommodationBookings = new ArrayList<>();
    private List<TicketPassListing> allAvailableTicketPassListings = new ArrayList<>();
    private List<TouristPlace> allPlaces = new ArrayList<>();

    private final Map<Integer, Booking> bookingLookup = new HashMap<>();
    private final Map<Integer, TouristPlace> placeLookup = new HashMap<>();
    private final Map<Integer, TicketPassListing> activeListingByBookingId = new HashMap<>();

    private User currentUser;
    private int selectedStatusFilter = FILTER_ALL;
    private int currentTab = TAB_TOURIST;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_bookings, container, false);

        initViews(view);
        setupSessionManager();
        setupViewModels();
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

    private void setupViewModels() {
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        accommodationBookingViewModel = new ViewModelProvider(this).get(AccommodationBookingViewModel.class);
        ticketPassViewModel = new ViewModelProvider(this).get(TicketPassViewModel.class);
        placeViewModel = new ViewModelProvider(this).get(TouristPlaceViewModel.class);
        accommodationViewModel = new ViewModelProvider(this).get(AccommodationViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
    }

    private void setupRecyclerView() {
        bookingAdapter = new UserBookingAdapter(requireContext(), new ArrayList<>());
        bookingAdapter.setOnBookingActionListener(this);

        ticketPassAdapter = new TicketPassListingAdapter(requireContext(), sessionManager.getUserId());
        ticketPassAdapter.setOnTicketPassActionListener(this);

        recyclerViewBookings.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerViewBookings.setAdapter(bookingAdapter);
    }

    private void setupTabLayout() {
        tabLayout.addTab(tabLayout.newTab().setText("Ve tham quan"));
        tabLayout.addTab(tabLayout.newTab().setText("Phong nghi"));
        tabLayout.addTab(tabLayout.newTab().setText("San pass ve"));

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
                selectedStatusFilter = FILTER_ALL;
            } else {
                int chipId = checkedIds.get(0);
                if (chipId == R.id.chipPending) {
                    selectedStatusFilter = FILTER_PENDING;
                } else if (chipId == R.id.chipConfirmed) {
                    selectedStatusFilter = FILTER_CONFIRMED;
                } else if (chipId == R.id.chipCompleted) {
                    selectedStatusFilter = FILTER_COMPLETED;
                } else if (chipId == R.id.chipCancelled) {
                    selectedStatusFilter = FILTER_CANCELLED;
                } else {
                    selectedStatusFilter = FILTER_ALL;
                }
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
            textEmptyState.setText("Vui long dang nhap de xem booking");
            showEmptyState(true);
            return;
        }

        bookingViewModel.getUserBookings(sessionManager.getUserId()).observe(getViewLifecycleOwner(), bookings -> {
            swipeRefresh.setRefreshing(false);
            allUserTouristBookings = bookings != null ? bookings : new ArrayList<>();
            filterBookings();
        });

        bookingViewModel.getAllBookings().observe(getViewLifecycleOwner(), bookings -> {
            allTouristBookings = bookings != null ? bookings : new ArrayList<>();
            rebuildBookingLookup();
            rebuildActiveListingLookup();
            filterBookings();
        });

        accommodationBookingViewModel.getUserAccommodationBookings(sessionManager.getUserId()).observe(getViewLifecycleOwner(), bookings -> {
            swipeRefresh.setRefreshing(false);
            allAccommodationBookings = bookings != null ? bookings : new ArrayList<>();
            filterBookings();
        });

        ticketPassViewModel.getAvailableListings().observe(getViewLifecycleOwner(), listings -> {
            allAvailableTicketPassListings = listings != null ? listings : new ArrayList<>();
            rebuildActiveListingLookup();
            filterBookings();
        });

        placeViewModel.getAllPlaces().observe(getViewLifecycleOwner(), places -> {
            allPlaces = places != null ? places : new ArrayList<>();
            rebuildPlaceLookup();
            filterBookings();
        });

        userViewModel.getUserById(sessionManager.getUserId()).observe(getViewLifecycleOwner(), user -> currentUser = user);
    }

    private void rebuildBookingLookup() {
        bookingLookup.clear();
        for (Booking booking : allTouristBookings) {
            bookingLookup.put(booking.getId(), booking);
        }
    }

    private void rebuildPlaceLookup() {
        placeLookup.clear();
        for (TouristPlace place : allPlaces) {
            placeLookup.put(place.getId(), place);
        }
    }

    private void rebuildActiveListingLookup() {
        activeListingByBookingId.clear();
        for (TicketPassListing listing : allAvailableTicketPassListings) {
            Booking booking = bookingLookup.get(listing.getBookingId());
            if (booking == null) {
                continue;
            }
            if (!"AVAILABLE".equals(listing.getStatus())) {
                continue;
            }
            if (booking.getUserId() != listing.getSellerUserId()) {
                continue;
            }
            activeListingByBookingId.put(listing.getBookingId(), listing);
        }
    }

    private void refreshBookings() {
        if (!sessionManager.isLoggedIn()) {
            swipeRefresh.setRefreshing(false);
            textEmptyState.setText("Vui long dang nhap de xem booking");
            showEmptyState(true);
            return;
        }

        swipeRefresh.setRefreshing(false);
        filterBookings();
    }

    private void filterBookings() {
        if (!isAdded()) {
            return;
        }

        updateTabUi();

        if (currentTab == TAB_TOURIST) {
            List<Booking> filteredBookings = allUserTouristBookings.stream()
                    .filter(booking -> matchesSelectedStatus(booking.getStatus()))
                    .collect(Collectors.toList());

            bookingAdapter.updateActivePassBookings(new HashSet<>(activeListingByBookingId.keySet()));
            bookingAdapter.updateTouristBookings(filteredBookings);
            showEmptyState(filteredBookings.isEmpty());
            return;
        }

        if (currentTab == TAB_ACCOMMODATION) {
            List<AccommodationBooking> filteredBookings = allAccommodationBookings.stream()
                    .filter(booking -> matchesSelectedStatus(booking.getStatus()))
                    .collect(Collectors.toList());

            bookingAdapter.updateAccommodationBookings(filteredBookings);
            showEmptyState(filteredBookings.isEmpty());
            return;
        }

        List<TicketPassListing> filteredListings = allAvailableTicketPassListings.stream()
                .filter(this::shouldDisplayListing)
                .collect(Collectors.toList());

        ticketPassAdapter.updateData(filteredListings, bookingLookup, placeLookup);
        showEmptyState(filteredListings.isEmpty());
    }

    private void updateTabUi() {
        if (currentTab == TAB_PASS_MARKET) {
            chipGroupStatus.setVisibility(View.GONE);
            if (recyclerViewBookings.getAdapter() != ticketPassAdapter) {
                recyclerViewBookings.setAdapter(ticketPassAdapter);
            }
        } else {
            chipGroupStatus.setVisibility(View.VISIBLE);
            if (recyclerViewBookings.getAdapter() != bookingAdapter) {
                recyclerViewBookings.setAdapter(bookingAdapter);
            }
        }
    }

    private boolean shouldDisplayListing(TicketPassListing listing) {
        Booking booking = bookingLookup.get(listing.getBookingId());
        if (booking == null) {
            return false;
        }
        if (booking.getUserId() != listing.getSellerUserId()) {
            return false;
        }
        return TicketPassPolicy.isEligibleForPass(booking);
    }

    private boolean matchesSelectedStatus(String status) {
        switch (selectedStatusFilter) {
            case FILTER_PENDING:
                return "PENDING".equals(status);
            case FILTER_CONFIRMED:
                return "CONFIRMED".equals(status);
            case FILTER_COMPLETED:
                return "COMPLETED".equals(status);
            case FILTER_CANCELLED:
                return "CANCELLED".equals(status);
            case FILTER_ALL:
            default:
                return true;
        }
    }

    private void showEmptyState(boolean show) {
        if (show) {
            recyclerViewBookings.setVisibility(View.GONE);
            textEmptyState.setVisibility(View.VISIBLE);
            if (currentTab == TAB_TOURIST) {
                textEmptyState.setText("Chua co booking ve tham quan nao");
            } else if (currentTab == TAB_ACCOMMODATION) {
                textEmptyState.setText("Chua co booking phong nghi nao");
            } else {
                textEmptyState.setText("Chua co ve nao tren san pass");
            }
        } else {
            recyclerViewBookings.setVisibility(View.VISIBLE);
            textEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onViewBookingDetails(Booking booking) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        StringBuilder message = new StringBuilder();
        double originalPrice = TicketPassPolicy.getOriginalPrice(booking);

        message.append("Ma booking: #").append(booking.getId()).append("\n\n");
        message.append("Khach hang: ").append(booking.getCustomerName()).append("\n");
        message.append("Dien thoai: ").append(booking.getCustomerPhone()).append("\n");
        message.append("Email: ").append(booking.getCustomerEmail()).append("\n\n");
        message.append("Dia diem: ").append(getPlaceDisplayName(booking.getPlaceId())).append("\n");
        message.append("So nguoi: ").append(booking.getNumberOfPeople()).append("\n\n");
        message.append("Ngay dat: ").append(dateFormat.format(new Date(booking.getBookingDate()))).append("\n");
        message.append("Ngay tham quan: ").append(dateFormat.format(new Date(booking.getVisitDate()))).append("\n\n");

        if (Math.abs(originalPrice - booking.getTotalPrice()) > 0.01d) {
            message.append("Gia goc: ").append(Utils.formatPrice(originalPrice)).append("\n");
            message.append("Gia pass: ").append(Utils.formatPrice(booking.getTotalPrice())).append("\n");
        } else {
            message.append("Tong tien: ").append(Utils.formatPrice(booking.getTotalPrice())).append("\n");
        }
        if (booking.isDepositRequired()) {
            message.append("Tien coc: ").append(Utils.formatPrice(booking.getDepositAmount())).append("\n");
        } else {
            message.append("Tien coc: Khong can coc (VIP)\n");
        }
        if ("CONFIRMED".equals(booking.getStatus()) && booking.getTicketCode() != null && !booking.getTicketCode().isEmpty()) {
            message.append("Ma ve: ").append(booking.getTicketCode()).append("\n");
            if (booking.isQrCheckedIn()) {
                message.append("QR: Da xac thuc luc ").append(Utils.formatDateTime(booking.getQrCheckedInAt())).append("\n");
            } else {
                message.append("QR: Chua su dung\n");
            }
        }

        message.append("Trang thai: ").append(getStatusText(booking.getStatus())).append("\n");

        if (booking.getNotes() != null && !booking.getNotes().isEmpty()) {
            message.append("\nGhi chu: ").append(booking.getNotes());
        }

        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chi tiet dat ve")
                .setMessage(message.toString())
                .setPositiveButton("Dong", null);

        if ("CONFIRMED".equals(booking.getStatus()) && booking.getTicketCode() != null && !booking.getTicketCode().isEmpty()) {
            builder.setNeutralButton("Xem QR", (dialog, which) -> showTicketQrDialog(booking));
        }

        builder.show();
    }

    private void showTicketQrDialog(Booking booking) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_ticket_qr, null, false);
        ImageView imageQrCode = dialogView.findViewById(R.id.imageQrCode);
        TextView textTicketCode = dialogView.findViewById(R.id.textTicketCode);
        TextView textQrHint = dialogView.findViewById(R.id.textQrHint);

        imageQrCode.setImageBitmap(TicketQrUtils.createQrBitmap(booking, 720));
        textTicketCode.setText("Ma ve: " + booking.getTicketCode());
        textQrHint.setText(
                "Dia diem: " + getPlaceDisplayName(booking.getPlaceId())
                        + "\nNgay tham quan: " + Utils.formatDate(booking.getVisitDate())
                        + "\nTrang thai: " + (booking.isQrCheckedIn()
                        ? "Da xac thuc luc " + Utils.formatDateTime(booking.getQrCheckedInAt())
                        : "Chua su dung")
        );

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Ve QR cua ban")
                .setView(dialogView)
                .setPositiveButton("Dong", null)
                .show();
    }

    public void onViewAccommodationBookingDetails(AccommodationBooking booking) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

        StringBuilder message = new StringBuilder();
        message.append("Ma booking: #").append(booking.getId()).append("\n\n");
        message.append("Khach hang: ").append(booking.getCustomerName()).append("\n");
        message.append("Dien thoai: ").append(booking.getCustomerPhone()).append("\n");
        message.append("Email: ").append(booking.getCustomerEmail()).append("\n\n");
        message.append("Cho nghi: ID #").append(booking.getAccommodationId()).append("\n");
        message.append("So khach: ").append(booking.getNumberOfGuests()).append("\n");
        message.append("So dem: ").append(booking.getNumberOfNights()).append("\n\n");
        message.append("Ngay dat: ").append(dateFormat.format(new Date(booking.getBookingDate()))).append("\n");
        message.append("Ngay nhan phong: ").append(dateFormat.format(new Date(booking.getCheckInDate()))).append("\n");
        message.append("Ngay tra phong: ").append(dateFormat.format(new Date(booking.getCheckOutDate()))).append("\n\n");
        message.append("Tong tien: ").append(Utils.formatPrice(booking.getTotalPrice())).append("\n");
        message.append("Trang thai: ").append(getStatusText(booking.getStatus())).append("\n");

        if (booking.getNotes() != null && !booking.getNotes().isEmpty()) {
            message.append("\nGhi chu: ").append(booking.getNotes());
        }

        if (booking.getSpecialRequests() != null && !booking.getSpecialRequests().isEmpty()) {
            message.append("\nYeu cau dac biet: ").append(booking.getSpecialRequests());
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chi tiet dat phong")
                .setMessage(message.toString())
                .setPositiveButton("Dong", null)
                .show();
    }

    private String getStatusText(String status) {
        switch (status) {
            case "PENDING":
                return "Cho xac nhan";
            case "CONFIRMED":
                return "Da xac nhan";
            case "COMPLETED":
                return "Da hoan thanh";
            case "CANCELLED":
                return "Da huy";
            default:
                return status;
        }
    }

    private String getPlaceDisplayName(int placeId) {
        TouristPlace place = placeLookup.get(placeId);
        return place != null ? place.getName() : "ID #" + placeId;
    }

    @Override
    public void onEditBooking(Booking booking) {
        if (activeListingByBookingId.containsKey(booking.getId())) {
            Toast.makeText(requireContext(), "Booking dang duoc pass, hay huy tin dang truoc khi sua.", Toast.LENGTH_LONG).show();
            return;
        }

        if (!"PENDING".equals(booking.getStatus())) {
            Toast.makeText(
                    requireContext(),
                    "Chi co the sua booking dang cho xac nhan. Booking nay da " + getStatusText(booking.getStatus()).toLowerCase(Locale.getDefault()) + ".",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }
        showEditBookingDialog(booking);
    }

    public void onEditAccommodationBooking(AccommodationBooking booking) {
        if (!"PENDING".equals(booking.getStatus())) {
            Toast.makeText(
                    requireContext(),
                    "Chi co the sua booking dang cho xac nhan. Booking nay da " + getStatusText(booking.getStatus()).toLowerCase(Locale.getDefault()) + ".",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }
        showEditAccommodationBookingDialog(booking);
    }

    private void showEditBookingDialog(Booking booking) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_booking, null, false);

        TextInputEditText editNumberOfPeople = dialogView.findViewById(R.id.editNumberOfPeople);
        TextInputEditText editVisitDate = dialogView.findViewById(R.id.editVisitDate);
        TextInputEditText editNotes = dialogView.findViewById(R.id.editNotes);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        editNumberOfPeople.setText(String.valueOf(booking.getNumberOfPeople()));
        editVisitDate.setText(dateFormat.format(new Date(booking.getVisitDate())));
        editNotes.setText(booking.getNotes());

        editVisitDate.setOnClickListener(v -> {
            java.util.Calendar calendar = java.util.Calendar.getInstance();
            calendar.setTimeInMillis(booking.getVisitDate());

            new android.app.DatePickerDialog(
                    requireContext(),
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
                .setTitle("Chinh sua dat ve")
                .setView(dialogView)
                .setPositiveButton("Luu", (dialog, which) -> {
                    try {
                        int numberOfPeople = Integer.parseInt(String.valueOf(editNumberOfPeople.getText()));
                        String visitDateStr = String.valueOf(editVisitDate.getText());
                        String notes = String.valueOf(editNotes.getText());

                        if (numberOfPeople <= 0) {
                            Toast.makeText(requireContext(), "So nguoi phai lon hon 0", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Date visitDate = dateFormat.parse(visitDateStr);
                        if (visitDate == null) {
                            Toast.makeText(requireContext(), "Ngay tham quan khong hop le", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        placeViewModel.getPlaceById(booking.getPlaceId()).observe(getViewLifecycleOwner(), place -> {
                            if (place == null) {
                                return;
                            }

                            double updatedPrice = place.getPrice() * numberOfPeople;
                            booking.setNumberOfPeople(numberOfPeople);
                            booking.setVisitDate(visitDate.getTime());
                            booking.setNotes(notes);
                            booking.setOriginalPrice(updatedPrice);
                            booking.setTotalPrice(updatedPrice);
                            if (booking.isDepositRequired()) {
                                booking.setDepositAmount(updatedPrice * BookingPaymentPolicy.DEPOSIT_RATE);
                            } else {
                                booking.setDepositAmount(0d);
                            }

                            bookingViewModel.updateBooking(booking, new BookingViewModel.OnBookingUpdatedListener() {
                                @Override
                                public void onSuccess() {
                                    requireActivity().runOnUiThread(() ->
                                            Toast.makeText(requireContext(), "Cap nhat booking thanh cong", Toast.LENGTH_SHORT).show());
                                }

                                @Override
                                public void onError(String error) {
                                    requireActivity().runOnUiThread(() ->
                                            Toast.makeText(requireContext(), "Loi: " + error, Toast.LENGTH_LONG).show());
                                }
                            });
                        });
                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Loi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Huy", null)
                .show();
    }

    private void showEditAccommodationBookingDialog(AccommodationBooking booking) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_accommodation_booking, null, false);

        TextInputEditText editNumberOfGuests = dialogView.findViewById(R.id.editNumberOfGuests);
        TextInputEditText editCheckInDate = dialogView.findViewById(R.id.editCheckInDate);
        TextInputEditText editCheckOutDate = dialogView.findViewById(R.id.editCheckOutDate);
        TextInputEditText editNotes = dialogView.findViewById(R.id.editNotes);
        TextInputEditText editSpecialRequests = dialogView.findViewById(R.id.editSpecialRequests);

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        editNumberOfGuests.setText(String.valueOf(booking.getNumberOfGuests()));
        editCheckInDate.setText(dateFormat.format(new Date(booking.getCheckInDate())));
        editCheckOutDate.setText(dateFormat.format(new Date(booking.getCheckOutDate())));
        editNotes.setText(booking.getNotes());
        editSpecialRequests.setText(booking.getSpecialRequests());

        editCheckInDate.setOnClickListener(v -> showDatePicker(editCheckInDate, dateFormat));
        editCheckOutDate.setOnClickListener(v -> showDatePicker(editCheckOutDate, dateFormat));

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Chinh sua dat phong")
                .setView(dialogView)
                .setPositiveButton("Luu", (dialog, which) -> {
                    try {
                        int numberOfGuests = Integer.parseInt(String.valueOf(editNumberOfGuests.getText()));
                        String checkInDateStr = String.valueOf(editCheckInDate.getText());
                        String checkOutDateStr = String.valueOf(editCheckOutDate.getText());
                        String notes = String.valueOf(editNotes.getText());
                        String specialRequests = String.valueOf(editSpecialRequests.getText());

                        if (numberOfGuests <= 0) {
                            Toast.makeText(requireContext(), "So khach phai lon hon 0", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        Date checkInDate = dateFormat.parse(checkInDateStr);
                        Date checkOutDate = dateFormat.parse(checkOutDateStr);
                        if (checkInDate == null || checkOutDate == null) {
                            Toast.makeText(requireContext(), "Ngay nhan/tra phong khong hop le", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        if (checkOutDate.getTime() <= checkInDate.getTime()) {
                            Toast.makeText(requireContext(), "Ngay tra phong phai sau ngay nhan phong", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        accommodationViewModel.getAccommodationById(booking.getAccommodationId()).observe(getViewLifecycleOwner(), accommodation -> {
                            if (accommodation == null) {
                                return;
                            }

                            long diffInMillis = checkOutDate.getTime() - checkInDate.getTime();
                            int numberOfNights = (int) (diffInMillis / (1000L * 60L * 60L * 24L));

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
                                    requireActivity().runOnUiThread(() ->
                                            Toast.makeText(requireContext(), "Cap nhat booking thanh cong", Toast.LENGTH_SHORT).show());
                                }

                                @Override
                                public void onError(String error) {
                                    requireActivity().runOnUiThread(() ->
                                            Toast.makeText(requireContext(), "Loi: " + error, Toast.LENGTH_LONG).show());
                                }
                            });
                        });
                    } catch (Exception e) {
                        Toast.makeText(requireContext(), "Loi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Huy", null)
                .show();
    }

    private void showDatePicker(TextInputEditText editText, SimpleDateFormat dateFormat) {
        java.util.Calendar calendar = java.util.Calendar.getInstance();

        new android.app.DatePickerDialog(
                requireContext(),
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
        if (activeListingByBookingId.containsKey(booking.getId())) {
            Toast.makeText(requireContext(), "Booking dang co tren san pass. Hay huy tin dang pass truoc.", Toast.LENGTH_LONG).show();
            return;
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xac nhan huy booking")
                .setMessage("Ban co chac chan muon huy booking nay?")
                .setPositiveButton("Huy booking", (dialog, which) -> bookingViewModel.cancelBooking(
                        booking.getId(),
                        new BookingViewModel.OnBookingCancelledListener() {
                            @Override
                            public void onSuccess() {
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(requireContext(), "Da huy booking thanh cong", Toast.LENGTH_SHORT).show());
                            }

                            @Override
                            public void onError(String error) {
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(requireContext(), "Loi: " + error, Toast.LENGTH_LONG).show());
                            }
                        }
                ))
                .setNegativeButton("Khong", null)
                .show();
    }

    public void onCancelAccommodationBooking(AccommodationBooking booking) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Xac nhan huy booking")
                .setMessage("Ban co chac chan muon huy booking phong nghi nay?")
                .setPositiveButton("Huy booking", (dialog, which) -> accommodationBookingViewModel.cancelAccommodationBooking(
                        booking.getId(),
                        new AccommodationBookingViewModel.OnBookingCancelledListener() {
                            @Override
                            public void onSuccess() {
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(requireContext(), "Da huy booking thanh cong", Toast.LENGTH_SHORT).show());
                            }

                            @Override
                            public void onError(String error) {
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(requireContext(), "Loi: " + error, Toast.LENGTH_LONG).show());
                            }
                        }
                ))
                .setNegativeButton("Khong", null)
                .show();
    }

    @Override
    public void onPassBooking(Booking booking) {
        TicketPassListing activeListing = activeListingByBookingId.get(booking.getId());
        if (activeListing != null) {
            showCancelPassDialog(activeListing);
            return;
        }

        if (!TicketPassPolicy.isEligibleForPass(booking)) {
            Toast.makeText(
                    requireContext(),
                    "Chi ve da xac nhan va con toi da " + TicketPassPolicy.PASS_WINDOW_DAYS + " ngay moi duoc pass.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        double originalPrice = TicketPassPolicy.getOriginalPrice(booking);
        double passPrice = TicketPassPolicy.calculatePassPrice(booking);

        String message = "Ve se duoc dang len san pass.\n\n"
                + "Gia goc: " + Utils.formatPrice(originalPrice) + "\n"
                + "Gia pass: " + Utils.formatPrice(passPrice) + " (70%)\n"
                + "Ngay tham quan: " + Utils.formatDate(booking.getVisitDate());

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Dang ve len san pass")
                .setMessage(message)
                .setPositiveButton("Dang pass", (dialog, which) -> ticketPassViewModel.createListing(
                        booking.getId(),
                        sessionManager.getUserId(),
                        sessionManager.getFullName(),
                        new TicketPassViewModel.OnListingCreatedListener() {
                            @Override
                            public void onSuccess(long listingId) {
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(requireContext(), "Da dang ve len san pass", Toast.LENGTH_SHORT).show());
                            }

                            @Override
                            public void onError(String error) {
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(requireContext(), "Loi: " + error, Toast.LENGTH_LONG).show());
                            }
                        }
                ))
                .setNegativeButton("Dong", null)
                .show();
    }

    @Override
    public void onBuyListing(TicketPassListing listing) {
        Booking booking = bookingLookup.get(listing.getBookingId());
        if (booking == null) {
            Toast.makeText(requireContext(), "Khong tim thay thong tin ve pass.", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_buy_pass_ticket, null, false);
        TextInputEditText editName = dialogView.findViewById(R.id.editBuyerName);
        TextInputEditText editEmail = dialogView.findViewById(R.id.editBuyerEmail);
        TextInputEditText editPhone = dialogView.findViewById(R.id.editBuyerPhone);
        TextView textSummary = dialogView.findViewById(R.id.textPassSummary);

        String defaultName = currentUser != null && currentUser.getFullName() != null && !currentUser.getFullName().isEmpty()
                ? currentUser.getFullName()
                : sessionManager.getFullName();
        String defaultEmail = currentUser != null && currentUser.getEmail() != null && !currentUser.getEmail().isEmpty()
                ? currentUser.getEmail()
                : sessionManager.getUserEmail();
        String defaultPhone = currentUser != null ? currentUser.getPhoneNumber() : "";

        editName.setText(defaultName);
        editEmail.setText(defaultEmail);
        editPhone.setText(defaultPhone);
        textSummary.setText(
                "Dia diem: " + getPlaceDisplayName(booking.getPlaceId())
                        + "\nNgay tham quan: " + Utils.formatDate(booking.getVisitDate())
                        + "\nSo nguoi: " + booking.getNumberOfPeople()
                        + "\nGia pass: " + Utils.formatPrice(listing.getPassPrice())
        );

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Mua ve pass")
                .setView(dialogView)
                .setPositiveButton("Mua ve", (dialog, which) -> {
                    String buyerName = String.valueOf(editName.getText()).trim();
                    String buyerEmail = String.valueOf(editEmail.getText()).trim();
                    String buyerPhone = String.valueOf(editPhone.getText()).trim();

                    if (buyerName.isEmpty() || buyerEmail.isEmpty() || buyerPhone.isEmpty()) {
                        Toast.makeText(requireContext(), "Vui long nhap day du thong tin.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!Utils.isValidEmail(buyerEmail)) {
                        Toast.makeText(requireContext(), "Email khong hop le.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!Utils.isValidPhone(buyerPhone)) {
                        Toast.makeText(requireContext(), "So dien thoai khong hop le.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    ticketPassViewModel.purchaseListing(
                            listing.getId(),
                            sessionManager.getUserId(),
                            buyerName,
                            buyerEmail,
                            buyerPhone,
                            new TicketPassViewModel.OnListingUpdatedListener() {
                                @Override
                                public void onSuccess() {
                                    requireActivity().runOnUiThread(() -> {
                                        Toast.makeText(requireContext(), "Mua ve pass thanh cong", Toast.LENGTH_SHORT).show();
                                        TabLayout.Tab bookingTab = tabLayout.getTabAt(TAB_TOURIST);
                                        if (bookingTab != null) {
                                            bookingTab.select();
                                        }
                                    });
                                }

                                @Override
                                public void onError(String error) {
                                    requireActivity().runOnUiThread(() ->
                                            Toast.makeText(requireContext(), "Loi: " + error, Toast.LENGTH_LONG).show());
                                }
                            }
                    );
                })
                .setNegativeButton("Dong", null)
                .show();
    }

    @Override
    public void onCancelListing(TicketPassListing listing) {
        showCancelPassDialog(listing);
    }

    private void showCancelPassDialog(TicketPassListing listing) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Huy tin dang pass")
                .setMessage("Ban co chac chan muon huy tin dang pass nay?")
                .setPositiveButton("Huy dang", (dialog, which) -> ticketPassViewModel.cancelListing(
                        listing.getId(),
                        sessionManager.getUserId(),
                        new TicketPassViewModel.OnListingUpdatedListener() {
                            @Override
                            public void onSuccess() {
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(requireContext(), "Da huy tin dang pass", Toast.LENGTH_SHORT).show());
                            }

                            @Override
                            public void onError(String error) {
                                requireActivity().runOnUiThread(() ->
                                        Toast.makeText(requireContext(), "Loi: " + error, Toast.LENGTH_LONG).show());
                            }
                        }
                ))
                .setNegativeButton("Dong", null)
                .show();
    }
}
