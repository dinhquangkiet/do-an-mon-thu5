package com.example.travelling.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.travelling.database.entity.ChatGroupMember;

import java.util.List;

@Dao
public interface ChatGroupMemberDao {
    @Insert
    long insert(ChatGroupMember member);

    @Query("SELECT * FROM chat_group_members WHERE groupId = :groupId AND userId = :userId LIMIT 1")
    ChatGroupMember getMemberSync(int groupId, int userId);

    @Query("SELECT * FROM chat_group_members WHERE groupId = :groupId ORDER BY joinedAt ASC")
    List<ChatGroupMember> getMembersForGroupSync(int groupId);
}
