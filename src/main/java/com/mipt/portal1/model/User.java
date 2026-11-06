package com.mipt.portal1.model;

public class User {
    private int ID;
    private String email;
    private String name;
    private String description;
    private int roomNum;
    private String contact;
    private float rating = 3;

    public User(int id, String name, String email, String description, int roomNum, String contact, int rating) {
        this.ID = id;
        this.email = email;
        this.name = name;
        this.description = description;
        this.roomNum = roomNum;
        this.contact = contact;
        this.rating = rating;

    }

    public User() {
    }

    public int getID() {
        return ID;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getRoomNum() {
        return roomNum;
    }

    public String getContact() {
        return contact;
    }

    public String getEmail() {
        return email;
    }

    public float getRating() {
        return rating;
    }

    @Override
    public String toString() {
        return (
            "ID:          " + String.valueOf(ID) + "\n" +
                "Email:       " + email + "\n" +
                "Name:        " + name + "\n" +
                "Description: " + description + "\n" +
                "RoomNum:     " + String.valueOf(roomNum) + "\n" +
                "Contact:     " + contact + "\n" +
                "Rating:      " + String.valueOf(rating) + "\n"
        );
    }
}

