package com.mipt.portal1.model;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Notification implements Feedable {
    private final Integer id;
    private final  Integer userId;
    private final  String title;
    private final  String message;
    private String status;

    @Override
    public String toString() {
        return String.format("[%s] %s\n",
                status, title);
    }

    @Override
    public String toDetailedString() {
        return String.format("[%s] %s\n %s \n",
                status, title, message);
    }

    public void markAsRead(){
        this.status = "Прочитано";
    }
}