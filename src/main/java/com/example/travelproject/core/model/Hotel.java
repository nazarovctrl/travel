package com.example.travelproject.core.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.io.IOException;

public class Hotel extends Service {
    private int rating; // 1-5 star
    private boolean isAllInclusive;

    public Hotel() {
        super();
    }

    public Hotel(String name, double price, double cost, String location,
                 boolean isBreakfastIncluded, boolean active, int capacity, int rating, String note,
                 String managerID) throws IOException {

        super(name, price, cost, location, isBreakfastIncluded, active, capacity, note, managerID);
        this.rating = rating;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public boolean getIsAllInclusive() {
        return isAllInclusive;
    }

    public void setIsAllInclusive(boolean isAllInclusive) {
        this.isAllInclusive = isAllInclusive;
    }

    @JsonIgnore
    public boolean isAvailable(int passengers) {
        return getCapacity() >= passengers;
    }

    @JsonIgnore
    @Override public String toString()
    {
        return "Price: " + getPrice() + "\n" +
                "Location: " + getLocation() + "\n" +
                "Active: " + getActive() + "\n" +
                "Rating: " + getRating() + "\n" +
                "Capacity: " + getCapacity() + "\n" +
                "Breakfast included: " + isBreakfastIncluded() + "\n" +
                "Note: " + getNote() + "\n" +
                "Assigned by (Research manager):" + getManagerID() + "\n";
    }
}