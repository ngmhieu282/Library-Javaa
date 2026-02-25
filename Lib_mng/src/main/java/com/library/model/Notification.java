package com.library.model;

import java.time.LocalDateTime;

/**
 * Represents a notification for a user in the library system
 */
public class Notification {
    private int id;
    private User user;
    private String message;
    private LocalDateTime sentAt;
    private boolean readFlag;

    public Notification() {
    }

    public Notification(int id, User user, String message, LocalDateTime sentAt, boolean readFlag) {
        this.id = id;
        this.user = user;
        this.message = message;
        this.sentAt = sentAt;
        this.readFlag = readFlag;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }

    public boolean isReadFlag() {
        return readFlag;
    }

    public void setReadFlag(boolean readFlag) {
        this.readFlag = readFlag;
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", message='" + message + '\'' +
                ", sentAt=" + sentAt +
                ", readFlag=" + readFlag +
                '}';
    }
}