package com.mipt.portal1.model;

public class Notification {
    private final Integer id;
    private final  Integer userId;
    private final  String title;
    private final  String message;
    private String status;

    public Notification (Integer id, Integer userId, String title, String message, String status) {
        this.id = id;
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s\n",
                status, title);
    }

    public String toDetailedString() {
        return String.format("[%s] %s\n %s \n",
                status, title, message);
    }

    public void markAsRead(){
        this.status = "Прочитано";
    }

    public Integer getUserId() {
        return userId;
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getStatus() {
        return status;
    }
}