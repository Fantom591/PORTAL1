package com.mipt.portal1.service;

import com.mipt.portal1.model.Feed;
import com.mipt.portal1.model.FeedableTables;
import com.mipt.portal1.model.searchTools.SearchCondition;
import com.mipt.portal1.model.searchTools.Sorting;
import com.mipt.portal1.repository.PostgreSQL;

public class FeedService {
    private static final int PAGE_LIMIT = 5;
    
    public static Feed createFeed(FeedableTables tableName, boolean isAdmin, int userId, Sorting sort, SearchCondition cond) {
        return new Feed(PostgreSQL.getFirstPage(PAGE_LIMIT, tableName, isAdmin, userId, sort, cond), tableName, isAdmin, sort, cond, 1, PAGE_LIMIT);
    }
    
    public static Feed next(Feed feed, int userId) {
        if (feed == null || feed.isEmpty()) return null;
        return new Feed(PostgreSQL.getNextPage(feed.getLastNum(), PAGE_LIMIT, feed.getTableName(), feed.isAdmin(), userId, feed.getSort(), feed.getSearch()), feed.getTableName(), feed.isAdmin(), feed.getSort(), feed.getSearch(), feed.getFirstNum() + PAGE_LIMIT, feed.getLastNum() + PAGE_LIMIT);
    }
    
    public static Feed prev(Feed feed, int userId) {
        if (feed == null || feed.isEmpty()) return null;
        return new Feed(PostgreSQL.getPrevPage(feed.getFirstNum() - PAGE_LIMIT, PAGE_LIMIT, feed.getTableName(), feed.isAdmin(), userId, feed.getSort(), feed.getSearch()), feed.getTableName(), feed.isAdmin(), feed.getSort(), feed.getSearch(), feed.getFirstNum() - PAGE_LIMIT, feed.getLastNum() - PAGE_LIMIT);
    }
    
    public static boolean hasNext(Feed feed, int userId) {
        if (feed == null || feed.isEmpty()) return false;
        return PostgreSQL.hasNextPage(feed.getLastNum(), feed.getTableName(), feed.isAdmin(), userId, feed.getSort(), feed.getSearch());
    }
    
    public static boolean hasPrev(Feed feed, int userId) {
        if (feed == null || feed.isEmpty()) return false;
        return feed.getFirstNum() > 1;
    }

    public static int getCurrentPage(Feed feed) {
        if (feed == null || feed.getFirstNum() < 1) return 1;
        return (feed.getFirstNum() - 1) / PAGE_LIMIT + 1;
    }

    public static int getTotalPages(Feed feed, int userId) {
        if (feed == null) return 1;
        int total = PostgreSQL.getTotalCount(feed.getTableName(), feed.isAdmin(), userId, feed.getSearch());
        return Math.max(1, (total + PAGE_LIMIT - 1) / PAGE_LIMIT);
    }
}