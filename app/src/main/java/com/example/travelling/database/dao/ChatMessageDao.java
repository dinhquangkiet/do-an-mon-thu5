package com.example.travelling.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.travelling.database.entity.ChatMessage;

import java.util.List;

@Dao
public interface ChatMessageDao {
    @Insert
    long insert(ChatMessage message);

    @Query("SELECT * FROM chat_messages WHERE groupId = :groupId ORDER BY createdAt ASC")
    LiveData<List<ChatMessage>> getMessagesForGroup(int groupId);
}
