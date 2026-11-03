package com.example.travelproject.core;

import com.fasterxml.jackson.annotation.*;

import java.io.IOException;


@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type") // The field name in JSON
@JsonSubTypes({
        @JsonSubTypes.Type(value = Hotel.class, name = "hotel"),
        @JsonSubTypes.Type(value = Tour.class, name = "tour")
})

public abstract class Service {

    private String serviceID;
    private String name;
    private double price; // in $
    private double cost;
    private String location;
    private boolean isBreakfastIncluded;
    private boolean active;
    private int capacity;
    private String note;
    private ResearchManager manager;
    public static int TOTAL_SERVICES_NUM = 0;

    public Service() {
        TOTAL_SERVICES_NUM = DataManager.getServicesNumber();
    }

    public Service(String name, double price, double cost, String location, boolean isBreakfastIncluded, boolean active, int capacity, String note, String managerID) throws IOException {
        this.name = name;
        this.price = price;
        this.cost = cost;
        this.location = location;
        this.isBreakfastIncluded = isBreakfastIncluded;
        this.active = active;
        this.capacity = capacity;
        this.note = note;
        TOTAL_SERVICES_NUM = DataManager.getServicesNumber();
        generateServiceID();
        setManagerID(managerID);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    @JsonProperty("isBreakfastIncluded")
    public boolean isBreakfastIncluded() {
        return isBreakfastIncluded;
    }

    @JsonProperty("isBreakfastIncluded")
    public void setIsBreakfastIncluded(boolean breakfastIncluded) {
        isBreakfastIncluded = breakfastIncluded;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    @JsonProperty("active")
    public boolean getActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getCost() {
        return cost;
    }

    private void generateServiceID() {
        String prefix = "SRV";
        if (this instanceof Hotel) prefix = "HTL";
        else if (this instanceof Tour) prefix = "TOR";

        this.serviceID = prefix + "-" + TOTAL_SERVICES_NUM;
    }

    public String serviceType() {
        if (getServiceID().startsWith("HTL")) return "Hotel";
        else if (getServiceID().startsWith("TOR")) return "Tour";
        else return null;
    }

    public void setCost(double cost) {
        this.cost = cost;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double calculateTax() { return price * (DataManager.TAX_RATE / 100); }

    public double calculateProfit() {
        return Math.abs(this.price - this.cost) - calculateTax();
    }


    @JsonProperty("serviceID")
    public String getServiceID() {
        return serviceID;
    }

    @JsonProperty("serviceID")
    public void setServiceID(String ID) throws IOException {
        serviceID = ID;
    }

    @JsonProperty("managerID")
    public String getManagerID() {
        return (manager != null) ? manager.getId() : null;
    }

    @JsonProperty("managerID")
    public void setManagerID(String ID) throws IOException {
        manager = (ResearchManager) DataManager.getEmployeeByID(ID);
    }
}