package com.example.travelling.repositories;

import androidx.lifecycle.LiveData;

import com.example.travelling.database.TravelDatabase;
import com.example.travelling.database.dao.ChatGroupDao;
import com.example.travelling.database.dao.ChatGroupMemberDao;
import com.example.travelling.database.dao.ChatMessageDao;
import com.example.travelling.database.entity.ChatGroup;
import com.example.travelling.database.entity.ChatGroupMember;
import com.example.travelling.database.entity.ChatMessage;
import com.example.travelling.utils.ChatGroupUtils;

import java.util.List;

public class ChatRepository {
    private final TravelDatabase database;
    private final ChatGroupDao chatGroupDao;
    private final ChatGroupMemberDao chatGroupMemberDao;
    private final ChatMessageDao chatMessageDao;

    public ChatRepository(TravelDatabase database) {
        this.database = database;
        this.chatGroupDao = database.chatGroupDao();
        this.chatGroupMemberDao = database.chatGroupMemberDao();
        this.chatMessageDao = database.chatMessageDao();
    }

    public LiveData<List<ChatGroup>> getGroupsForUser(int userId) {
        return chatGroupDao.getGroupsForUser(userId);
    }

    public LiveData<ChatGroup> getGroupById(int groupId) {
        return chatGroupDao.getGroupById(groupId);
    }

    public LiveData<List<ChatMessage>> getMessagesForGroup(int groupId) {
        return chatMessageDao.getMessagesForGroup(groupId);
    }

    public long createGroup(int ownerUserId, String groupName, String description, String ownerDisplayName) {
        final long[] groupId = {-1L};

        database.runInTransaction(() -> {
            ChatGroup group = new ChatGroup();
            group.setOwnerUserId(ownerUserId);
            group.setName(groupName);
            group.setDescription(description);
            group.setInviteCode(generateUniqueInviteCode());
            group.setCreatedAt(System.currentTimeMillis());
            groupId[0] = chatGroupDao.insert(group);

            ChatGroupMember ownerMember = new ChatGroupMember();
            ownerMember.setGroupId((int) groupId[0]);
            ownerMember.setUserId(ownerUserId);
            ownerMember.setDisplayName(ownerDisplayName);
            ownerMember.setJoinedAt(System.currentTimeMillis());
            chatGroupMemberDao.insert(ownerMember);
        });

        return groupId[0];
    }

    public void joinGroup(String inviteCode, int userId, String displayName) {
        database.runInTransaction(() -> {
            ChatGroup group = chatGroupDao.getGroupByInviteCodeSync(inviteCode.trim().toUpperCase());
            if (group == null) {
                throw new IllegalStateException("Khong tim thay nhom voi ma moi nay.");
            }

            if (chatGroupMemberDao.getMemberSync(group.getId(), userId) != null) {
                throw new IllegalStateException("Ban da o trong nhom nay.");
            }

            ChatGroupMember member = new ChatGroupMember();
            member.setGroupId(group.getId());
            member.setUserId(userId);
            member.setDisplayName(displayName);
            member.setJoinedAt(System.currentTimeMillis());
            chatGroupMemberDao.insert(member);
        });
    }

    public void sendMessage(int groupId, int senderUserId, String senderName, String messageText) {
        database.runInTransaction(() -> {
            ChatGroup group = chatGroupDao.getGroupByIdSync(groupId);
            if (group == null) {
                throw new IllegalStateException("Khong tim thay nhom chat.");
            }

            if (chatGroupMemberDao.getMemberSync(groupId, senderUserId) == null) {
                throw new IllegalStateException("Ban khong thuoc nhom chat nay.");
            }

            ChatMessage message = new ChatMessage();
            message.setGroupId(groupId);
            message.setSenderUserId(senderUserId);
            message.setSenderName(senderName);
            message.setMessage(messageText);
            message.setCreatedAt(System.currentTimeMillis());
            chatMessageDao.insert(message);
        });
    }

    private String generateUniqueInviteCode() {
        String inviteCode = ChatGroupUtils.generateInviteCode();
        while (chatGroupDao.getGroupByInviteCodeSync(inviteCode) != null) {
            inviteCode = ChatGroupUtils.generateInviteCode();
        }
        return inviteCode;
    }
}
