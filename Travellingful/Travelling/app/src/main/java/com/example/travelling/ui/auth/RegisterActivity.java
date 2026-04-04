package com.example.travelling.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.UserDao;
import com.example.travelling.database.entity.User;
import com.example.travelling.databinding.ActivityRegisterBinding;
import com.example.travelling.utils.EmailHelper;
import com.example.travelling.utils.PasswordUtils;
import com.example.travelling.utils.SessionManager;

import java.security.SecureRandom;
import java.util.Date;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private static final long OTP_VALIDITY_MS = 5 * 60 * 1000;
    private static final String PHONE_PATTERN = "^[0-9+]{9,15}$";

    private final SecureRandom secureRandom = new SecureRandom();

    private ActivityRegisterBinding binding;
    private UserDao userDao;
    private SessionManager sessionManager;
    private String generatedOtp;
    private long otpExpiredAt;
    private boolean isSendingOtp;
    private boolean hasOtpBeenSent;
    private PendingUserData pendingUserData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        TravelDatabase database = TravelDatabase.getDatabase(this);
        userDao = database.userDao();
        sessionManager = new SessionManager(this);

        binding.btnRegister.setText("Xac nhan OTP va dang ky");
        setLoading(false);
        setupClickListeners();
        setupKeyboardSupport();
    }

    private void setupClickListeners() {
        binding.btnSendOtp.setOnClickListener(v -> requestOtp());
        binding.btnRegister.setOnClickListener(v -> verifyOtpAndRegister());
        binding.tvLogin.setOnClickListener(v -> finish());
    }

    private void setupKeyboardSupport() {
        binding.etOtp.setOnEditorActionListener((v, actionId, event) -> {
            boolean submitAction = actionId == EditorInfo.IME_ACTION_DONE
                    || actionId == EditorInfo.IME_ACTION_GO
                    || actionId == EditorInfo.IME_ACTION_SEND;
            boolean enterPress = event != null
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER;
            if (submitAction || enterPress) {
                verifyOtpAndRegister();
                return true;
            }
            return false;
        });

        View.OnKeyListener ctrlEnterListener = (v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN
                    && keyCode == KeyEvent.KEYCODE_ENTER
                    && event.isCtrlPressed()) {
                requestOtp();
                return true;
            }
            return false;
        };
        binding.etEmail.setOnKeyListener(ctrlEnterListener);
        binding.etConfirmPassword.setOnKeyListener(ctrlEnterListener);
    }

    private void requestOtp() {
        if (isSendingOtp) {
            return;
        }

        String fullName = readField(binding.etFullName);
        String username = readField(binding.etUsername);
        String email = readField(binding.etEmail).toLowerCase(Locale.ROOT);
        String phone = readField(binding.etPhone);
        String password = readField(binding.etPassword);
        String confirmPassword = readField(binding.etConfirmPassword);

        if (!validateInput(fullName, username, email, phone, password, confirmPassword)) {
            return;
        }

        hasOtpBeenSent = false;
        generatedOtp = null;
        otpExpiredAt = 0L;
        binding.etOtp.setText("");
        setOtpStatus("Dang kiem tra thong tin va gui OTP...", false);
        setLoading(true);

        TravelDatabase.databaseWriteExecutor.execute(() -> {
            User existingUserByUsername = userDao.getUserByUsername(username);
            User existingUserByEmail = userDao.getUserByEmail(email);

            runOnUiThread(() -> {
                if (existingUserByUsername != null) {
                    binding.etUsername.setError("Ten dang nhap da ton tai");
                    binding.etUsername.requestFocus();
                    setLoading(false);
                    return;
                }

                if (existingUserByEmail != null) {
                    binding.etEmail.setError("Email da duoc dang ky");
                    binding.etEmail.requestFocus();
                    setLoading(false);
                    return;
                }

                pendingUserData = new PendingUserData(username, email, password, fullName, phone);
                generateAndSendOtp();
            });
        });
    }

    private void verifyOtpAndRegister() {
        if (pendingUserData == null || !hasOtpBeenSent) {
            Toast.makeText(this, "Vui long gui OTP truoc", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isPendingDataStillValid()) {
            hasOtpBeenSent = false;
            setLoading(false);
            setOtpStatus("Thong tin dang ky da thay doi. Vui long gui lai OTP.", true);
            return;
        }

        String inputOtp = readField(binding.etOtp);
        if (TextUtils.isEmpty(inputOtp)) {
            binding.etOtp.setError("Nhap ma OTP");
            binding.etOtp.requestFocus();
            return;
        }

        if (inputOtp.length() != 6) {
            binding.etOtp.setError("OTP gom 6 so");
            binding.etOtp.requestFocus();
            return;
        }

        if (System.currentTimeMillis() > otpExpiredAt) {
            hasOtpBeenSent = false;
            setLoading(false);
            setOtpStatus("OTP da het han. Vui long gui lai OTP.", true);
            return;
        }

        if (!inputOtp.equals(generatedOtp)) {
            binding.etOtp.setError("OTP khong dung");
            binding.etOtp.requestFocus();
            return;
        }

        setOtpStatus("OTP hop le, dang tao tai khoan...", false);
        createNewUser(
                pendingUserData.username,
                pendingUserData.email,
                pendingUserData.password,
                pendingUserData.fullName,
                pendingUserData.phone
        );
    }

    private void generateAndSendOtp() {
        isSendingOtp = true;
        hasOtpBeenSent = false;
        generatedOtp = String.format(Locale.getDefault(), "%06d", secureRandom.nextInt(1_000_000));
        otpExpiredAt = System.currentTimeMillis() + OTP_VALIDITY_MS;

        setOtpStatus("Dang gui OTP toi " + pendingUserData.email + "...", false);

        String subject = "Ma OTP xac nhan dang ky";
        String body = "Xin chao " + pendingUserData.fullName + ",\n\n"
                + "Ma OTP cua ban la: " + generatedOtp + "\n"
                + "Ma se het han sau 5 phut. Khong chia se ma cho bat ky ai.\n\n"
                + "Travel App";

        EmailHelper.sendEmail(pendingUserData.email, subject, body, new EmailHelper.Callback() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    isSendingOtp = false;
                    hasOtpBeenSent = true;
                    binding.btnSendOtp.setText("Gui lai OTP");
                    setLoading(false);
                    setOtpStatus("Da gui OTP. Ma se het han sau 5 phut.", false);
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    isSendingOtp = false;
                    hasOtpBeenSent = false;
                    generatedOtp = null;
                    otpExpiredAt = 0L;
                    setLoading(false);
                    setOtpStatus("Khong gui duoc email OTP: " + message, true);
                    Toast.makeText(
                            RegisterActivity.this,
                            "Gui OTP that bai. Kiem tra cau hinh SMTP.",
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSendOtp.setEnabled(!loading);
        binding.btnRegister.setEnabled(!loading && hasOtpBeenSent);
    }

    private void setOtpStatus(String message, boolean isError) {
        binding.tvOtpStatus.setVisibility(View.VISIBLE);
        int colorRes = isError ? android.R.color.holo_red_dark : android.R.color.holo_green_dark;
        binding.tvOtpStatus.setTextColor(ContextCompat.getColor(this, colorRes));
        binding.tvOtpStatus.setText(message);
    }

    private boolean validateInput(
            String fullName,
            String username,
            String email,
            String phone,
            String password,
            String confirmPassword
    ) {
        if (TextUtils.isEmpty(fullName)) {
            binding.etFullName.setError("Vui long nhap ho va ten");
            binding.etFullName.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(username)) {
            binding.etUsername.setError("Vui long nhap ten dang nhap");
            binding.etUsername.requestFocus();
            return false;
        }
        if (username.length() < 3) {
            binding.etUsername.setError("Ten dang nhap toi thieu 3 ky tu");
            binding.etUsername.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(email)) {
            binding.etEmail.setError("Vui long nhap email");
            binding.etEmail.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Email khong hop le");
            binding.etEmail.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(phone)) {
            binding.etPhone.setError("Vui long nhap so dien thoai");
            binding.etPhone.requestFocus();
            return false;
        }
        if (!phone.matches(PHONE_PATTERN)) {
            binding.etPhone.setError("So dien thoai khong hop le");
            binding.etPhone.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            binding.etPassword.setError("Vui long nhap mat khau");
            binding.etPassword.requestFocus();
            return false;
        }
        if (password.length() < 6) {
            binding.etPassword.setError("Mat khau toi thieu 6 ky tu");
            binding.etPassword.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(confirmPassword)) {
            binding.etConfirmPassword.setError("Vui long xac nhan mat khau");
            binding.etConfirmPassword.requestFocus();
            return false;
        }
        if (!password.equals(confirmPassword)) {
            binding.etConfirmPassword.setError("Mat khau xac nhan khong khop");
            binding.etConfirmPassword.requestFocus();
            return false;
        }
        return true;
    }

    private boolean isPendingDataStillValid() {
        return pendingUserData != null
                && pendingUserData.fullName.equals(readField(binding.etFullName))
                && pendingUserData.username.equals(readField(binding.etUsername))
                && pendingUserData.email.equals(readField(binding.etEmail))
                && pendingUserData.phone.equals(readField(binding.etPhone))
                && pendingUserData.password.equals(readField(binding.etPassword));
    }

    private String readField(View textInputEditText) {
        if (textInputEditText instanceof com.google.android.material.textfield.TextInputEditText) {
            com.google.android.material.textfield.TextInputEditText editText =
                    (com.google.android.material.textfield.TextInputEditText) textInputEditText;
            return editText.getText() == null ? "" : editText.getText().toString().trim();
        }
        return "";
    }

    private void createNewUser(String username, String email, String password, String fullName, String phone) {
        setLoading(true);
        binding.btnRegister.setText("Dang dang ky...");

        TravelDatabase.databaseWriteExecutor.execute(() -> {
            try {
                User newUser = new User(
                        username,
                        email.toLowerCase(Locale.ROOT),
                        PasswordUtils.hashPassword(password),
                        fullName,
                        phone,
                        false,
                        true
                );
                newUser.setCreatedAt(new Date().getTime());
                long userId = userDao.insertUser(newUser);

                runOnUiThread(() -> {
                    if (userId > 0) {
                        Toast.makeText(this, "Dang ky thanh cong!", Toast.LENGTH_SHORT).show();
                        sessionManager.createLoginSession((int) userId, username, email, fullName, false);

                        Intent intent = new Intent(this, com.example.travelling.ui.main.HomeActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Dang ky that bai, vui long thu lai", Toast.LENGTH_SHORT).show();
                        resetRegisterButton();
                    }
                });
            } catch (Exception exception) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Loi: " + exception.getMessage(), Toast.LENGTH_SHORT).show();
                    resetRegisterButton();
                });
            }
        });
    }

    private void resetRegisterButton() {
        setLoading(false);
        binding.btnRegister.setText("Xac nhan OTP va dang ky");
    }

    private static class PendingUserData {
        final String username;
        final String email;
        final String password;
        final String fullName;
        final String phone;

        PendingUserData(String username, String email, String password, String fullName, String phone) {
            this.username = username;
            this.email = email;
            this.password = password;
            this.fullName = fullName;
            this.phone = phone;
        }
    }
}
