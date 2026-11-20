package com.mipt.portal1.model;

public enum NewsCategory{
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
}
