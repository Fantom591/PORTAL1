package com.mipt.portal1.model.announcement;

import java.time.LocalDateTime;

public abstract class Announcement {
    private final Integer id;
    private final Integer authorId;
    private final String title;
    private final String description;
    private final LocalDateTime createdAt;

    public Announcement(Integer id, Integer authorId, String title, String description, LocalDateTime createdAt) {
        this.id = id;
        this.authorId = authorId;
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
    }

    @Override
    public abstract String toString();

    public abstract String toDetailedString();

    public Integer getAuthorId() {
        return authorId;
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
