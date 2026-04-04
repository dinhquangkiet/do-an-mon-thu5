package com.example.travelling.ui.admin;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.travelling.R;
import com.example.travelling.adapters.AdminUserAdapter;
import com.example.travelling.database.entity.User;
import com.example.travelling.utils.PasswordUtils;
import com.example.travelling.viewmodel.UserViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class ManageUsersActivity extends AppCompatActivity implements AdminUserAdapter.OnUserActionListener {
    private MaterialToolbar toolbar;
    private EditText searchEditText;
    private ChipGroup filterChipGroup;
    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private TextView emptyTextView;
    private MaterialButton btnAddUser;
    
    private UserViewModel userViewModel;
    private AdminUserAdapter adapter;
    private List<User> allUsers = new ArrayList<>();
    private String currentFilter = "all";
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);

        initViews();
        setupToolbar();
        setupClickListeners();
        setupSearch();
        setupFilter();
        setupRecyclerView();
        setupSwipeRefresh();
        setupViewModel();

        loadUsers();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        searchEditText = findViewById(R.id.searchEditText);
        filterChipGroup = findViewById(R.id.filterChipGroup);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        recyclerView = findViewById(R.id.recyclerViewUsers);
        emptyTextView = findViewById(R.id.emptyTextView);
        btnAddUser = findViewById(R.id.btnAddUser);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Quản lý người dùng");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupClickListeners() {
        btnAddUser.setOnClickListener(v -> showAddUserDialog());
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().trim();
                filterUsers();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupFilter() {
        filterChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                Chip selectedChip = findViewById(checkedIds.get(0));
                String filter = selectedChip.getText().toString().toLowerCase();
                
                switch (filter) {
                    case "tất cả":
                        currentFilter = "all";
                        break;
                    case "admin":
                        currentFilter = "admin";
                        break;
                    case "user":
                        currentFilter = "user";
                        break;
                    case "hoạt động":
                        currentFilter = "active";
                        break;
                    case "vô hiệu hóa":
                        currentFilter = "inactive";
                        break;
                    default:
                        currentFilter = "all";
                }
                filterUsers();
            }
        });

        // Check first chip by default
        if (filterChipGroup.getChildCount() > 0) {
            ((Chip) filterChipGroup.getChildAt(0)).setChecked(true);
        }
    }

    private void setupRecyclerView() {
        adapter = new AdminUserAdapter(this, new ArrayList<>());
        adapter.setOnUserActionListener(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(this::loadUsers);
        swipeRefreshLayout.setColorSchemeResources(
                R.color.primary,
                R.color.primary_variant,
                R.color.secondary
        );
    }

    private void setupViewModel() {
        userViewModel = new ViewModelProvider(this).get(UserViewModel.class);
        
        userViewModel.getAllUsers().observe(this, users -> {
            swipeRefreshLayout.setRefreshing(false);
            if (users != null) {
                allUsers = users;
                filterUsers();
            }
        });
    }

    private void loadUsers() {
        swipeRefreshLayout.setRefreshing(true);
        // ViewModel will automatically trigger the observer
    }

    private void filterUsers() {
        List<User> filteredUsers = allUsers.stream()
                .filter(user -> matchesSearch(user))
                .filter(user -> matchesFilter(user))
                .collect(Collectors.toList());

        adapter.updateUsers(filteredUsers);
        updateEmptyState(filteredUsers.isEmpty());
    }

    private boolean matchesSearch(User user) {
        if (currentSearchQuery.isEmpty()) return true;
        
        String query = currentSearchQuery.toLowerCase();
        String fullName = user.getFullName() != null ? user.getFullName().toLowerCase() : "";
        String email = user.getEmail() != null ? user.getEmail().toLowerCase() : "";
        String phone = user.getPhoneNumber() != null ? user.getPhoneNumber() : "";
        String username = user.getUsername() != null ? user.getUsername().toLowerCase() : "";
        return fullName.contains(query) ||
               email.contains(query) ||
               phone.contains(query) ||
               username.contains(query);
    }

    private boolean matchesFilter(User user) {
        switch (currentFilter) {
            case "admin":
                return user.isAdmin();
            case "user":
                return !user.isAdmin();
            case "active":
                return user.isActive();
            case "inactive":
                return !user.isActive();
            case "all":
            default:
                return true;
        }
    }

    private void updateEmptyState(boolean isEmpty) {
        if (isEmpty) {
            recyclerView.setVisibility(View.GONE);
            emptyTextView.setVisibility(View.VISIBLE);
            emptyTextView.setText("Không tìm thấy người dùng nào");
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyTextView.setVisibility(View.GONE);
        }
    }

    @Override
    public void onEditUser(User user) {
        showEditUserDialog(user);
    }

    @Override
    public void onToggleUserStatus(User user) {
        String action = user.isActive() ? "khóa" : "mở khóa";
        String message = "Bạn có chắc chắn muốn " + action + " tài khoản " + user.getFullName() + "?";
        
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xác nhận")
                .setMessage(message)
                .setPositiveButton("Xác nhận", (dialog, which) -> {
                    user.setActive(!user.isActive());
                    userViewModel.update(user);
                    Toast.makeText(this, "Đã " + action + " tài khoản thành công", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    @Override
    public void onDeleteUser(User user) {
        if (user.isAdmin()) {
            Toast.makeText(this, "Không thể xóa tài khoản Admin", Toast.LENGTH_SHORT).show();
            return;
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle("Xác nhận xóa")
                .setMessage("Bạn có chắc chắn muốn xóa tài khoản " + user.getFullName() + "?\nHành động này không thể hoàn tác.")
                .setPositiveButton("Xóa", (dialog, which) -> {
                    userViewModel.delete(user);
                    Toast.makeText(this, "Đã xóa tài khoản thành công", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showEditUserDialog(User user) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_user, null);
        
        TextInputEditText editFullName = dialogView.findViewById(R.id.editFullName);
        TextInputEditText editEmail = dialogView.findViewById(R.id.editEmail);
        TextInputEditText editPhone = dialogView.findViewById(R.id.editPhone);
        CheckBox checkVip = dialogView.findViewById(R.id.checkVip);
        
        editFullName.setText(user.getFullName());
        editEmail.setText(user.getEmail());
        editPhone.setText(user.getPhoneNumber());
        checkVip.setChecked(user.isVip());

        new MaterialAlertDialogBuilder(this)
                .setTitle("Chỉnh sửa người dùng")
                .setView(dialogView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String fullName = editFullName.getText().toString().trim();
                    String email = editEmail.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
                    String phone = editPhone.getText().toString().trim();

                    if (fullName.isEmpty() || email.isEmpty()) {
                        Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    user.setFullName(fullName);
                    user.setEmail(email);
                    user.setPhoneNumber(phone);
                    user.setVip(checkVip.isChecked());
                    
                    userViewModel.update(user);
                    Toast.makeText(this, "Đã cập nhật thông tin thành công", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showAddUserDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_user, null);
        
        TextInputEditText editUsername = dialogView.findViewById(R.id.editUsername);
        TextInputEditText editFullName = dialogView.findViewById(R.id.editFullName);
        TextInputEditText editEmail = dialogView.findViewById(R.id.editEmail);
        TextInputEditText editPhone = dialogView.findViewById(R.id.editPhone);
        TextInputEditText editPassword = dialogView.findViewById(R.id.editPassword);
        ChipGroup chipGroupRole = dialogView.findViewById(R.id.chipGroupRole);
        CheckBox checkVip = dialogView.findViewById(R.id.checkVip);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Thêm người dùng mới")
                .setView(dialogView)
                .setPositiveButton("Thêm", (dialog, which) -> {
                    String username = editUsername.getText().toString().trim();
                    String fullName = editFullName.getText().toString().trim();
                    String email = editEmail.getText().toString().trim().toLowerCase(java.util.Locale.ROOT);
                    String phone = editPhone.getText().toString().trim();
                    String password = editPassword.getText().toString().trim();
                    boolean isAdmin = chipGroupRole.getCheckedChipId() == R.id.chipAdmin;

                    if (username.isEmpty() || fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
                        Toast.makeText(this, "Vui lòng điền đầy đủ thông tin bắt buộc", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (password.length() < 6) {
                        Toast.makeText(this, "Mật khẩu phải có ít nhất 6 ký tự", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Check for duplicate username/email in background
                    ExecutorService executor = Executors.newSingleThreadExecutor();
                    executor.execute(() -> {
                        try {
                            // Check username
                            User existingUsername = userViewModel.getUserByUsername(username).get();
                            if (existingUsername != null) {
                                runOnUiThread(() -> Toast.makeText(this, "Tên đăng nhập đã tồn tại", Toast.LENGTH_SHORT).show());
                                return;
                            }

                            // Check email
                            User existingEmail = userViewModel.getUserByEmail(email).get();
                            if (existingEmail != null) {
                                runOnUiThread(() -> Toast.makeText(this, "Email đã tồn tại", Toast.LENGTH_SHORT).show());
                                return;
                            }

                            // Create new user
                            User newUser = new User(
                                    username,
                                    email,
                                    PasswordUtils.hashPassword(password),
                                    fullName,
                                    phone,
                                    isAdmin,
                                    true
                            );
                            newUser.setVip(checkVip.isChecked());
                            userViewModel.insert(newUser);
                            
                            runOnUiThread(() -> {
                                Toast.makeText(this, "Đã thêm người dùng thành công", Toast.LENGTH_SHORT).show();
                                loadUsers(); // Refresh the list
                            });
                            
                        } catch (Exception e) {
                            runOnUiThread(() -> Toast.makeText(this, "Lỗi tạo người dùng: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                        }
                    });
                })
                .setNegativeButton("Hủy", null)
                .show();
    }
}
