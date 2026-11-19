package com.mipt.portal1.service;

import com.mipt.portal1.repository.PostgreSQL;
import com.mipt.portal1.model.AnnouncementTableName;
import com.mipt.portal1.model.Feed;

public class FeedService {
    private static final int PAGE_LIMIT = 5;

    public static Feed createFeed(AnnouncementTableName tableName,boolean isAdmin){
        return new Feed(PostgreSQL.getFirstPage(PAGE_LIMIT, tableName,isAdmin), tableName,isAdmin);
    }

    public static Feed next(Feed feed){
        if (feed == null || feed.isEmpty()) return null;
        return new Feed(PostgreSQL.getNextPage(feed.getLastId(), PAGE_LIMIT, feed.getTableName(),feed.isAdmin()), feed.getTableName(),feed.isAdmin());
    }

    public static Feed prev(Feed feed){
        if (feed == null || feed.isEmpty()) return null;
        return new Feed(PostgreSQL.getPrevPage(feed.getFirstId(), PAGE_LIMIT, feed.getTableName(),feed.isAdmin()), feed.getTableName(),feed.isAdmin());
    }

    public static boolean hasNext(Feed feed){
        if (feed == null || feed.isEmpty()) return false;
        return PostgreSQL.hasNextPage(feed.getLastId(), feed.getTableName(),feed.isAdmin());
    }

    public static boolean hasPrev(Feed feed){
        if (feed == null || feed.isEmpty()) return false;
        return PostgreSQL.hasPrevPage(feed.getFirstId(), feed.getTableName(),feed.isAdmin());
    }
}
