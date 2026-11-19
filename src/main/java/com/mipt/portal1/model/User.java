package com.mipt.portal1.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class User {
    private int ID;
    private String email;
    private String name;
    private String description;
    private int roomNum;
    private String contact;
    private float rating = 3;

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

