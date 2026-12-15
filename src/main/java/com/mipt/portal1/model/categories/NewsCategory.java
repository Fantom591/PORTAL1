package com.mipt.portal1.model.categories;

import java.util.ArrayList;
import java.util.List;

public enum NewsCategory {
  GAMES("игры"),
  STUDY("учёба"),
  SPORT("спорт"),
  ENTERTAINMENT("развлечение");
  String name;

  NewsCategory(String name) {
    this.name = name;
  }

  public String getName() {
    return name;
  }
  
  public static NewsCategory getFromDB(String key) {
    for (NewsCategory c : values()) {
      if (c.name.equals(key)) {
        return c;
      }
    }
    return null;
  }
  public static List<String> getAll(){
    List<String> list=new ArrayList<>();
    for (NewsCategory c : values()) {
      System.out.println(c.name);
      list.add(c.name);
    }
    return list;
  }
  
}
