package com.example.travelling.database.entity;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "chat_groups",
        indices = {@Index(value = {"inviteCode"}, unique = true)}
)
public class ChatGroup {
    @PrimaryKey(autoGenerate = true)
    private int id;

    private int ownerUserId;
    private String name;
    private String description;
    private String inviteCode;
    private long createdAt;

    public ChatGroup() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(int ownerUserId) { this.ownerUserId = ownerUserId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInviteCode() { return inviteCode; }
    public void setInviteCode(String inviteCode) { this.inviteCode = inviteCode; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
