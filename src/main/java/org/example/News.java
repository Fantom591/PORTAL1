package org.example;

public class News extends Announcement {
    public News(String id, String authorId, String title, String description) {
        super(id, authorId, title, description);
    }

    @Override
    public String toString() {
        return String.format("%s", title);
    }

    @Override
    public String toDetailedString() {
        return String.format("%s\n%s\nОпубликовано: %s\n",
                title, description, createdAt);
    }
}
