package com.example.travelling.database.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "chat_group_members",
        foreignKeys = {
                @ForeignKey(entity = ChatGroup.class, parentColumns = "id", childColumns = "groupId"),
                @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "userId")
        },
        indices = {
                @Index("groupId"),
                @Index("userId"),
                @Index(value = {"groupId", "userId"}, unique = true)
        }
)
public class ChatGroupMember {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int groupId;
    private int userId;
    private String displayName;
    private long joinedAt;

    public ChatGroupMember() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getGroupId() { return groupId; }
    public void setGroupId(int groupId) { this.groupId = groupId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }
}
