package com.mipt.portal1.model.categories;

import java.util.ArrayList;
import java.util.List;

public enum RentCondition {
    SELL("продажа"),
    RENT("аренда"),
    FREE("даром");
    
    String name;
    RentCondition(String name) {
        this.name = name;
    }
    
    public String getName() {
        return name;
    }
    
    public static RentCondition getFromDB(String key) {
        for (RentCondition c : values()) {
            if (c.name.equals(key)) {
                return c;
            }
        }
        return null;
    }
    public static List<String> getAll(){
        List<String> list=new ArrayList<>();
        for (RentCondition c : values()) {
            System.out.println(c.name);
            list.add(c.name);
        }
        return list;
    }
}

