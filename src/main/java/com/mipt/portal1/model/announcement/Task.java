package com.mipt.portal1.model.announcement;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
public class Task extends Announcement {
    private final String category;
    private final String paymentType;
    private final int rating;

    @Setter
    private Integer performerId;

    @Setter
    private TaskStatus status;

    public Task (Integer id, Integer authorId, String title, String description, TaskStatus status, LocalDateTime createdAt, String category, String paymentType, int rating, Integer performerId) {
        super(id, authorId, title, description, createdAt);
        this.status = status;
        this.category = category;
        this.paymentType = paymentType;
        this.rating = rating;
        this.performerId = performerId;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s — Оплата: %s | Необходимый рейтинг: %s",
                category, getTitle(), paymentType, rating);
    }

    @Override
    public String toDetailedString() {
        return String.format("[%s] %s\nСтатус: %s | Оплата: %s | Необходимый рейтинг: %s\n%s\n",
                category, getTitle(), status, paymentType, rating, getDescription());
    }
}
