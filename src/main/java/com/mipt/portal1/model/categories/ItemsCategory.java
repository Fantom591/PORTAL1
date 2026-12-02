package com.mipt.portal1.model.categories;

import java.util.ArrayList;
import java.util.List;

public enum ItemsCategory {
    GAMES("игры"),
    STUDY("учёба"),
    SPORT("спорт"),
    TOOLS("инструменты"),
    MUSIC("музыка"),
    TECHNIQUE("техника");
    String name;
    
    ItemsCategory(String name) {
        this.name = name;
    }
    
    public String getName() {
        return name;
    }
    
    public static ItemsCategory getFromDB(String key) {
        for (ItemsCategory c : values()) {
            if (c.name.equals(key)) {
                return c;
            }
        }
        return null;
    }
    public static List<String> getAll(){
        List<String> list=new ArrayList<>();
        for (ItemsCategory c : values()) {
            System.out.println(c.name);
            list.add(c.name);
        }
        return list;
    }
}
