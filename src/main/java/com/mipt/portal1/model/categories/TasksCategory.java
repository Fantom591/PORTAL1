package com.mipt.portal1.model.categories;

import java.util.ArrayList;
import java.util.List;

public enum TasksCategory {
    STUDY("учёба"),
    FOOD("еда"),
    HELP("помощь"),
    REPAIR("ремонт");
    
    String name;
    TasksCategory(String name) {
        this.name = name;
    }
    
    public String getName() {
        return name;
    }
    
    public static TasksCategory getFromDB(String key) {
        for (TasksCategory c : values()) {
            if (c.name.equals(key)) {
                return c;
            }
        }
        return null;
    }
    public static List<String> getAll(){
        List<String> list=new ArrayList<>();
        for (TasksCategory c : values()) {
            System.out.println(c.name);
            list.add(c.name);
        }
        return list;
    }
}


