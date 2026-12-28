package com.example.travelproject.core.model;

public class SalesManager extends Employee {
    private int bookingsNumber;
    private int salesRating; // 0-100 satisfaction rate

    public SalesManager() {
        super();
    }

    public SalesManager(String name, int bookingsNumber, int salesRating) {
        super(name);
        this.bookingsNumber = bookingsNumber;
        this.salesRating = salesRating;
    }

    public int getBookingsNumber() {
        return bookingsNumber;
    }

    public void setBookingsNumber(int bookingsNumber) {
        this.bookingsNumber = bookingsNumber;
    }

    public int getSalesRating() {
        return salesRating;
    }

    public void setSalesRating(int salesRating) {
        this.salesRating = salesRating;
    }
}
