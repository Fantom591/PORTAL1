package com.mipt.portal1.model;

import java.time.LocalDateTime;

public abstract class Announcement {
    protected String id;
    protected String authorId;
    protected String title;
    protected String description;
    protected String status;
    protected LocalDateTime createdAt;

    public Announcement(String id, String authorId, String title, String description, String status, LocalDateTime createdAt) {
        this.id = id;
        this.authorId = authorId;
        this.title = title;
        this.description = description;
        this.createdAt = createdAt;
        this.status = status;
    }

    @Override
    public abstract String toString();

    public abstract String toDetailedString();
}
