package com.mipt.portal1.model;

import java.time.LocalDateTime;

public class News extends Announcement {
    public News(String id, String authorId, String title, String description, String status, LocalDateTime createdAt) {
        super(id, authorId, title, description, status, createdAt);
    }

    @Override
    public String toString() {
        return String.format("%s", title);
    }

    @Override
    public String toDetailedString() {
        return String.format("%s\n%s\nОпубликовано: %s\n",
                title, description, createdAt);
    }
}
