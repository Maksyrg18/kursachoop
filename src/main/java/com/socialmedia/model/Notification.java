package com.socialmedia.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum Type {
        NEW_FOLLOWER,
        POST_LIKE,
        NEW_COMMENT,

    }

    private final String id;
    private Type type;
    private String message;
    private UUID sourceUserId;
    private UUID targetId; // postId or commentId
    private LocalDateTime timestamp;
    private boolean read;

    public Notification(Type type, String message, UUID sourceUserId, UUID targetId) {
        this.id = UUID.randomUUID().toString();
        this.type = type;
        this.message = message;
        this.sourceUserId = sourceUserId;
        this.targetId = targetId;
        this.timestamp = LocalDateTime.now();
        this.read = false;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s",
                type,
                timestamp.format(DateTimeFormatter.ofPattern("HH:mm")),
                message);
    }


    public String getId() { return id; }
    public Type getType() { return type; }
    public String getMessage() { return message; }
    public UUID getSourceUserId() { return sourceUserId; }
    public UUID getTargetId() { return targetId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public boolean isRead() { return read; }
    public void markAsRead() { this.read = true; }
}