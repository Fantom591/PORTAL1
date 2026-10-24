package com.mipt.portal1.service;

public class TasksService extends Announcement {
    private String category;
    private String paymentType;
    private int rating;

    public TasksService(String id, String authorId, String title, String description, String category, String paymentType, int rating) {
        super(id, authorId, title, description);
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
