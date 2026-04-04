package com.example.travelling.ui.activities;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.travelling.R;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.database.entity.TouristPlace;
import com.example.travelling.database.entity.User;
import com.example.travelling.utils.BookingPaymentPolicy;
import com.example.travelling.utils.EmailHelper;
import com.example.travelling.utils.Panorama360Catalog;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.utils.TicketQrUtils;
import com.example.travelling.utils.Utils;
import com.example.travelling.viewmodel.TouristPlaceViewModel;
import com.example.travelling.viewmodels.BookingViewModel;
import com.example.travelling.viewmodels.UserViewModel;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class PlaceDetailActivity extends AppCompatActivity {
    public static final String EXTRA_PLACE = "extra_place";
    public static final String EXTRA_PLACE_ID = "place_id";

    private TouristPlace currentPlace;
    private User currentUser;
    private SessionManager sessionManager;
    private BookingViewModel bookingViewModel;
    private UserViewModel userViewModel;
    private TouristPlaceViewModel placeViewModel;
    private SimpleDateFormat dateFormat;

    private CollapsingToolbarLayout collapsingToolbar;
    private ImageView imagePlaceDetail;
    private TextView textPlaceTitle;
    private TextView textRating;
    private TextView textCategory;
    private TextView textLocation;
    private TextView textPrice;
    private TextView textDescription;
    private TextView textTotalPrice;
    private TextView textDepositInfo;
    private MaterialButton btnView360;
    private TextInputEditText editNumberOfPeople;
    private TextInputEditText editVisitDate;
    private TextInputEditText editCustomerName;
    private TextInputEditText editCustomerEmail;
    private TextInputEditText editCustomerPhone;
    private ExtendedFloatingActionButton fabBookNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        initViews();
        setupToolbar();
        setupSessionManager();
        setupViewModel();
        setupDateFormat();

        currentPlace = (TouristPlace) getIntent().getSerializableExtra(EXTRA_PLACE);
        int placeId = getIntent().getIntExtra(EXTRA_PLACE_ID, -1);

        if (currentPlace != null) {
            displayPlaceInfo();
            setupClickListeners();
            calculateTotalPrice();
        } else if (placeId != -1) {
            loadPlaceById(placeId);
        } else {
            Toast.makeText(this, "Khong tim thay thong tin dia diem", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        collapsingToolbar = findViewById(R.id.collapsingToolbar);
        imagePlaceDetail = findViewById(R.id.imagePlaceDetail);
        textPlaceTitle = findViewById(R.id.textPlaceTitle);
        textRating = findViewById(R.id.textRating);
        textCategory = findViewById(R.id.textCategory);
        textLocation = findViewById(R.id.textLocation);
        textPrice = findViewById(R.id.textPrice);
        textDescription = findViewById(R.id.textDescription);
        textTotalPrice = findViewById(R.id.textTotalPrice);
        textDepositInfo = findViewById(R.id.textDepositInfo);
        btnView360 = findViewById(R.id.btnView360);
        editNumberOfPeople = findViewById(R.id.editNumberOfPeople);
        editVisitDate = findViewById(R.id.editVisitDate);
        editCustomerName = findViewById(R.id.editCustomerName);
        editCustomerEmail = findViewById(R.id.editCustomerEmail);
        editCustomerPhone = findViewById(R.id.editCustomerPhone);
        fabBookNow = findViewById(R.id.fabBookNow);
    }

    private void setupToolbar() {
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void setupSessionManager() {
        sessionManager = new SessionManager(this);
    }

    private void setupViewModel() {
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        placeViewModel = new ViewModelProvider(this).get(TouristPlaceViewModel.class);

        if (sessionManager.isLoggedIn()) {
            userViewModel.getUserById(sessionManager.getUserId()).observe(this, user -> {
                currentUser = user;
                calculateTotalPrice();
            });
        }
    }

    private void setupDateFormat() {
        dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    }

    private void loadPlaceById(int placeId) {
        placeViewModel.getPlaceById(placeId).observe(this, place -> {
            if (place != null) {
                currentPlace = place;
                displayPlaceInfo();
                setupClickListeners();
                calculateTotalPrice();
            } else {
                Toast.makeText(this, "Khong tim thay thong tin dia diem", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void displayPlaceInfo() {
        collapsingToolbar.setTitle(currentPlace.getName());
        textPlaceTitle.setText(currentPlace.getName());
        textRating.setText(String.valueOf(currentPlace.getRating()));
        textCategory.setText(currentPlace.getCategory());
        textLocation.setText(currentPlace.getLocation());
        textDescription.setText(currentPlace.getDescription());

        if (currentPlace.getPrice() > 0) {
            textPrice.setText(String.format(Locale.getDefault(), "%,d VND", (int) currentPlace.getPrice()));
        } else {
            textPrice.setText("Mien phi");
        }

        Glide.with(this)
                .load(currentPlace.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(imagePlaceDetail);

        btnView360.setVisibility(Panorama360Catalog.hasPanorama(currentPlace) ? android.view.View.VISIBLE : android.view.View.GONE);

        if (sessionManager.isLoggedIn()) {
            editCustomerName.setText(sessionManager.getFullName());
            editCustomerEmail.setText(sessionManager.getUserEmail());
        }
    }

    private void setupClickListeners() {
        editVisitDate.setOnClickListener(v -> showDatePicker());

        editNumberOfPeople.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                calculateTotalPrice();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fabBookNow.setOnClickListener(v -> bookPlace());
        btnView360.setOnClickListener(v -> openPanoramaViewer());
    }

    private void openPanoramaViewer() {
        if (!Panorama360Catalog.hasPanorama(currentPlace)) {
            Toast.makeText(this, "Dia diem nay chua co anh 360.", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(this, Panorama360Activity.class);
        intent.putExtra(Panorama360Activity.EXTRA_PLACE_NAME, currentPlace.getName());
        intent.putExtra(Panorama360Activity.EXTRA_PANORAMA_URL, currentPlace.getPanorama360Url());
        startActivity(intent);
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    editVisitDate.setText(dateFormat.format(calendar.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis());
        datePickerDialog.show();
    }

    private void calculateTotalPrice() {
        if (currentPlace == null) {
            return;
        }

        double totalPrice = currentPlace.getPrice();
        String peopleStr = editNumberOfPeople.getText().toString().trim();
        if (!TextUtils.isEmpty(peopleStr)) {
            try {
                int numberOfPeople = Integer.parseInt(peopleStr);
                if (numberOfPeople > 0) {
                    totalPrice = currentPlace.getPrice() * numberOfPeople;
                }
            } catch (NumberFormatException ignored) {
                // keep default value
            }
        }

        if (totalPrice > 0) {
            textTotalPrice.setText(String.format(Locale.getDefault(), "%,d VND", (int) totalPrice));
        } else {
            textTotalPrice.setText("Mien phi");
        }
        textDepositInfo.setText(BookingPaymentPolicy.buildDepositMessage(totalPrice, currentUser));
    }

    private void bookPlace() {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Vui long dang nhap de dat cho", Toast.LENGTH_SHORT).show();
            return;
        }
        if (currentUser == null) {
            Toast.makeText(this, "Dang tai thong tin tai khoan, vui long thu lai.", Toast.LENGTH_SHORT).show();
            return;
        }

        String numberOfPeopleStr = editNumberOfPeople.getText().toString().trim();
        String visitDate = editVisitDate.getText().toString().trim();
        String customerName = editCustomerName.getText().toString().trim();
        String customerEmail = editCustomerEmail.getText().toString().trim();
        String customerPhone = editCustomerPhone.getText().toString().trim();

        if (TextUtils.isEmpty(numberOfPeopleStr)) {
            editNumberOfPeople.setError("Vui long nhap so nguoi");
            return;
        }
        if (TextUtils.isEmpty(visitDate)) {
            editVisitDate.setError("Vui long chon ngay tham quan");
            return;
        }
        if (TextUtils.isEmpty(customerName)) {
            editCustomerName.setError("Vui long nhap ho ten");
            return;
        }
        if (TextUtils.isEmpty(customerEmail)) {
            editCustomerEmail.setError("Vui long nhap email");
            return;
        }
        if (TextUtils.isEmpty(customerPhone)) {
            editCustomerPhone.setError("Vui long nhap so dien thoai");
            return;
        }

        try {
            int numberOfPeople = Integer.parseInt(numberOfPeopleStr);
            if (numberOfPeople <= 0) {
                editNumberOfPeople.setError("So nguoi phai lon hon 0");
                return;
            }

            Date visitDateObj = dateFormat.parse(visitDate);
            if (visitDateObj == null) {
                Toast.makeText(this, "Ngay khong hop le", Toast.LENGTH_SHORT).show();
                return;
            }

            double totalPrice = currentPlace.getPrice() * numberOfPeople;
            Booking booking = new Booking();
            booking.setUserId(sessionManager.getUserId());
            booking.setPlaceId(currentPlace.getId());
            booking.setCustomerName(customerName);
            booking.setCustomerEmail(customerEmail);
            booking.setCustomerPhone(customerPhone);
            booking.setNumberOfPeople(numberOfPeople);
            booking.setBookingDate(System.currentTimeMillis());
            booking.setVisitDate(visitDateObj.getTime());
            booking.setOriginalPrice(totalPrice);
            booking.setTotalPrice(totalPrice);
            booking.setDepositRequired(BookingPaymentPolicy.requiresDeposit(currentUser));
            booking.setDepositAmount(BookingPaymentPolicy.calculateDeposit(totalPrice, currentUser));
            booking.setTicketCode(TicketQrUtils.generateTicketCode());
            booking.setQrCheckedIn(false);
            booking.setQrCheckedInAt(0L);
            booking.setStatus("PENDING");
            booking.setNotes("");
            booking.setCreatedAt(System.currentTimeMillis());

            saveBooking(booking);
        } catch (NumberFormatException e) {
            editNumberOfPeople.setError("So nguoi khong hop le");
        } catch (Exception e) {
            Toast.makeText(this, "Co loi xay ra: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveBooking(Booking booking) {
        bookingViewModel.insertBooking(booking, new BookingViewModel.OnBookingCreatedListener() {
            @Override
            public void onSuccess(long bookingId) {
                booking.setId((int) bookingId);
                sendBookingConfirmationEmail(booking);
                runOnUiThread(() -> showBookingSuccessDialog(booking));
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(
                        PlaceDetailActivity.this,
                        "Dat cho that bai: " + error,
                        Toast.LENGTH_LONG
                ).show());
            }
        });
    }

    private void sendBookingConfirmationEmail(Booking booking) {
        String subject = "Xac nhan dat tour #" + booking.getId();
        String total = Utils.formatPrice(booking.getTotalPrice());
        String depositText = booking.isDepositRequired()
                ? Utils.formatPrice(booking.getDepositAmount())
                : "Khong can coc";
        String body = "Chao " + booking.getCustomerName() + ",\n\n"
                + "Cam on ban da dat tour " + currentPlace.getName() + ".\n"
                + "Ma booking: #" + booking.getId() + "\n"
                + "Ngay di: " + dateFormat.format(new Date(booking.getVisitDate())) + "\n"
                + "So nguoi: " + booking.getNumberOfPeople() + "\n"
                + "Tong tien: " + total + "\n"
                + "Thong tin coc: " + depositText + "\n"
                + "Trang thai: " + booking.getStatus() + "\n"
                + "So lien he: " + booking.getCustomerPhone() + "\n\n"
                + "Ma QR se duoc gui ve email sau khi booking duoc admin xac nhan.\n\n"
                + BookingPaymentPolicy.buildDepositMessage(booking.getTotalPrice(), currentUser) + "\n\n"
                + "Travel App";

        EmailHelper.sendEmail(booking.getCustomerEmail(), subject, body, new EmailHelper.Callback() {
            @Override
            public void onSuccess() {}

            @Override
            public void onError(String message) {
                runOnUiThread(() -> Toast.makeText(
                        PlaceDetailActivity.this,
                        "Khong gui duoc email xac nhan: " + message,
                        Toast.LENGTH_SHORT
                ).show());
            }
        });
    }

    private void showBookingSuccessDialog(Booking booking) {
        String depositText = booking.isDepositRequired()
                ? "Tien coc: " + Utils.formatPrice(booking.getDepositAmount())
                : "Ban la khach VIP, khong can coc";

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Dat cho thanh cong")
                .setMessage("Cam on ban da dat cho tai " + currentPlace.getName()
                        + "\n\nThong tin booking da duoc gui den email cua ban."
                        + "\nMa QR se duoc gui sau khi booking duoc xac nhan."
                        + "\n\nTrang thai: Cho xac nhan"
                        + "\n" + depositText
                        + "\n\nBan co the kiem tra booking trong muc Dat cho cua ung dung.")
                .setPositiveButton("Xem booking cua toi", (dialog, which) -> finish())
                .setNegativeButton("Dong", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
