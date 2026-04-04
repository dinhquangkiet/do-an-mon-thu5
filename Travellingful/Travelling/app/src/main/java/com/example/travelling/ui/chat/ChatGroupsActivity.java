package com.example.travelling.ui.chat;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.R;
import com.example.travelling.adapters.ChatGroupAdapter;
import com.example.travelling.database.entity.ChatGroup;
import com.example.travelling.utils.ChatGroupUtils;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.viewmodels.ChatViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;

public class ChatGroupsActivity extends AppCompatActivity {
    public static final String EXTRA_GROUP_ID = "group_id";
    public static final String EXTRA_GROUP_NAME = "group_name";

    private MaterialToolbar toolbar;
    private MaterialButton btnCreateGroup;
    private MaterialButton btnJoinGroup;
    private RecyclerView recyclerViewGroups;
    private TextView textEmptyGroups;

    private SessionManager sessionManager;
    private ChatViewModel chatViewModel;
    private ChatGroupAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_groups);

        initViews();
        setupToolbar();
        setupSession();
        setupViewModel();
        setupRecyclerView();
        setupClickListeners();
        observeGroups();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        btnCreateGroup = findViewById(R.id.btnCreateGroup);
        btnJoinGroup = findViewById(R.id.btnJoinGroup);
        recyclerViewGroups = findViewById(R.id.recyclerViewGroups);
        textEmptyGroups = findViewById(R.id.textEmptyGroups);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Nhom chat");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupSession() {
        sessionManager = new SessionManager(this);
        if (!sessionManager.isLoggedIn()) {
            finish();
            return;
        }
    }

    private void setupViewModel() {
        chatViewModel = new ViewModelProvider(this).get(ChatViewModel.class);
    }

    private void setupRecyclerView() {
        adapter = new ChatGroupAdapter(this, new ArrayList<>());
        adapter.setOnChatGroupActionListener(this::openGroupChat);
        recyclerViewGroups.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewGroups.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnCreateGroup.setOnClickListener(v -> showCreateGroupDialog());
        btnJoinGroup.setOnClickListener(v -> showJoinGroupDialog());
    }

    private void observeGroups() {
        chatViewModel.getGroupsForUser(sessionManager.getUserId()).observe(this, groups -> {
            adapter.updateData(groups);
            boolean hasGroups = groups != null && !groups.isEmpty();
            recyclerViewGroups.setVisibility(hasGroups ? View.VISIBLE : View.GONE);
            textEmptyGroups.setVisibility(hasGroups ? View.GONE : View.VISIBLE);
        });
    }

    private void showCreateGroupDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_create_chat_group, null, false);
        TextInputEditText editGroupName = dialogView.findViewById(R.id.editGroupName);
        TextInputEditText editGroupDescription = dialogView.findViewById(R.id.editGroupDescription);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Tao nhom chat")
                .setView(dialogView)
                .setPositiveButton("Tao nhom", (dialog, which) -> {
                    String groupName = String.valueOf(editGroupName.getText()).trim();
                    String description = String.valueOf(editGroupDescription.getText()).trim();

                    if (TextUtils.isEmpty(groupName)) {
                        Toast.makeText(this, "Nhap ten nhom chat.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    chatViewModel.createGroup(
                            groupName,
                            description,
                            sessionManager.getUserId(),
                            resolveDisplayName(),
                            new ChatViewModel.OnGroupChangedListener() {
                                @Override
                                public void onSuccess(long groupId) {
                                    runOnUiThread(() -> {
                                        Toast.makeText(ChatGroupsActivity.this, "Da tao nhom chat", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(ChatGroupsActivity.this, GroupChatActivity.class);
                                        intent.putExtra(EXTRA_GROUP_ID, (int) groupId);
                                        intent.putExtra(EXTRA_GROUP_NAME, groupName);
                                        startActivity(intent);
                                    });
                                }

                                @Override
                                public void onError(String error) {
                                    runOnUiThread(() -> Toast.makeText(ChatGroupsActivity.this, error, Toast.LENGTH_LONG).show());
                                }
                            }
                    );
                })
                .setNegativeButton("Dong", null)
                .show();
    }

    private void showJoinGroupDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_join_chat_group, null, false);
        TextInputEditText editInviteCode = dialogView.findViewById(R.id.editInviteCode);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Tham gia nhom")
                .setView(dialogView)
                .setPositiveButton("Tham gia", (dialog, which) -> {
                    String inviteCode = String.valueOf(editInviteCode.getText()).trim();
                    if (!ChatGroupUtils.isValidInviteCode(inviteCode)) {
                        Toast.makeText(this, "Ma moi gom 8 ky tu chu/so.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    chatViewModel.joinGroup(
                            inviteCode,
                            sessionManager.getUserId(),
                            resolveDisplayName(),
                            new ChatViewModel.OnGroupChangedListener() {
                                @Override
                                public void onSuccess(long groupId) {
                                    runOnUiThread(() -> {
                                        Toast.makeText(ChatGroupsActivity.this, "Da tham gia nhom chat", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent(ChatGroupsActivity.this, GroupChatActivity.class);
                                        intent.putExtra(EXTRA_GROUP_ID, (int) groupId);
                                        startActivity(intent);
                                    });
                                }

                                @Override
                                public void onError(String error) {
                                    runOnUiThread(() -> Toast.makeText(ChatGroupsActivity.this, error, Toast.LENGTH_LONG).show());
                                }
                            }
                    );
                })
                .setNegativeButton("Dong", null)
                .show();
    }

    private void openGroupChat(ChatGroup group) {
        Intent intent = new Intent(this, GroupChatActivity.class);
        intent.putExtra(EXTRA_GROUP_ID, group.getId());
        intent.putExtra(EXTRA_GROUP_NAME, group.getName());
        startActivity(intent);
    }

    private String resolveDisplayName() {
        String fullName = sessionManager.getFullName();
        return TextUtils.isEmpty(fullName) ? sessionManager.getUsername() : fullName;
    }
}
