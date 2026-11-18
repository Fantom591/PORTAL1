package com.mipt.portal1.model;

import com.mipt.portal1.model.announcement.Announcement;

import java.util.List;

public class Feed {
  private final List<Announcement> announcements;
  private final AnnouncementTableName tableName;
  private final boolean isAdmin;

  public Feed(List<Announcement> announcements, AnnouncementTableName tableNames, boolean isAdmin) {
    this.announcements = List.copyOf(announcements);
    this.tableName = tableNames;
    this.isAdmin = isAdmin;
  }

  @Override
  public String toString() {
    if (isEmpty()) return "На странице нет объявлений";
    StringBuilder stringBuilder = new StringBuilder();
    int i = 1;
    for (Announcement announcement : announcements) {
      stringBuilder.append(i + " - " + announcement.toString()).append("\n");
      i++;
    }
    return stringBuilder.toString();
  }

  public boolean isEmpty() {
    return announcements.isEmpty();
  }

  public int getFirstId() {
    return isEmpty() ? -1 : announcements.get(0).getId();
  }

  public int getLastId() {
    return isEmpty() ? -1 : announcements.get(announcements.size() - 1).getId();
  }

  public AnnouncementTableName getTableName() {
    return tableName;
  }
  public int getId(int num){
      return announcements.get(num-1).getId();
  }
  public boolean isAdmin() {
    return isAdmin;
  }
}
