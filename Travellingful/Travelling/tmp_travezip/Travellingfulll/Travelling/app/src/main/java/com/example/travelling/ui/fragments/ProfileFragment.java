package com.example.travelling.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.example.travelling.ui.auth.LoginActivity;
import com.example.travelling.ui.admin.AdminDashboardActivity;
import com.example.travelling.R;
import com.example.travelling.database.entity.User;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.viewmodels.UserViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ProfileFragment extends Fragment {
    private ImageView imageAvatar;
    private TextView textUserName, textUserEmail, textUserRole;
    private LinearLayout layoutEditProfile, layoutChangePassword, layoutNotifications;
    private LinearLayout layoutLanguage, layoutHelp, layoutAbout, layoutAdminDashboard;
    private MaterialCardView cardAdminAccess;
    private Switch switchNotifications;
    private MaterialButton btnLogout;
    private SwipeRefreshLayout swipeRefresh;
    
    private SessionManager sessionManager;
    private UserViewModel userViewModel;
    private User currentUser;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        
        initViews(view);
        setupSessionManager();
        setupViewModel();
        setupClickListeners();
        setupSwipeRefresh();
        loadUserData();
        
        return view;
    }

    private void initViews(View view) {
        imageAvatar = view.findViewById(R.id.imageAvatar);
        textUserName = view.findViewById(R.id.textUserName);
        textUserEmail = view.findViewById(R.id.textUserEmail);
        textUserRole = view.findViewById(R.id.textUserRole);
        layoutEditProfile = view.findViewById(R.id.layoutEditProfile);
        layoutChangePassword = view.findViewById(R.id.layoutChangePassword);
        layoutNotifications = view.findViewById(R.id.layoutNotifications);
        layoutLanguage = view.findViewById(R.id.layoutLanguage);
        layoutHelp = view.findViewById(R.id.layoutHelp);
        layoutAbout = view.findViewById(R.id.layoutAbout);
        layoutAdminDashboard = view.findViewById(R.id.layoutAdminDashboard);
        cardAdminAccess = view.findViewById(R.id.cardAdminAccess);
        switchNotifications = view.findViewById(R.id.switchNotifications);
        btnLogout = view.findViewById(R.id.btnLogout);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
    }

    private void setupSessionManager() {
        sessionManager = new SessionManager(getContext());
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
    }

    private void setupClickListeners() {
        layoutEditProfile.setOnClickListener(v -> editProfile());
        layoutChangePassword.setOnClickListener(v -> changePassword());
        layoutNotifications.setOnClickListener(v -> toggleNotifications());
        layoutLanguage.setOnClickListener(v -> showLanguageOptions());
        layoutHelp.setOnClickListener(v -> showHelp());
        layoutAbout.setOnClickListener(v -> showAbout());
        layoutAdminDashboard.setOnClickListener(v -> openAdminDashboard());
        btnLogout.setOnClickListener(v -> showLogoutConfirmation());
        
        switchNotifications.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Save notification preference
            sessionManager.setNotificationEnabled(isChecked);
            Toast.makeText(getContext(), 
                isChecked ? "Đã bật thông báo" : "Đã tắt thông báo", 
                Toast.LENGTH_SHORT).show();
        });
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener(this::loadUserData);
        swipeRefresh.setColorSchemeResources(
            R.color.primary_blue,
            R.color.secondary_orange,
            R.color.accent_green
        );
    }

    private void loadUserData() {
        swipeRefresh.setRefreshing(true);
        
        // Get current user info from session
        String userEmail = sessionManager.getUserEmail();
        
        if (userEmail != null) {
            userViewModel.getUserByEmail(userEmail).observe(getViewLifecycleOwner(), user -> {
                swipeRefresh.setRefreshing(false);
                if (user != null) {
                    currentUser = user;
                    displayUserInfo(user);
                } else {
                    // User not found, logout
                    logout();
                }
            });
        } else {
            swipeRefresh.setRefreshing(false);
            logout();
        }
        
        // Load notification preference
        switchNotifications.setChecked(sessionManager.isNotificationEnabled());
    }

    private void displayUserInfo(User user) {
        textUserName.setText(user.getFullName());
        textUserEmail.setText(user.getEmail());
        
        // Set role with proper styling
        if (user.isAdmin()) {
            textUserRole.setText("Admin");
            textUserRole.setBackgroundResource(R.drawable.bg_status_confirmed);
            // Show admin access card for admin users
            cardAdminAccess.setVisibility(View.VISIBLE);
        } else if (user.isVip()) {
            textUserRole.setText("VIP User");
            textUserRole.setBackgroundResource(R.drawable.bg_status_confirmed);
            cardAdminAccess.setVisibility(View.GONE);
        } else {
            textUserRole.setText("User");
            textUserRole.setBackgroundResource(R.drawable.bg_status_pending);
            // Hide admin access card for regular users
            cardAdminAccess.setVisibility(View.GONE);
        }
        
        // TODO: Load avatar from URL if available
        // For now, use default avatar based on user type
        if (user.isAdmin()) {
            imageAvatar.setImageResource(R.drawable.ic_launcher_foreground);
        } else {
            imageAvatar.setImageResource(R.drawable.ic_launcher_foreground);
        }
    }

    private void editProfile() {
        Toast.makeText(getContext(), "Tính năng chỉnh sửa thông tin đang phát triển", Toast.LENGTH_SHORT).show();
        // TODO: Open EditProfileActivity
        // Intent intent = new Intent(getContext(), EditProfileActivity.class);
        // startActivity(intent);
    }

    private void changePassword() {
        Toast.makeText(getContext(), "Tính năng đổi mật khẩu đang phát triển", Toast.LENGTH_SHORT).show();
        // TODO: Open ChangePasswordActivity
        // Intent intent = new Intent(getContext(), ChangePasswordActivity.class);
        // startActivity(intent);
    }

    private void toggleNotifications() {
        switchNotifications.setChecked(!switchNotifications.isChecked());
    }

    private void showLanguageOptions() {
        String[] languages = {"Tiếng Việt", "English"};
        
        new MaterialAlertDialogBuilder(getContext())
            .setTitle("Chọn ngôn ngữ")
            .setItems(languages, (dialog, which) -> {
                String selectedLanguage = languages[which];
                Toast.makeText(getContext(), "Đã chọn: " + selectedLanguage, Toast.LENGTH_SHORT).show();
                // TODO: Implement language change
            })
            .show();
    }

    private void showHelp() {
        new MaterialAlertDialogBuilder(getContext())
            .setTitle("Trợ giúp")
            .setMessage("📞 Hotline: 1900-1234\n\n📧 Email: support@travel.com\n\n🌐 Website: www.travel.com\n\nỨng dụng du lịch giúp bạn khám phá những địa điểm tuyệt vời!")
            .setPositiveButton("Đóng", null)
            .show();
    }

    private void showAbout() {
        new MaterialAlertDialogBuilder(getContext())
            .setTitle("Về ứng dụng")
            .setMessage("🏖️ Travel App v1.0\n\nỨng dụng du lịch thông minh với AI\n\n✨ Tính năng:\n• Khám phá địa điểm\n• Đặt chỗ trực tuyến\n• Kế hoạch AI\n• Quản lý booking\n\n© 2024 Travel Company")
            .setPositiveButton("Đóng", null)
            .show();
    }

    private void showLogoutConfirmation() {
        new MaterialAlertDialogBuilder(getContext())
            .setTitle("Đăng xuất")
            .setMessage("Bạn có chắc chắn muốn đăng xuất?")
            .setPositiveButton("Đăng xuất", (dialog, which) -> logout())
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void logout() {
        sessionManager.logout();
        Toast.makeText(getContext(), "Đã đăng xuất", Toast.LENGTH_SHORT).show();
        
        // Redirect to login
        Intent intent = new Intent(getContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    private void openAdminDashboard() {
        // Check if user is admin before opening dashboard
        if (sessionManager.isAdmin()) {
            Intent intent = new Intent(getContext(), AdminDashboardActivity.class);
            startActivity(intent);
        } else {
            Toast.makeText(getContext(), "Bạn không có quyền truy cập", Toast.LENGTH_SHORT).show();
        }
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Functionality implemented in onCreateView
    }
}
