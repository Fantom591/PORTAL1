package com.mipt.portal1.model;

import java.time.LocalDateTime;

public class Task extends Announcement {
    protected String category;
    protected String paymentType;
    protected int rating;

    public Task (String id, String authorId, String title, String description, String status, LocalDateTime createdAt, String category, String paymentType, int rating) {
        super(id, authorId, title, description, status, createdAt);
        this.category = category;
        this.paymentType = paymentType;
        this.rating = rating;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s — Оплата: %s | Необходимый рейтинг: %s",
                category, title, paymentType, rating);
    }

    @Override
    public String toDetailedString() {
        return String.format("[%s] %s\n | Оплата: %s | Необходимый рейтинг: %s\n%s\n",
                category, title, paymentType, rating, description);
    }
}
