package com.mipt.portal1.model.announcement;

import com.mipt.portal1.model.categories.NewsCategory;
import com.mipt.portal1.model.Feedable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public abstract class Announcement implements Feedable {
    private final Integer id;
    private final Integer authorId;
    private final String title;
    private final String description;
    private final LocalDateTime createdAt;

    @Override
    public abstract String toString();
}
