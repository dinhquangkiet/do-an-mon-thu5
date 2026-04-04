package com.example.travelling.database.entity;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "chat_messages",
        foreignKeys = {
                @ForeignKey(entity = ChatGroup.class, parentColumns = "id", childColumns = "groupId"),
                @ForeignKey(entity = User.class, parentColumns = "id", childColumns = "senderUserId")
        },
        indices = {@Index("groupId"), @Index("senderUserId")}
)
public class ChatMessage {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int groupId;
    private int senderUserId;
    private String senderName;
    private String message;
    private long createdAt;

    public ChatMessage() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getGroupId() { return groupId; }
    public void setGroupId(int groupId) { this.groupId = groupId; }

    public int getSenderUserId() { return senderUserId; }
    public void setSenderUserId(int senderUserId) { this.senderUserId = senderUserId; }

    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
