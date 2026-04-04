package com.example.travelling.viewmodels;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.entity.ChatGroup;
import com.example.travelling.database.entity.ChatMessage;
import com.example.travelling.repositories.ChatRepository;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatViewModel extends AndroidViewModel {
    private final ChatRepository repository;
    private final ExecutorService executor;

    public ChatViewModel(@NonNull Application application) {
        super(application);
        TravelDatabase database = TravelDatabase.getDatabase(application);
        repository = new ChatRepository(database);
        executor = Executors.newFixedThreadPool(2);
    }

    public LiveData<List<ChatGroup>> getGroupsForUser(int userId) {
        return repository.getGroupsForUser(userId);
    }

    public LiveData<ChatGroup> getGroupById(int groupId) {
        return repository.getGroupById(groupId);
    }

    public LiveData<ChatGroup> getGroupForUser(int groupId, int userId) {
        return repository.getGroupForUser(groupId, userId);
    }

    public LiveData<List<ChatMessage>> getMessagesForGroup(int groupId) {
        return repository.getMessagesForGroup(groupId);
    }

    public void createGroup(String groupName, String description, int ownerUserId, String ownerDisplayName, OnGroupChangedListener listener) {
        executor.execute(() -> {
            try {
                long groupId = repository.createGroup(ownerUserId, groupName, description, ownerDisplayName);
                if (listener != null) {
                    listener.onSuccess(groupId);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    public void joinGroup(String inviteCode, int userId, String displayName, OnGroupChangedListener listener) {
        executor.execute(() -> {
            try {
                int groupId = repository.joinGroup(inviteCode, userId, displayName);
                if (listener != null) {
                    listener.onSuccess(groupId);
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    public void sendMessage(int groupId, int senderUserId, String senderName, String messageText, OnActionListener listener) {
        executor.execute(() -> {
            try {
                repository.sendMessage(groupId, senderUserId, senderName, messageText);
                if (listener != null) {
                    listener.onSuccess();
                }
            } catch (Exception e) {
                if (listener != null) {
                    listener.onError(e.getMessage());
                }
            }
        });
    }

    public interface OnActionListener {
        void onSuccess();
        void onError(String error);
    }

    public interface OnGroupChangedListener {
        void onSuccess(long groupId);
        void onError(String error);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        if (!executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
