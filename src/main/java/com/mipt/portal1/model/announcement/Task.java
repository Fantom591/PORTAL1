package com.mipt.portal1.model.announcement;

import com.mipt.portal1.model.categories.PaymentType;
import com.mipt.portal1.model.categories.TasksCategory;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
public class Task extends Announcement {
    private final PaymentType paymentType;
    private final int rating;
    private final TasksCategory category;
    @Setter
    private Integer performerId;

    @Setter
    private TaskStatus status;

    public Task (Integer id, Integer authorId, String title, String description, TaskStatus status, LocalDateTime createdAt, TasksCategory category, PaymentType paymentType, int rating, Integer performerId) {
        super(id, authorId, title, description, createdAt);
        this.category=category;
        this.status = status;
        this.paymentType = paymentType;
        this.rating = rating;
        this.performerId = performerId;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s — Оплата: %s | Необходимый рейтинг: %s",
                category.getName(), getTitle(), paymentType.getName(), rating);
    }

    @Override
    public String toDetailedString() {
        return String.format("[%s] %s\nСтатус: %s | Оплата: %s | Необходимый рейтинг: %s\n%s\n",
                category.getName(), getTitle(), status, paymentType.getName(), rating, getDescription());
    }
}
