package com.mipt.portal1.model.announcement;

import com.mipt.portal1.model.categories.NewsCategory;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
public class News extends Announcement {
    
    private final NewsCategory category;
    public News(Integer id, Integer authorId, String title, String description, LocalDateTime createdAt, NewsCategory category) {
        super(id, authorId, title, description, createdAt);
        this.category=category;
        
    }
    
    @Override
    public String toString() {
        return String.format("%s", getTitle(), "\n");
    }

    @Override
    public String toDetailedString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        String formattedCreatedAt = getCreatedAt().format(formatter);
        return String.format("%s\n%s\nОпубликовано: %s\n",
                getTitle(), getDescription(), formattedCreatedAt);
    }
}
