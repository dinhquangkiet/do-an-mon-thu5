package com.example.travelling.ui.activities;

import android.app.DatePickerDialog;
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
import com.example.travelling.utils.SessionManager;
import com.example.travelling.utils.Utils;
import com.example.travelling.viewmodel.TouristPlaceViewModel;
import com.example.travelling.viewmodels.BookingViewModel;
import com.example.travelling.viewmodels.UserViewModel;
import com.google.android.material.appbar.CollapsingToolbarLayout;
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
    private TouristPlaceViewModel placeViewModel;
    private UserViewModel userViewModel;
    private SimpleDateFormat dateFormat;

    // Views
    private CollapsingToolbarLayout collapsingToolbar;
    private ImageView imagePlaceDetail;
    private TextView textPlaceTitle, textRating, textCategory, textLocation;
    private TextView textPrice, textDescription, textTotalPrice, textDepositInfo;
    private TextInputEditText editNumberOfPeople, editVisitDate;
    private TextInputEditText editCustomerName, editCustomerEmail, editCustomerPhone;
    private ExtendedFloatingActionButton fabBookNow;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        initViews();
        setupToolbar();
        setupViewModel();
        setupSessionManager();
        setupCurrentUserObserver();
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
            Toast.makeText(this, "Không tìm thấy thông tin địa điểm", Toast.LENGTH_SHORT).show();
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
        textDepositInfo = findViewById(R.id.textDepositInfo); // cần có id này trong layout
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

    private void setupViewModel() {
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
        placeViewModel = new ViewModelProvider(this).get(TouristPlaceViewModel.class);
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
    }

    private void setupSessionManager() {
        sessionManager = new SessionManager(this);
    }

    private void setupCurrentUserObserver() {
        if (!sessionManager.isLoggedIn()) return;
        userViewModel.getUserById(sessionManager.getUserId()).observe(this, user -> {
            currentUser = user;
            calculateTotalPrice();
        });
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
                Toast.makeText(this, "Không tìm thấy thông tin địa điểm", Toast.LENGTH_SHORT).show();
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
            textPrice.setText(String.format(Locale.getDefault(), "%,d VNĐ", (int) currentPlace.getPrice()));
        } else {
            textPrice.setText("Miễn phí");
        }

        Glide.with(this)
                .load(currentPlace.getImageUrl())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(imagePlaceDetail);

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
            public void onTextChanged(CharSequence s, int start, int before, int count) { calculateTotalPrice(); }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        fabBookNow.setOnClickListener(v -> bookPlace());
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
        if (currentPlace == null) return;

        double totalPrice = currentPlace.getPrice();
        String peopleStr = editNumberOfPeople.getText() != null ? editNumberOfPeople.getText().toString().trim() : "";

        if (!TextUtils.isEmpty(peopleStr)) {
            try {
                int numberOfPeople = Integer.parseInt(peopleStr);
                if (numberOfPeople > 0) {
                    totalPrice = currentPlace.getPrice() * numberOfPeople;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        if (totalPrice > 0) {
            textTotalPrice.setText(String.format(Locale.getDefault(), "%,d VNĐ", (int) totalPrice));
        } else {
            textTotalPrice.setText("Miễn phí");
        }

        if (textDepositInfo != null) {
            if (BookingPaymentPolicy.requiresDeposit(currentUser)) {
                double deposit = BookingPaymentPolicy.calculateDeposit(totalPrice, currentUser);
                textDepositInfo.setText("Thông tin cọc: cần cọc trước " + Utils.formatPrice(deposit) + " (30%).");
            } else {
                textDepositInfo.setText("Thông tin cọc: Khách VIP không cần cọc trước.");
            }
        }
    }

    private void bookPlace() {
        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Vui lòng đăng nhập để đặt chỗ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (currentUser == null) {
            Toast.makeText(this, "Đang tải thông tin tài khoản, vui lòng thử lại.", Toast.LENGTH_SHORT).show();
            return;
        }

        String numberOfPeopleStr = editNumberOfPeople.getText() != null ? editNumberOfPeople.getText().toString().trim() : "";
        String visitDate = editVisitDate.getText() != null ? editVisitDate.getText().toString().trim() : "";
        String customerName = editCustomerName.getText() != null ? editCustomerName.getText().toString().trim() : "";
        String customerEmail = editCustomerEmail.getText() != null ? editCustomerEmail.getText().toString().trim() : "";
        String customerPhone = editCustomerPhone.getText() != null ? editCustomerPhone.getText().toString().trim() : "";

        if (TextUtils.isEmpty(numberOfPeopleStr)) {
            editNumberOfPeople.setError("Vui lòng nhập số người");
            return;
        }
        if (TextUtils.isEmpty(visitDate)) {
            editVisitDate.setError("Vui lòng chọn ngày tham quan");
            return;
        }
        if (TextUtils.isEmpty(customerName)) {
            editCustomerName.setError("Vui lòng nhập họ tên");
            return;
        }
        if (TextUtils.isEmpty(customerEmail)) {
            editCustomerEmail.setError("Vui lòng nhập email");
            return;
        }
        if (TextUtils.isEmpty(customerPhone)) {
            editCustomerPhone.setError("Vui lòng nhập số điện thoại");
            return;
        }

        try {
            int numberOfPeople = Integer.parseInt(numberOfPeopleStr);
            if (numberOfPeople <= 0) {
                editNumberOfPeople.setError("Số người phải lớn hơn 0");
                return;
            }

            Date visitDateObj = dateFormat.parse(visitDate);
            if (visitDateObj == null) {
                Toast.makeText(this, "Ngày không hợp lệ", Toast.LENGTH_SHORT).show();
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

            booking.setStatus("PENDING");
            booking.setNotes("");
            booking.setCreatedAt(System.currentTimeMillis());

            saveBooking(booking);

        } catch (NumberFormatException e) {
            editNumberOfPeople.setError("Số người không hợp lệ");
        } catch (Exception e) {
            Toast.makeText(this, "Có lỗi xảy ra: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
                        "Đặt chỗ thất bại: " + error,
                        Toast.LENGTH_LONG
                ).show());
            }
        });
    }

    private void sendBookingConfirmationEmail(Booking booking) {
        String subject = "Xác nhận đặt tour #" + booking.getId();
        String total = Utils.formatPrice(booking.getTotalPrice());
        String depositText = booking.isDepositRequired()
                ? Utils.formatPrice(booking.getDepositAmount())
                : "Không cần cọc (VIP)";

        String body = "Chào " + booking.getCustomerName() + ",\n\n"
                + "Cảm ơn bạn đã đặt tour " + currentPlace.getName() + ".\n"
                + "Mã booking: #" + booking.getId() + "\n"
                + "Ngày đi: " + dateFormat.format(new Date(booking.getVisitDate())) + "\n"
                + "Số người: " + booking.getNumberOfPeople() + "\n"
                + "Tổng tiền: " + total + "\n"
                + "Thông tin cọc: " + depositText + "\n"
                + "Trạng thái: " + booking.getStatus() + "\n"
                + "Số liên hệ: " + booking.getCustomerPhone() + "\n\n"
                + "Chúng tôi sẽ liên hệ để xác nhận trong thời gian sớm nhất.\n\n"
                + "Travel App";

        EmailHelper.sendEmail(booking.getCustomerEmail(), subject, body, new EmailHelper.Callback() {
            @Override
            public void onSuccess() {}

            @Override
            public void onError(String message) {
                runOnUiThread(() -> Toast.makeText(
                        PlaceDetailActivity.this,
                        "Không gửi được email xác nhận: " + message,
                        Toast.LENGTH_SHORT
                ).show());
            }
        });
    }

    private void showBookingSuccessDialog(Booking booking) {
        String depositText = booking.isDepositRequired()
                ? "Tiền cọc: " + Utils.formatPrice(booking.getDepositAmount())
                : "Bạn là khách VIP, không cần cọc";

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("✅ Đặt chỗ thành công!")
                .setMessage("Cảm ơn bạn đã đặt chỗ tại " + currentPlace.getName()
                        + "\n\nThông tin booking đã được gửi đến email của bạn."
                        + "\n\nTrạng thái: Chờ xác nhận"
                        + "\n" + depositText
                        + "\n\nBạn có thể kiểm tra trạng thái booking trong mục 'Đặt chỗ' của ứng dụng.")
                .setPositiveButton("Xem booking của tôi", (dialog, which) -> finish())
                .setNegativeButton("Đóng", (dialog, which) -> finish())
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