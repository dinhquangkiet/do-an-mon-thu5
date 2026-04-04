package com.example.travelling.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.travelling.databinding.ActivityLoginBinding;
import com.example.travelling.database.entity.User;
import com.example.travelling.repository.UserRepository;
import com.example.travelling.ui.main.HomeActivity;
import com.example.travelling.utils.SessionManager;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.Locale;

public class LoginActivity extends AppCompatActivity {
    
    private ActivityLoginBinding binding;
    private UserRepository userRepository;
    private SessionManager sessionManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        userRepository = new UserRepository(getApplication());
        sessionManager = new SessionManager(this);
        
        setupClickListeners();
    }
    
    private void setupClickListeners() {
        binding.btnLogin.setOnClickListener(v -> performLogin());
        binding.etPassword.setOnEditorActionListener((v, actionId, event) -> {
            boolean submitAction = actionId == EditorInfo.IME_ACTION_DONE
                    || actionId == EditorInfo.IME_ACTION_GO
                    || actionId == EditorInfo.IME_ACTION_SEND;
            boolean enterPress = event != null
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER;
            if (submitAction || enterPress) {
                performLogin();
                return true;
            }
            return false;
        });
        binding.tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });
    }
    
    private void performLogin() {
        String username = binding.etUsername.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        
        if (TextUtils.isEmpty(username)) {
            binding.etUsername.setError("Vui lòng nhập tên đăng nhập");
            return;
        }
        
        if (TextUtils.isEmpty(password)) {
            binding.etPassword.setError("Vui lòng nhập mật khẩu");
            return;
        }
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnLogin.setEnabled(false);
        
        String normalizedInput = username.toLowerCase(Locale.ROOT);

        // Try login with username first, then email
        Future<User> loginFuture = userRepository.login(username, password);
        
        new Thread(() -> {
            try {
                User user = loginFuture.get();
                
                if (user == null) {
                    // Try login with email
                    Future<User> emailLoginFuture = userRepository.loginWithEmail(normalizedInput, password);
                    user = emailLoginFuture.get();
                }
                
                final User finalUser = user; // Make final for lambda
                
                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnLogin.setEnabled(true);
                    
                    if (finalUser != null) {
                        // Login successful
                        sessionManager.createLoginSession(finalUser.getId(), finalUser.getUsername(), 
                                finalUser.getEmail(), finalUser.getFullName(), finalUser.isAdmin());
                        
                        // Both admin and user go to HomeActivity
                        startActivity(new Intent(this, HomeActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this, "Tên đăng nhập hoặc mật khẩu không đúng", 
                                Toast.LENGTH_SHORT).show();
                    }
                });
                
            } catch (ExecutionException | InterruptedException e) {
                runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnLogin.setEnabled(true);
                    Toast.makeText(this, "Lỗi đăng nhập: " + e.getMessage(), 
                            Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
}
