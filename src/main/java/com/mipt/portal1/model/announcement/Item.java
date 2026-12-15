package com.mipt.portal1.model.announcement;

import com.mipt.portal1.model.categories.ItemsCategory;
import com.mipt.portal1.model.categories.RentCondition;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
public class Item extends Announcement {
    private final RentCondition rentCondition;
    private final String location;
    private final ItemsCategory category;
    private final int rating;
    @Setter
    private Integer takerId;

    @Setter
    private ItemStatus status;

    public Item(Integer id, Integer authorId, String title, String description, ItemStatus status, LocalDateTime createdAt, RentCondition rentCondition, String location, Integer takerId, ItemsCategory category,int rating) {
        super(id, authorId, title, description, createdAt);
        this.rentCondition = rentCondition;
        this.location = location;
        this.status = status;
        this.takerId = takerId;
        this.category=category;
        this.rating=rating;
    }

    @Override
    public String toString() {
        return String.format("%s — Условия: %s (Локация: %s) Необходимый рейтинг %s",
                this.getTitle(), rentCondition.getName(), location,rating);
    }

    @Override
    public String toDetailedString() {
        return String.format("%s\nСтатус: %s\nУсловия: %s Необходимый рейтинг %s| Где забрать: %s\n%s\n",
                getTitle(), status, rentCondition.getName(),rating, location, getDescription());
    }
}
