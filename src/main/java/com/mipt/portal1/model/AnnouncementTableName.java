package com.mipt.portal1.model;

public enum AnnouncementTableName {
    ITEMS("items"),
    NEWS("news"),
    TASKS("tasks");

    private final String tableName;

    AnnouncementTableName(String tableName) {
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
