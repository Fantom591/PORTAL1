package com.mipt.portal1.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@AllArgsConstructor
@Getter
public class Review implements Feedable{
    private final Integer id;
    private final Integer fromUserId;
    private final Integer toUserId;
    private final ReviewCategory category;
    private final Integer announcementId;
    private final Integer mark;
    private final Integer ratingDelta;
    private final String comment;
    private final LocalDateTime createdAt;

    @Override
    public String toString() {
        return String.format("[%s #%d] Оценка: %d/5 (%+d токенов)",
                category, announcementId, mark, ratingDelta);
    }

    public String toDetailedString() {
        DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        return String.format("[%s #%d] Оценка: %d/5 (%+d токенов)\nОтзыв: %s%s\n",
                category, announcementId, mark, ratingDelta, (comment == null || comment.isBlank()) ? "Без комментария" : comment, "\nДата: " + createdAt.format(FORMATTER));
    }
}