package com.example.travelproject.core.model;

import com.example.travelproject.core.DataManager;
import com.example.travelproject.core.ui.CustomComponents;
import com.example.travelproject.screens.MainScreen;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.IOException;

public class Tour extends Service {
    private String startLocation;
    private int roadDuration;
    private int transfersNumber;
    private boolean transportIncluded;
    private boolean hotelIncluded;

    @JsonIgnore
    private Hotel hotel = null;

    private String hotelID;

    public Tour() {
    }

    public Tour(String name, double price, double cost, String location, boolean active,
                String startLocation, int roadDuration, int transfersNumber,
                int capacity, boolean transportIncluded, boolean hotelIncluded,
                boolean isBreakfastIncluded, String note, String managerID, String hotelID) throws IOException {

        super(name, price, cost, location, isBreakfastIncluded, active, capacity, note, managerID);

        this.startLocation = startLocation;
        this.roadDuration = roadDuration;
        this.transfersNumber = transfersNumber;
        this.transportIncluded = transportIncluded;
        this.hotelIncluded = hotelIncluded;
        this.hotelID = hotelID;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public void setStartLocation(String startLocation) {
        this.startLocation = startLocation;
    }

    public int getRoadDuration() {
        return roadDuration;
    }

    public void setRoadDuration(int roadDuration) {
        this.roadDuration = roadDuration;
    }

    public int getTransfersNumber() {
        return transfersNumber;
    }

    public void setTransfersNumber(int transfersNumber) {
        this.transfersNumber = transfersNumber;
    }

    @JsonProperty("isTransportIncluded")
    public boolean isTransportIncluded() {
        return transportIncluded;
    }

    public void setTransportIncluded(boolean transportIncluded) {
        this.transportIncluded = transportIncluded;
    }

    @JsonProperty("isHotelIncluded")
    public boolean isHotelIncluded() {
        return hotelIncluded;
    }

    public void setHotelIncluded(boolean hotelIncluded) {
        this.hotelIncluded = hotelIncluded;
    }

    @JsonProperty("hotelID")
    public String getHotelID() {
        return hotelID;
    }

    @JsonProperty("hotelID")
    public void setHotelID(String hotelID) {
        this.hotelID = hotelID;
        this.hotel = null;
    }

    // Get the actual Hotel object
    @JsonIgnore
    public Hotel getHotel() {
        if (this.hotel == null && this.hotelID != null && !this.hotelID.isEmpty()) {
            try {
                Service found = DataManager.getServiceByID(this.hotelID);
                if (found instanceof Hotel) {
                    this.hotel = (Hotel) found;
                }
            } catch (IOException e) {
                // Silently fail; getHotel() will return null if DataManager isn't ready.
            }
        }
        return this.hotel;
    }

    @JsonIgnore
    public boolean isAvailable(int passengers) throws IOException {
        if (getCapacity() < passengers) {
            return false;
        }

        if (hotelIncluded) {
            Hotel h = getHotel();
            if (h == null) {
                CustomComponents.showError("WARNING: Tour " + getServiceID() + " requires undefined hotel " + hotelID);
                return false;
            }
            return h.getCapacity() >= passengers;
        }

        return true;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Price: ").append(getPrice()).append("\n");
        sb.append("Location: ").append(getLocation()).append("\n");
        sb.append("Active: ").append(getActive()).append("\n");
        sb.append("Start location: ").append(getStartLocation()).append("\n");
        sb.append("Road duration: ").append(getRoadDuration()).append("\n");
        sb.append("Transfers number: ").append(getTransfersNumber()).append("\n");
        sb.append("Capacity: ").append(getCapacity()).append("\n");
        sb.append("Transport included: ").append(isTransportIncluded()).append("\n");
        sb.append("Hotel included: ").append(isHotelIncluded()).append("\n");

        if (hotel != null) {
            sb.append("Hotel: ").append(hotel.getName()).append("\n");
        } else {
            sb.append("Hotel: N/A\n");
        }

        sb.append("Breakfast included: ").append(isBreakfastIncluded()).append("\n");
        sb.append("Note: ").append(getNote()).append("\n");
        sb.append("Assigned by (Research manager): ").append(getManagerID()).append("\n");

        return sb.toString();
    }
}