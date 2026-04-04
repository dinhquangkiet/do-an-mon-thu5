package com.example.travelling.ui.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.travelling.databinding.ActivityBookAccommodationBinding;
import com.example.travelling.database.entity.AccommodationBooking;
import com.example.travelling.utils.EmailHelper;
import com.example.travelling.utils.SessionManager;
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

    private final Calendar checkInCalendar = Calendar.getInstance();
    private final Calendar checkOutCalendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));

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
            Toast.makeText(this, "Loi thong tin cho nghi", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        sessionManager = new SessionManager(this);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Dat cho nghi");
        }
        binding.toolbar.setNavigationOnClickListener(v -> onBackPressed());

        binding.textAccommodationName.setText(accommodationName);
        binding.textPricePerNight.setText(currencyFormat.format(pricePerNight) + "/dem");

        checkOutCalendar.add(Calendar.DAY_OF_MONTH, 1);
        binding.editCheckInDate.setText(dateFormat.format(checkInCalendar.getTime()));
        binding.editCheckOutDate.setText(dateFormat.format(checkOutCalendar.getTime()));

        if (sessionManager.isLoggedIn()) {
            binding.editCustomerName.setText(sessionManager.getFullName());
        }

        binding.editNumberOfGuests.setHint("Toi da " + maxGuests + " khach");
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

                        if (checkOutCalendar.getTimeInMillis() <= checkInCalendar.getTimeInMillis()) {
                            Toast.makeText(this, "Ngay tra phong phai sau ngay nhan phong", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        binding.editCheckOutDate.setText(dateFormat.format(checkOutCalendar.getTime()));
                        updateTotalPrice();
                    },
                    checkOutCalendar.get(Calendar.YEAR),
                    checkOutCalendar.get(Calendar.MONTH),
                    checkOutCalendar.get(Calendar.DAY_OF_MONTH));

            dialog.getDatePicker().setMinDate(checkInCalendar.getTimeInMillis() + 24L * 60L * 60L * 1000L);
            dialog.show();
        });
    }

    private void setupBookingButton() {
        binding.buttonConfirmBooking.setOnClickListener(v -> {
            if (validateInputs()) {
                createBooking();
            }
        });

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
        int numberOfNights = (int) (diffInMillis / (1000L * 60L * 60L * 24L));

        if (numberOfNights > 0) {
            double totalPrice = pricePerNight * numberOfNights;
            binding.textTotalPrice.setText(currencyFormat.format(totalPrice));
            binding.textNumberOfNights.setText(numberOfNights + " dem");
        } else {
            binding.textTotalPrice.setText("0 VND");
            binding.textNumberOfNights.setText("0 dem");
        }
    }

    private boolean validateInputs() {
        String customerName = binding.editCustomerName.getText().toString().trim();
        String customerEmail = binding.editCustomerEmail.getText().toString().trim();
        String customerPhone = binding.editCustomerPhone.getText().toString().trim();
        String numberOfGuestsStr = binding.editNumberOfGuests.getText().toString().trim();

        if (customerName.isEmpty()) {
            binding.editCustomerName.setError("Vui long nhap ten");
            return false;
        }

        if (customerEmail.isEmpty()) {
            binding.editCustomerEmail.setError("Vui long nhap email");
            return false;
        }

        if (customerPhone.isEmpty()) {
            binding.editCustomerPhone.setError("Vui long nhap so dien thoai");
            return false;
        }

        if (numberOfGuestsStr.isEmpty()) {
            binding.editNumberOfGuests.setError("Vui long nhap so khach");
            return false;
        }

        try {
            int numberOfGuests = Integer.parseInt(numberOfGuestsStr);
            if (numberOfGuests <= 0) {
                binding.editNumberOfGuests.setError("So khach phai lon hon 0");
                return false;
            }
            if (numberOfGuests > maxGuests) {
                binding.editNumberOfGuests.setError("So khach khong duoc vuot qua " + maxGuests);
                return false;
            }
        } catch (NumberFormatException e) {
            binding.editNumberOfGuests.setError("So khach khong hop le");
            return false;
        }

        if (checkOutCalendar.getTimeInMillis() <= checkInCalendar.getTimeInMillis()) {
            Toast.makeText(this, "Ngay tra phong phai sau ngay nhan phong", Toast.LENGTH_SHORT).show();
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
        int numberOfNights = (int) (diffInMillis / (1000L * 60L * 60L * 24L));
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
        showBookingConfirmation(booking);
    }

    private void showBookingConfirmation(AccommodationBooking booking) {
        long diffInMillis = booking.getCheckOutDate() - booking.getCheckInDate();
        int numberOfNights = (int) (diffInMillis / (1000L * 60L * 60L * 24L));

        String message = "Xac nhan dat phong:\n\n"
                + "Cho nghi: " + accommodationName + "\n"
                + "Khach hang: " + booking.getCustomerName() + "\n"
                + "So khach: " + booking.getNumberOfGuests() + "\n"
                + "Nhan phong: " + dateFormat.format(new Date(booking.getCheckInDate())) + "\n"
                + "Tra phong: " + dateFormat.format(new Date(booking.getCheckOutDate())) + "\n"
                + "So dem: " + numberOfNights + "\n"
                + "Tong tien: " + currencyFormat.format(booking.getTotalPrice());

        new MaterialAlertDialogBuilder(this)
                .setTitle("Xac nhan dat phong")
                .setMessage(message)
                .setPositiveButton("Xac nhan", (dialog, which) -> submitBooking(booking))
                .setNegativeButton("Huy", null)
                .show();
    }

    private void submitBooking(AccommodationBooking booking) {
        binding.buttonConfirmBooking.setEnabled(false);
        binding.buttonConfirmBooking.setText("Dang xu ly...");

        bookingViewModel.createAccommodationBooking(booking, new AccommodationBookingViewModel.OnBookingCreatedListener() {
            @Override
            public void onSuccess(long bookingId) {
                sendAccommodationBookingEmail(booking, bookingId);
                runOnUiThread(() -> {
                    Toast.makeText(BookAccommodationActivity.this,
                            "Dat phong thanh cong! Ma booking: #" + bookingId,
                            Toast.LENGTH_LONG).show();
                    finish();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Toast.makeText(BookAccommodationActivity.this,
                            "Dat phong that bai: " + error,
                            Toast.LENGTH_LONG).show();
                    binding.buttonConfirmBooking.setEnabled(true);
                    binding.buttonConfirmBooking.setText("Xac nhan dat phong");
                });
            }
        });
    }

    private void sendAccommodationBookingEmail(AccommodationBooking booking, long bookingId) {
        String subject = "Xac nhan dat phong #" + bookingId;
        long diffInMillis = booking.getCheckOutDate() - booking.getCheckInDate();
        int numberOfNights = (int) (diffInMillis / (1000L * 60L * 60L * 24L));
        String body = "Chao " + booking.getCustomerName() + ",\n\n"
                + "Cam on ban da dat phong " + accommodationName + ".\n"
                + "Ma booking: #" + bookingId + "\n"
                + "Nhan phong: " + dateFormat.format(new Date(booking.getCheckInDate())) + "\n"
                + "Tra phong: " + dateFormat.format(new Date(booking.getCheckOutDate())) + "\n"
                + "So dem: " + numberOfNights + "\n"
                + "So khach: " + booking.getNumberOfGuests() + "\n"
                + "Tong tien: " + currencyFormat.format(booking.getTotalPrice()) + "\n"
                + "Trang thai: " + booking.getStatus() + "\n\n"
                + "Chung toi se lien he de xac nhan dat phong trong thoi gian som nhat.\n\n"
                + "Travel App";

        EmailHelper.sendEmail(booking.getCustomerEmail(), subject, body, new EmailHelper.Callback() {
            @Override
            public void onSuccess() {
                // no-op
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> Toast.makeText(
                        BookAccommodationActivity.this,
                        "Khong gui duoc email xac nhan: " + message,
                        Toast.LENGTH_SHORT
                ).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
