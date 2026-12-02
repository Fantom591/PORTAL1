package com.mipt.portal1.service;

import com.mipt.portal1.model.searchTools.SearchCondition;
import com.mipt.portal1.model.searchTools.Sorting;
import com.mipt.portal1.repository.PostgreSQL;
import com.mipt.portal1.model.FeedableTables;
import com.mipt.portal1.model.Feed;

public class FeedService {
    private static final int PAGE_LIMIT = 5;

    public static Feed createFeed(FeedableTables tableName, boolean isAdmin, int userId,Sorting sort,SearchCondition cond) {
        return new Feed(PostgreSQL.getFirstPage(PAGE_LIMIT, tableName, isAdmin, userId,sort,cond), tableName, isAdmin,sort,cond);
    }

    public static Feed next(Feed feed, int userId) {
        if (feed == null || feed.isEmpty()) return null;
        return new Feed(PostgreSQL.getNextPage(feed.getLastId(), PAGE_LIMIT, feed.getTableName(), feed.isAdmin(), userId,feed.getSort(),feed.getSearch()), feed.getTableName(), feed.isAdmin(),feed.getSort(),feed.getSearch());
    }

    public static Feed prev(Feed feed, int userId) {
        if (feed == null || feed.isEmpty()) return null;
        return new Feed(PostgreSQL.getPrevPage(feed.getFirstId(), PAGE_LIMIT, feed.getTableName(), feed.isAdmin(), userId,feed.getSort(),feed.getSearch()), feed.getTableName(), feed.isAdmin(),feed.getSort(),feed.getSearch());
    }

    public static boolean hasNext(Feed feed, int userId) {
        if (feed == null || feed.isEmpty()) return false;
        return PostgreSQL.hasNextPage(feed.getLastId(), feed.getTableName(), feed.isAdmin(), userId,feed.getSort(),feed.getSearch());
    }

    public static boolean hasPrev(Feed feed, int userId) {
        if (feed == null || feed.isEmpty()) return false;
        return PostgreSQL.hasPrevPage(feed.getFirstId(), feed.getTableName(), feed.isAdmin(), userId,feed.getSort(),feed.getSearch());
    }
}