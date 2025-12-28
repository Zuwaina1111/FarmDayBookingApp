package com.example.farmdaybookingapp;

public class Booking {

    public String userId;
    public String farm;
    public String date;
    public String time;

    // REQUIRED empty constructor
    public Booking() {}

    public Booking(String userId, String farm, String date, String time) {
        this.userId = userId;
        this.farm = farm;
        this.date = date;
        this.time = time;
    }
}
