package com.mipt.portal1.model;

import com.mipt.portal1.model.announcement.Announcement;
import com.mipt.portal1.model.searchTools.SearchCondition;
import com.mipt.portal1.model.searchTools.Sorting;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

public class Feed {
  private final List<Feedable> announcements;
  private final FeedableTables tableName;
  private final boolean isAdmin;
  @Getter
  private int lastNum;
  @Getter
  private int firstNum;
  @Setter
  @Getter
  Sorting sort=new Sorting();
  @Setter
  @Getter
  SearchCondition search=new SearchCondition();
  
  public Feed(List<Feedable> announcements, FeedableTables tableNames, boolean isAdmin,Sorting sort,SearchCondition search,int firstNum,int lastNum) {
    this.announcements = List.copyOf(announcements);
    this.tableName = tableNames;
    this.isAdmin = isAdmin;
    this.sort=sort;
    this.search=search;
    this.lastNum=lastNum;
    this.firstNum=firstNum;
  }
  
  @Override
  public String toString() {
    if (isEmpty()) return "На странице нет объявлений";
    StringBuilder stringBuilder = new StringBuilder();
    int i = 1;
    for (Feedable announcement : announcements) {
      stringBuilder.append(i + " - " + announcement.toString()).append("\n");
      i++;
    }
    return stringBuilder.toString();
  }

  public boolean isEmpty() {
    return announcements.isEmpty();
  }

  public int getFirstId() {
    return isEmpty() ? -1 : announcements.getFirst().getId();
  }

  public int getLastId() {
    return isEmpty() ? -1 : announcements.getLast().getId();
  }

  public int getAnnouncementsLength() {
      return announcements.size();
  }

  public Feedable getAnnouncement(int num){
      return isEmpty() ? null : announcements.get(num - 1);
  }

  public int getId(int num){
      return announcements.get(num-1).getId();
  }

  public FeedableTables getTableName() {
      return tableName;
  }

  public boolean isAdmin() {
    return isAdmin;
  }
}
