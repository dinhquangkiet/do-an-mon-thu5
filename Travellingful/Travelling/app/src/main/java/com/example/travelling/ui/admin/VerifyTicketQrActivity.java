package com.example.travelling.ui.admin;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.travelling.R;
import com.example.travelling.database.entity.Booking;
import com.example.travelling.utils.Utils;
import com.example.travelling.viewmodels.BookingViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

public class VerifyTicketQrActivity extends AppCompatActivity {
    private MaterialToolbar toolbar;
    private TextInputEditText editQrData;
    private MaterialButton btnVerifyQr;
    private MaterialCardView cardResult;
    private TextView textVerifyStatus;
    private TextView textVerifyMessage;
    private TextView textVerifyBookingInfo;
    private MaterialButton btnMarkAsUsed;

    private BookingViewModel bookingViewModel;
    private Booking currentBooking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_ticket_qr);

        initViews();
        setupToolbar();
        setupViewModel();
        setupClickListeners();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        editQrData = findViewById(R.id.editQrData);
        btnVerifyQr = findViewById(R.id.btnVerifyQr);
        cardResult = findViewById(R.id.cardResult);
        textVerifyStatus = findViewById(R.id.textVerifyStatus);
        textVerifyMessage = findViewById(R.id.textVerifyMessage);
        textVerifyBookingInfo = findViewById(R.id.textVerifyBookingInfo);
        btnMarkAsUsed = findViewById(R.id.btnMarkAsUsed);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Kiem tra ve QR");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupViewModel() {
        bookingViewModel = new ViewModelProvider(this).get(BookingViewModel.class);
    }

    private void setupClickListeners() {
        btnVerifyQr.setOnClickListener(v -> inspectQr());
        btnMarkAsUsed.setOnClickListener(v -> markTicketAsUsed());
    }

    private void inspectQr() {
        String qrInput = String.valueOf(editQrData.getText()).trim();
        if (TextUtils.isEmpty(qrInput)) {
            editQrData.setError("Nhap chuoi QR hoac ma ve");
            return;
        }

        btnVerifyQr.setEnabled(false);
        bookingViewModel.inspectTicketQr(qrInput, result -> runOnUiThread(() -> {
            btnVerifyQr.setEnabled(true);
            renderInspectionResult(result);
        }));
    }

    private void renderInspectionResult(BookingViewModel.TicketQrInspectionResult result) {
        cardResult.setVisibility(android.view.View.VISIBLE);
        currentBooking = result.getBooking();

        if (result.isValidTicket()) {
            textVerifyStatus.setText("QR hop le");
            textVerifyStatus.setTextColor(ContextCompat.getColor(this, R.color.status_confirmed));
        } else {
            textVerifyStatus.setText("QR khong hop le");
            textVerifyStatus.setTextColor(ContextCompat.getColor(this, R.color.status_cancelled));
        }

        textVerifyMessage.setText(result.getMessage());

        if (currentBooking != null) {
            textVerifyBookingInfo.setText(buildBookingInfo(currentBooking));
        } else {
            textVerifyBookingInfo.setText("Khong co thong tin booking de hien thi.");
        }

        btnMarkAsUsed.setVisibility(result.canMarkUsed() ? android.view.View.VISIBLE : android.view.View.GONE);
    }

    private String buildBookingInfo(Booking booking) {
        StringBuilder builder = new StringBuilder();
        builder.append("Booking: #").append(booking.getId()).append("\n");
        builder.append("Khach hang: ").append(booking.getCustomerName()).append("\n");
        builder.append("Email: ").append(booking.getCustomerEmail()).append("\n");
        builder.append("Dien thoai: ").append(booking.getCustomerPhone()).append("\n");
        builder.append("Ma ve: ").append(booking.getTicketCode()).append("\n");
        builder.append("Ngay tham quan: ").append(Utils.formatDate(booking.getVisitDate())).append("\n");
        builder.append("Trang thai booking: ").append(booking.getStatus()).append("\n");
        builder.append("Trang thai QR: ").append(booking.isQrCheckedIn()
                ? "Da su dung luc " + Utils.formatDateTime(booking.getQrCheckedInAt())
                : "Chua su dung");
        return builder.toString();
    }

    private void markTicketAsUsed() {
        if (currentBooking == null) {
            Toast.makeText(this, "Hay kiem tra ma QR truoc.", Toast.LENGTH_SHORT).show();
            return;
        }

        btnMarkAsUsed.setEnabled(false);
        bookingViewModel.markTicketAsUsed(currentBooking.getId(), new BookingViewModel.OnTicketQrMarkedListener() {
            @Override
            public void onSuccess(Booking booking) {
                runOnUiThread(() -> {
                    btnMarkAsUsed.setEnabled(true);
                    currentBooking = booking;
                    textVerifyStatus.setText("Da xac thuc thanh cong");
                    textVerifyStatus.setTextColor(ContextCompat.getColor(VerifyTicketQrActivity.this, R.color.status_confirmed));
                    textVerifyMessage.setText("Ve da duoc danh dau la da su dung.");
                    textVerifyBookingInfo.setText(buildBookingInfo(booking));
                    btnMarkAsUsed.setVisibility(android.view.View.GONE);
                    Toast.makeText(VerifyTicketQrActivity.this, "Da xac thuc ve", Toast.LENGTH_SHORT).show();
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    btnMarkAsUsed.setEnabled(true);
                    Toast.makeText(VerifyTicketQrActivity.this, error, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }
}
