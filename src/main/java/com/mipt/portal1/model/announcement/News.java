package com.mipt.portal1.model.announcement;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class News extends Announcement {
    public News(Integer id, Integer authorId, String title, String description, LocalDateTime createdAt) {
        super(id, authorId, title, description, createdAt);
    }

    @Override
    public String toString() {
        return String.format("%s", getTitle(), "\n");
    }

    @Override
    public String toDetailedString() {
        return String.format("%s\n%s\nОпубликовано: %s\n",
                getTitle(), getDescription(), getCreatedAt());
    }
}
