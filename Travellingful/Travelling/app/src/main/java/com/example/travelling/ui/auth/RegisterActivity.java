package com.example.travelling.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.example.travelling.databinding.ActivityRegisterBinding;
import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.UserDao;
import com.example.travelling.database.entity.User;
import com.example.travelling.utils.EmailHelper;
import com.example.travelling.utils.SessionManager;
import java.security.SecureRandom;
import java.util.Date;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {
    
    private ActivityRegisterBinding binding;
    private UserDao userDao;
    private SessionManager sessionManager;
    private String generatedOtp;
    private long otpExpiredAt = 0L;
    private boolean isSendingOtp = false;
    private boolean hasOtpBeenSent = false;
    private PendingUserData pendingUserData;
    private static final long OTP_VALIDITY_MS = 5 * 60 * 1000; // 5 minutes
    private final SecureRandom secureRandom = new SecureRandom();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Initialize database and session
        TravelDatabase database = TravelDatabase.getDatabase(this);
        userDao = database.userDao();
        sessionManager = new SessionManager(this);
        
        binding.btnRegister.setText("Xác nhận OTP & đăng ký");
        setLoading(false);
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.btnSendOtp.setOnClickListener(v -> requestOtp());
        binding.btnRegister.setOnClickListener(v -> verifyOtpAndRegister());
        binding.tvLogin.setOnClickListener(v -> {
            finish(); // Go back to LoginActivity
        });
    }
    
    private void requestOtp() {
        if (isSendingOtp) {
            return;
        }

        String fullName = binding.etFullName.getText().toString().trim();
        String username = binding.etUsername.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String phone = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        if (!validateInput(fullName, username, email, phone, password, confirmPassword)) {
            return;
        }

        setLoading(true);

        TravelDatabase.databaseWriteExecutor.execute(() -> {
            User existingUserByUsername = userDao.getUserByUsername(username);
            User existingUserByEmail = userDao.getUserByEmail(email);

            runOnUiThread(() -> {
                if (existingUserByUsername != null) {
                    binding.etUsername.setError("Tên đăng nhập đã tồn tại");
                    binding.etUsername.requestFocus();
                    setLoading(false);
                    return;
                }

                if (existingUserByEmail != null) {
                    binding.etEmail.setError("Email đã được đăng ký");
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
            Toast.makeText(this, "Vui lòng gửi OTP trước", Toast.LENGTH_SHORT).show();
            return;
        }

        String inputOtp = binding.etOtp.getText().toString().trim();

        if (TextUtils.isEmpty(inputOtp)) {
            binding.etOtp.setError("Nhập mã OTP");
            binding.etOtp.requestFocus();
            return;
        }

        if (inputOtp.length() != 6) {
            binding.etOtp.setError("Mã OTP gồm 6 số");
            binding.etOtp.requestFocus();
            return;
        }

        if (System.currentTimeMillis() > otpExpiredAt) {
            setOtpStatus("Mã OTP đã hết hạn, vui lòng gửi lại.", true);
            hasOtpBeenSent = false;
            setLoading(false);
            return;
        }

        if (!inputOtp.equals(generatedOtp)) {
            binding.etOtp.setError("Mã OTP không đúng");
            binding.etOtp.requestFocus();
            return;
        }

        setOtpStatus("OTP hợp lệ, đang tạo tài khoản...", false);
        createNewUser(
                pendingUserData.username,
                pendingUserData.email,
                pendingUserData.password,
                pendingUserData.fullName,
                pendingUserData.phone
        );
    }
    
    private void generateAndSendOtp() {
        hasOtpBeenSent = true;
        isSendingOtp = true;
        generatedOtp = String.format(Locale.getDefault(), "%06d", secureRandom.nextInt(1_000_000));
        otpExpiredAt = System.currentTimeMillis() + OTP_VALIDITY_MS;

        setOtpStatus("Đang gửi mã OTP tới " + pendingUserData.email + "...", false);

        String subject = "Mã OTP xác nhận đăng ký";
        String body = "Xin chào " + pendingUserData.fullName + ",\n\n"
                + "Mã OTP của bạn là: " + generatedOtp + "\n"
                + "Mã sẽ hết hạn sau 5 phút. Không chia sẻ mã cho bất kỳ ai.\n\n"
                + "Travel App";

        EmailHelper.sendEmail(pendingUserData.email, subject, body, new EmailHelper.Callback() {
            @Override
            public void onSuccess() {
                runOnUiThread(() -> {
                    isSendingOtp = false;
                    setLoading(false);
                    setOtpStatus("Đã gửi OTP. Mã sẽ hết hạn sau 5 phút.", false);
                });
            }

            @Override
            public void onError(String message) {
                runOnUiThread(() -> {
                    isSendingOtp = false;
                    setLoading(false);
                    setOtpStatus("Không gửi được email OTP: " + message + ". Mã OTP: " + generatedOtp, true);
                    Toast.makeText(RegisterActivity.this, "Gửi OTP thất bại, kiểm tra EmailConfig.", Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void setLoading(boolean loading) {
        binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnSendOtp.setEnabled(!loading);
        binding.btnRegister.setEnabled(hasOtpBeenSent && !loading);
    }

    private void setOtpStatus(String message, boolean isError) {
        binding.tvOtpStatus.setVisibility(View.VISIBLE);
        int colorRes = isError ? android.R.color.holo_red_dark : android.R.color.holo_green_dark;
        binding.tvOtpStatus.setTextColor(ContextCompat.getColor(this, colorRes));
        binding.tvOtpStatus.setText(message);
    }
    
    private boolean validateInput(String fullName, String username, String email, 
                                String phone, String password, String confirmPassword) {
        
        // Full name validation
        if (TextUtils.isEmpty(fullName)) {
            binding.etFullName.setError("Vui lòng nhập họ và tên");
            binding.etFullName.requestFocus();
            return false;
        }
        
        // Username validation
        if (TextUtils.isEmpty(username)) {
            binding.etUsername.setError("Vui lòng nhập tên đăng nhập");
            binding.etUsername.requestFocus();
            return false;
        }
        
        if (username.length() < 3) {
            binding.etUsername.setError("Tên đăng nhập phải có ít nhất 3 ký tự");
            binding.etUsername.requestFocus();
            return false;
        }
        
        // Email validation
        if (TextUtils.isEmpty(email)) {
            binding.etEmail.setError("Vui lòng nhập email");
            binding.etEmail.requestFocus();
            return false;
        }
        
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.etEmail.setError("Email không hợp lệ");
            binding.etEmail.requestFocus();
            return false;
        }
        
        // Phone validation
        if (TextUtils.isEmpty(phone)) {
            binding.etPhone.setError("Vui lòng nhập số điện thoại");
            binding.etPhone.requestFocus();
            return false;
        }
        
        // Password validation
        if (TextUtils.isEmpty(password)) {
            binding.etPassword.setError("Vui lòng nhập mật khẩu");
            binding.etPassword.requestFocus();
            return false;
        }
        
        if (password.length() < 6) {
            binding.etPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            binding.etPassword.requestFocus();
            return false;
        }
        
        // Confirm password validation
        if (TextUtils.isEmpty(confirmPassword)) {
            binding.etConfirmPassword.setError("Vui lòng xác nhận mật khẩu");
            binding.etConfirmPassword.requestFocus();
            return false;
        }
        
        if (!password.equals(confirmPassword)) {
            binding.etConfirmPassword.setError("Mật khẩu xác nhận không khớp");
            binding.etConfirmPassword.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void createNewUser(String username, String email, String password, 
                             String fullName, String phone) {
        
        // Disable button during registration
        setLoading(true);
        binding.btnRegister.setText("Đang đăng ký...");
        
        TravelDatabase.databaseWriteExecutor.execute(() -> {
            try {
                // Create new user
                User newUser = new User(username, email, password, fullName, phone, false, true);
                newUser.setCreatedAt(new Date().getTime());
                
                long userId = userDao.insertUser(newUser);
                
                runOnUiThread(() -> {
                    if (userId > 0) {
                        Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                        
                        // Auto login after successful registration
                        sessionManager.createLoginSession((int) userId, username, email, fullName, false);
                        
                        // Go to home
                        Intent intent = new Intent(this, com.example.travelling.ui.main.HomeActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Đăng ký thất bại, vui lòng thử lại", Toast.LENGTH_SHORT).show();
                        resetRegisterButton();
                    }
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    resetRegisterButton();
                });
            }
        });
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
    
    private void resetRegisterButton() {
        setLoading(false);
        binding.btnRegister.setText("Xác nhận OTP & đăng ký");
    }
}
