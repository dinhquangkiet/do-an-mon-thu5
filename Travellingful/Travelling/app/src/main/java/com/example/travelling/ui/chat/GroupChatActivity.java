package com.example.travelling.ui.chat;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.travelling.R;
import com.example.travelling.adapters.ChatMessageAdapter;
import com.example.travelling.database.entity.ChatGroup;
import com.example.travelling.utils.SessionManager;
import com.example.travelling.viewmodels.ChatViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class GroupChatActivity extends AppCompatActivity {
    private MaterialToolbar toolbar;
    private TextView textGroupDescription;
    private TextView textInviteCode;
    private RecyclerView recyclerViewMessages;
    private TextInputEditText editMessage;
    private MaterialButton btnSendMessage;

    private SessionManager sessionManager;
    private ChatViewModel chatViewModel;
    private ChatMessageAdapter adapter;
    private int groupId;
    private String currentInviteCode = "";
    private boolean messagesObserverAttached = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_chat);

        groupId = getIntent().getIntExtra(ChatGroupsActivity.EXTRA_GROUP_ID, -1);
        if (groupId == -1) {
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupSession();
        setupViewModel();
        setupRecyclerView();
        setupClickListeners();
        observeGroup();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        textGroupDescription = findViewById(R.id.textGroupDescription);
        textInviteCode = findViewById(R.id.textInviteCode);
        recyclerViewMessages = findViewById(R.id.recyclerViewMessages);
        editMessage = findViewById(R.id.editMessage);
        btnSendMessage = findViewById(R.id.btnSendMessage);
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getIntent().getStringExtra(ChatGroupsActivity.EXTRA_GROUP_NAME));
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
        adapter = new ChatMessageAdapter(this, sessionManager.getUserId());
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        recyclerViewMessages.setLayoutManager(layoutManager);
        recyclerViewMessages.setAdapter(adapter);
    }

    private void setupClickListeners() {
        btnSendMessage.setOnClickListener(v -> sendMessage());
        textInviteCode.setOnClickListener(v -> copyInviteCode());
    }

    private void observeGroup() {
        chatViewModel.getGroupForUser(groupId, sessionManager.getUserId()).observe(this, group -> {
            if (group == null) {
                Toast.makeText(this, "Ban khong thuoc nhom nay.", Toast.LENGTH_LONG).show();
                finish();
                return;
            }
            bindGroupInfo(group);
            if (!messagesObserverAttached) {
                observeMessages();
                messagesObserverAttached = true;
            }
        });
    }

    private void bindGroupInfo(ChatGroup group) {
        if (group == null) {
            return;
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(group.getName());
        }
        textGroupDescription.setText(
                group.getDescription() == null || group.getDescription().trim().isEmpty()
                        ? "Nhom chat rieng cho thanh vien da tham gia."
                        : group.getDescription()
        );
        currentInviteCode = group.getInviteCode();
        textInviteCode.setText("Ma moi nhom: " + group.getInviteCode());
    }

    private void observeMessages() {
        chatViewModel.getMessagesForGroup(groupId).observe(this, messages -> {
            adapter.updateData(messages);
            if (messages != null && !messages.isEmpty()) {
                recyclerViewMessages.scrollToPosition(messages.size() - 1);
            }
        });
    }

    private void sendMessage() {
        String messageText = String.valueOf(editMessage.getText()).trim();
        if (TextUtils.isEmpty(messageText)) {
            return;
        }

        btnSendMessage.setEnabled(false);
        chatViewModel.sendMessage(
                groupId,
                sessionManager.getUserId(),
                resolveDisplayName(),
                messageText,
                new ChatViewModel.OnActionListener() {
                    @Override
                    public void onSuccess() {
                        runOnUiThread(() -> {
                            btnSendMessage.setEnabled(true);
                            editMessage.setText("");
                        });
                    }

                    @Override
                    public void onError(String error) {
                        runOnUiThread(() -> {
                            btnSendMessage.setEnabled(true);
                            Toast.makeText(GroupChatActivity.this, error, Toast.LENGTH_LONG).show();
                        });
                    }
                }
        );
    }

    private String resolveDisplayName() {
        String fullName = sessionManager.getFullName();
        return TextUtils.isEmpty(fullName) ? sessionManager.getUsername() : fullName;
    }

    private void copyInviteCode() {
        if (TextUtils.isEmpty(currentInviteCode)) {
            return;
        }
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) {
            return;
        }
        clipboard.setPrimaryClip(ClipData.newPlainText("group_invite_code", currentInviteCode));
        Toast.makeText(this, "Da sao chep ma moi", Toast.LENGTH_SHORT).show();
    }
}
