package com.mipt.portal1.model;

public enum FeedableTables {
    ITEMS("items"),
    NEWS("news"),
    TASKS("tasks"),
    NOTIFICATIONS("notifications"),
    REVIEWS("reviews");

    private final String tableName;

    FeedableTables(String tableName) {
        this.tableName = tableName;
    }

    public String getTableName() {
        return tableName;
    }

    @Override
    public String toString() {
        return tableName;
    }
}
