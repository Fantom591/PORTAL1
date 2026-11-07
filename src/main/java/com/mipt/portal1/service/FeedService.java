package com.mipt.portal1.service;

import com.mipt.portal1.model.AnnouncementTableName;
import com.mipt.portal1.model.Feed;
import com.mipt.portal1.repository.PostgreSQL;

public class FeedService {
    private static final int PAGE_LIMIT = 5;

    public static Feed createFeed(AnnouncementTableName tableName) {
        return new Feed(PostgreSQL.getFirstPage(PAGE_LIMIT, tableName), tableName);
    }

    public static Feed next(Feed feed) {
        if (feed == null || feed.isEmpty()) return null;
        return new Feed(PostgreSQL.getNextPage(feed.getLastId(), PAGE_LIMIT, feed.getTableName()), feed.getTableName());
    }

    public static Feed prev(Feed feed) {
        if (feed == null || feed.isEmpty()) return null;
        return new Feed(PostgreSQL.getPrevPage(feed.getFirstId(), PAGE_LIMIT, feed.getTableName()), feed.getTableName());
    }

    public static boolean hasNext(Feed feed) {
        if (feed == null || feed.isEmpty()) return false;
        return PostgreSQL.hasNextPage(feed.getLastId(), feed.getTableName());
    }

    public static boolean hasPrev(Feed feed) {
        if (feed == null || feed.isEmpty()) return false;
        return PostgreSQL.hasPrevPage(feed.getFirstId(), feed.getTableName());
    }
}
