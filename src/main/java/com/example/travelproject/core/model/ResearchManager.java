package com.example.travelproject.core.model;

public class ResearchManager extends Employee {
    private int servicesNumber;

    public ResearchManager() {
        super();
    }

    public ResearchManager(String name, int servicesNumber) {
        super(name);
        this.servicesNumber = servicesNumber;
    }

    public int getServicesNumber() {
        return servicesNumber;
    }

    public void setServicesNumber(int servicesNumber) {
        this.servicesNumber = servicesNumber;
    }
}
