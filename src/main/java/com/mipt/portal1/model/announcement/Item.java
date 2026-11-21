package com.mipt.portal1.model.announcement;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
public class Item extends Announcement {
    private final String rentCondition;
    private final String location;

    @Setter
    private Integer takerId;

    @Setter
    private ItemStatus status;

    public Item(Integer id, Integer authorId, String title, String description, ItemStatus status, LocalDateTime createdAt, String rentCondition, String location, Integer takerId) {
        super(id, authorId, title, description, createdAt);
        this.rentCondition = rentCondition;
        this.location = location;
        this.status = status;
        this.takerId = takerId;
    }

    @Override
    public String toString() {
        return String.format("%s — Условия: %s (Локация: %s)",
                this.getTitle(), rentCondition, location);
    }

    @Override
    public String toDetailedString() {
        return String.format("%s\nСтатус: %s\nУсловия: %s | Где забрать: %s\n%s\n",
                getTitle(), status, rentCondition, location, getDescription());
    }
}
