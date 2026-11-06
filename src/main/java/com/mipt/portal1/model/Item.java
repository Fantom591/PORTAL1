package com.mipt.portal1.model;

import java.time.LocalDateTime;

public class Item extends Announcement {
    private String rentCondition;
    private String location;

    public Item(String id, String authorId, String title, String description, String status, LocalDateTime createdAt, String rentCondition, String location) {
        super(id, authorId, title, description, status, createdAt);
        this.rentCondition = rentCondition;
        this.location = location;
    }

    @Override
    public String toString() {
        return String.format("%s — Условия: %s (Локация: %s)",
                title, rentCondition, location);
    }

    @Override
    public String toDetailedString() {
        return String.format("%s\nСтатус: %s\nУсловия: %s | Где забрать: %s\n%s\n",
                title, status, rentCondition, location, description);
    }
}
