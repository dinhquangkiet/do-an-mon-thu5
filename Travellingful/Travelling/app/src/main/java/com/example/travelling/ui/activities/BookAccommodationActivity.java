package com.example.travelling.ui.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.travelling.R;
import com.example.travelling.databinding.ActivityBookAccommodationBinding;
import com.example.travelling.database.entity.AccommodationBooking;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.utils.EmailHelper;
import com.example.travelling.viewmodels.AccommodationBookingViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class BookAccommodationActivity extends AppCompatActivity {

    private ActivityBookAccommodationBinding binding;
    private AccommodationBookingViewModel bookingViewModel;
    private SessionManager sessionManager;

    private int accommodationId;
    private String accommodationName;
    private double pricePerNight;
    private int maxGuests;

    private Calendar checkInCalendar = Calendar.getInstance();
    private Calendar checkOutCalendar = Calendar.getInstance();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityBookAccommodationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getIntentData();
        initViews();
        setupViewModel();
        setupDatePickers();
        setupBookingButton();
        updateTotalPrice();
    }

    private void getIntentData() {
        accommodationId = getIntent().getIntExtra("accommodationId", -1);
        accommodationName = getIntent().getStringExtra("accommodationName");
        pricePerNight = getIntent().getDoubleExtra("pricePerNight", 0);
        maxGuests = getIntent().getIntExtra("maxGuests", 1);

        if (accommodationId == -1) {
            Toast.makeText(this, "Lỗi thông tin chỗ nghỉ", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        sessionManager = new SessionManager(this);

        // Setup toolbar
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Đặt chỗ nghỉ");
        }
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Set accommodation info
        binding.textAccommodationName.setText(accommodationName);
        binding.textPricePerNight.setText(currencyFormat.format(pricePerNight) + "/đêm");

        // Set default dates (today and tomorrow)
        checkOutCalendar.add(Calendar.DAY_OF_MONTH, 1);
        binding.editCheckInDate.setText(dateFormat.format(checkInCalendar.getTime()));
        binding.editCheckOutDate.setText(dateFormat.format(checkOutCalendar.getTime()));

        // Set default guest info from session
        if (sessionManager.isLoggedIn()) {
            binding.editCustomerName.setText(sessionManager.getFullName());
            // Note: SessionManager might not have getEmail() method, so we'll skip this
            // binding.editCustomerEmail.setText(sessionManager.getEmail());
        }

        // Set max guests hint
        binding.editNumberOfGuests.setHint("Tối đa " + maxGuests + " khách");
    }

    private void setupViewModel() {
        bookingViewModel = new ViewModelProvider(this).get(AccommodationBookingViewModel.class);
    }

    private void setupDatePickers() {
        binding.editCheckInDate.setOnClickListener(v -> {
            DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    checkInCalendar.set(year, month, dayOfMonth);
                    binding.editCheckInDate.setText(dateFormat.format(checkInCalendar.getTime()));

                    // Auto-update checkout date to next day if it's before or same as checkin
                    if (checkOutCalendar.getTimeInMillis() <= checkInCalendar.getTimeInMillis()) {
                        checkOutCalendar.setTimeInMillis(checkInCalendar.getTimeInMillis());
                        checkOutCalendar.add(Calendar.DAY_OF_MONTH, 1);
                        binding.editCheckOutDate.setText(dateFormat.format(checkOutCalendar.getTime()));
                    }
                    updateTotalPrice();
                },
                checkInCalendar.get(Calendar.YEAR),
                checkInCalendar.get(Calendar.MONTH),
                checkInCalendar.get(Calendar.DAY_OF_MONTH));

            dialog.getDatePicker().setMinDate(System.currentTimeMillis());
            dialog.show();
        });

        binding.editCheckOutDate.setOnClickListener(v -> {
            DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    checkOutCalendar.set(year, month, dayOfMonth);

                    // Validate that checkout is after checkin
                    if (checkOutCalendar.getTimeInMillis() <= checkInCalendar.getTimeInMillis()) {
                        Toast.makeText(this, "Ngày trả phòng phải sau ngày nhận phòng", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    binding.editCheckOutDate.setText(dateFormat.format(checkOutCalendar.getTime()));
                    updateTotalPrice();
                },
                checkOutCalendar.get(Calendar.YEAR),
                checkOutCalendar.get(Calendar.MONTH),
                checkOutCalendar.get(Calendar.DAY_OF_MONTH));

            dialog.getDatePicker().setMinDate(checkInCalendar.getTimeInMillis() + 24 * 60 * 60 * 1000);
            dialog.show();
        });
    }

    private void setupBookingButton() {
        binding.buttonConfirmBooking.setOnClickListener(v -> {
            if (validateInputs()) {
                createBooking();
            }
        });

        // Update price when number of guests changes
        binding.editNumberOfGuests.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateTotalPrice();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void updateTotalPrice() {
        long diffInMillis = checkOutCalendar.getTimeInMillis() - checkInCalendar.getTimeInMillis();
        int numberOfNights = (int) (diffInMillis / (1000 * 60 * 60 * 24));

        if (numberOfNights > 0) {
            double totalPrice = pricePerNight * numberOfNights;
            binding.textTotalPrice.setText(currencyFormat.format(totalPrice));
            binding.textNumberOfNights.setText(numberOfNights + " đêm");
        } else {
            binding.textTotalPrice.setText("0₫");
            binding.textNumberOfNights.setText("0 đêm");
        }
    }

    private boolean validateInputs() {
        String customerName = binding.editCustomerName.getText().toString().trim();
        String customerEmail = binding.editCustomerEmail.getText().toString().trim();
        String customerPhone = binding.editCustomerPhone.getText().toString().trim();
        String numberOfGuestsStr = binding.editNumberOfGuests.getText().toString().trim();

        if (customerName.isEmpty()) {
            binding.editCustomerName.setError("Vui lòng nhập tên");
            return false;
        }

        if (customerEmail.isEmpty()) {
            binding.editCustomerEmail.setError("Vui lòng nhập email");
            return false;
        }

        if (customerPhone.isEmpty()) {
            binding.editCustomerPhone.setError("Vui lòng nhập số điện thoại");
            return false;
        }

        if (numberOfGuestsStr.isEmpty()) {
            binding.editNumberOfGuests.setError("Vui lòng nhập số khách");
            return false;
        }

        try {
            int numberOfGuests = Integer.parseInt(numberOfGuestsStr);
            if (numberOfGuests <= 0) {
                binding.editNumberOfGuests.setError("Số khách phải lớn hơn 0");
                return false;
            }
            if (numberOfGuests > maxGuests) {
                binding.editNumberOfGuests.setError("Số khách không được vượt quá " + maxGuests);
                return false;
            }
        } catch (NumberFormatException e) {
            binding.editNumberOfGuests.setError("Số khách không hợp lệ");
            return false;
        }

        if (checkOutCalendar.getTimeInMillis() <= checkInCalendar.getTimeInMillis()) {
            Toast.makeText(this, "Ngày trả phòng phải sau ngày nhận phòng", Toast.LENGTH_SHORT).show();
            return false;
        }

        return true;
    }

    private void createBooking() {
        String customerName = binding.editCustomerName.getText().toString().trim();
        String customerEmail = binding.editCustomerEmail.getText().toString().trim();
        String customerPhone = binding.editCustomerPhone.getText().toString().trim();
        int numberOfGuests = Integer.parseInt(binding.editNumberOfGuests.getText().toString().trim());
        String notes = binding.editNotes.getText().toString().trim();
        String specialRequests = binding.editSpecialRequests.getText().toString().trim();

        long diffInMillis = checkOutCalendar.getTimeInMillis() - checkInCalendar.getTimeInMillis();
        int numberOfNights = (int) (diffInMillis / (1000 * 60 * 60 * 24));
        double totalPrice = pricePerNight * numberOfNights;

        AccommodationBooking booking = new AccommodationBooking(
            sessionManager.getUserId(),
            accommodationId,
            customerName,
            customerEmail,
            customerPhone,
            numberOfGuests,
            checkInCalendar.getTimeInMillis(),
            checkOutCalendar.getTimeInMillis(),
            totalPrice
        );

        booking.setNotes(notes);
        booking.setSpecialRequests(specialRequests);

        // Show confirmation dialog
        showBookingConfirmation(booking);
    }

    private void showBookingConfirmation(AccommodationBooking booking) {
        long diffInMillis = booking.getCheckOutDate() - booking.getCheckInDate();
        int numberOfNights = (int) (diffInMillis / (1000 * 60 * 60 * 24));

        String message = "Xác nhận đặt phòng:\n\n" +
                "Chỗ nghỉ: " + accommodationName + "\n" +
                "Khách hàng: " + booking.getCustomerName() + "\n" +
                "Số khách: " + booking.getNumberOfGuests() + "\n" +
                "Nhận phòng: " + dateFormat.format(new Date(booking.getCheckInDate())) + "\n" +
                "Trả phòng: " + dateFormat.format(new Date(booking.getCheckOutDate())) + "\n" +
                "Số đêm: " + numberOfNights + "\n" +
                "Tổng tiền: " + currencyFormat.format(booking.getTotalPrice());

        new MaterialAlertDialogBuilder(this)
                .setTitle("Xác nhận đặt phòng")
                .setMessage(message)
                .setPositiveButton("Xác nhận", (dialog, which) -> submitBooking(booking))
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void submitBooking(AccommodationBooking booking) {
        binding.buttonConfirmBooking.setEnabled(false);
        binding.buttonConfirmBooking.setText("Đang xử lý...");

        bookingViewModel.createAccommodationBooking(booking, new AccommodationBookingViewModel.OnBookingCreatedListener() {
            @Override
            public void onSuccess(long bookingId) {
                sendAccommodationBookingEmail(booking, bookingId);
                runOnUiThread(() -> {
                    Toast.makeText(BookAccommodationActivity.this,
                        "Đặt phòng thành công! Mã booking: #" + bookingId,
                        Toast.LENGTH_LONG).show();
                    finish();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(BookAccommodationActivity.this,
                        "Đặt phòng thất bại: " + error,
                        Toast.LENGTH_LONG).show();
                    binding.buttonConfirmBooking.setEnabled(true);
                    binding.buttonConfirmBooking.setText("Xác nhận đặt phòng");
                });
            }
        });
    }

    private void sendAccommodationBookingEmail(AccommodationBooking booking, long bookingId) {
        String subject = "Xác nhận đặt phòng #" + bookingId;
        long diffInMillis = booking.getCheckOutDate() - booking.getCheckInDate();
        int numberOfNights = (int) (diffInMillis / (1000 * 60 * 60 * 24));
        String body = "Chào " + booking.getCustomerName() + ",\n\n"
                + "Cảm ơn bạn đã đặt phòng " + accommodationName + ".\n"
                + "Mã booking: #" + bookingId + "\n"
                + "Nhận phòng: " + dateFormat.format(new Date(booking.getCheckInDate())) + "\n"
                + "Trả phòng: " + dateFormat.format(new Date(booking.getCheckOutDate())) + "\n"
                + "Số đêm: " + numberOfNights + "\n"
                + "Số khách: " + booking.getNumberOfGuests() + "\n"
                + "Tổng tiền: " + currencyFormat.format(booking.getTotalPrice()) + "\n"
                + "Trạng thái: " + booking.getStatus() + "\n\n"
                + "Chúng tôi sẽ liên hệ để xác nhận đặt phòng trong thời gian sớm nhất.\n\n"
                + "Travel App";

        EmailHelper.sendEmail(booking.getCustomerEmail(), subject, body, new EmailHelper.Callback() {
            @Override
            public void onSuccess() {
                // no-op
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> Toast.makeText(BookAccommodationActivity.this,
                        "Không gửi được email xác nhận: " + message, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
