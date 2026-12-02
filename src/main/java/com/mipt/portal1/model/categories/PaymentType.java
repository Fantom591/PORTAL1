package com.mipt.portal1.model.categories;

import java.util.ArrayList;
import java.util.List;

public enum PaymentType {
    Cash("платно"),
    Barter("бартер"),
    Free("бесплатно");
    
    String name;
    
    PaymentType(String name) {
        this.name = name;
    }
    
    public String getName() {
        return name;
    }
    
    public static PaymentType getFromDB(String key) {
        for (PaymentType c : values()) {
            if (c.name.equals(key)) {
                return c;
            }
        }
        return null;
    }
    public static List<String> getAll(){
        List<String> list=new ArrayList<>();
        for (PaymentType c : values()) {
            System.out.println(c.name);
            list.add(c.name);
        }
        return list;
    }
}
