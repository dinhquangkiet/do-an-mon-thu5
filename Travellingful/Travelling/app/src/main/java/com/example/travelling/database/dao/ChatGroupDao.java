package com.example.travelling.database.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.travelling.database.entity.ChatGroup;

import java.util.List;

@Dao
public interface ChatGroupDao {
    @Insert
    long insert(ChatGroup group);

    @Update
    void update(ChatGroup group);

    @Query("SELECT chat_groups.* FROM chat_groups " +
            "INNER JOIN chat_group_members ON chat_group_members.groupId = chat_groups.id " +
            "LEFT JOIN chat_messages ON chat_messages.groupId = chat_groups.id " +
            "WHERE chat_group_members.userId = :userId " +
            "GROUP BY chat_groups.id " +
            "ORDER BY COALESCE(MAX(chat_messages.createdAt), chat_groups.createdAt) DESC")
    LiveData<List<ChatGroup>> getGroupsForUser(int userId);

    @Query("SELECT * FROM chat_groups WHERE id = :groupId LIMIT 1")
    LiveData<ChatGroup> getGroupById(int groupId);

    @Query("SELECT chat_groups.* FROM chat_groups " +
            "INNER JOIN chat_group_members ON chat_group_members.groupId = chat_groups.id " +
            "WHERE chat_groups.id = :groupId AND chat_group_members.userId = :userId " +
            "LIMIT 1")
    LiveData<ChatGroup> getGroupForUser(int groupId, int userId);

    @Query("SELECT * FROM chat_groups WHERE id = :groupId LIMIT 1")
    ChatGroup getGroupByIdSync(int groupId);

    @Query("SELECT * FROM chat_groups WHERE inviteCode = :inviteCode LIMIT 1")
    ChatGroup getGroupByInviteCodeSync(String inviteCode);
}
