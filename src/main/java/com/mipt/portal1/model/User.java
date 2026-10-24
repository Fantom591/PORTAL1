package com.mipt.portal1.model;

public class User {
    private static int Nid = 0;//берётся из БД
    private int ID;
    private String email;
    private String passwordHash;
    private String name;
    private String description;
    private int roomNum;
    private String contact;
    private float rating=3;

    public User(String name, String description, int roomNum, String contact, String email, String password) {
        this.ID=Nid;
        Nid++;
        this.name=name;
        this.description=description;
        this.roomNum=roomNum;
        this.contact=contact;
        this.email=email;
        this.passwordHash=password;
    }

    public User(){}

    public int getID(){
        return ID;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getRoomnum() {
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

    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String toString(){
        return ("ID:          "+ String.valueOf(ID)+"\n"+
                "Email:       "+ email+"\n" +
                "Password:    "+passwordHash+"\n" +
                "Name:        "+name+"\n" +
                "Description: "+description+"\n" +
                "RoomNum:     "+String.valueOf(roomNum)+"\n" +
                "Contact:     "+contact+"\n" +
                "Rating:      "+String.valueOf(rating));
    }
}

