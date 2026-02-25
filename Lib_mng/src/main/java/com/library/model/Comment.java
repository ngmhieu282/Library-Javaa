package com.library.model;

import java.time.LocalDateTime;

/**
 * Represents a comment on a book in the library system
 */
public class Comment {
    private int id;
    private User user;
    private Book book;
    private String content;
    private LocalDateTime createdAt;

    public Comment() {
    }

    public Comment(int id, User user, Book book, String content, LocalDateTime createdAt) {
        this.id = id;
        this.user = user;
        this.book = book;
        this.content = content;
        this.createdAt = createdAt;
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

    public Book getBook() {
        return book;
    }

    public void setBook(Book book) {
        this.book = book;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Comment{" +
                "id=" + id +
                ", user=" + (user != null ? user.getUsername() : "null") +
                ", book=" + (book != null ? book.getTitle() : "null") +
                ", content='" + content + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}