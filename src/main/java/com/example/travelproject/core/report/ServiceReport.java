package com.example.travelproject.core.report;

import com.example.travelproject.core.DataManager;
import com.example.travelproject.core.DynamicArray;
import com.example.travelproject.core.booking.ManagerRotationOperations;
import com.example.travelproject.core.model.*;
import com.example.travelproject.core.notification.UpcomingTripsOperations;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ServiceReport extends Report {

    private int customersServed; // how many customers served (size of bookings array)
    private int averageRating; // arithmetic average of all bookings' ratings
    private int satisfiedClients; // how many clients put 3-5 stars
    private int unsatisfiedClients; // how many clients put 1-2 stars
    private SalesManager bestSalesManager; //which client generated the most revenue

    // static array: ratings are always 1-5, index 0 = 1 star
    private final int[] ratingCounts = new int[5];

    public ServiceReport() throws IOException {
        calculateStatistics();
    }

    public int getCustomersServed() {
        return customersServed;
    }

    public void setCustomersServed(int customersServed) {
        this.customersServed = customersServed;
    }

    public int getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(int averageRating) {
        this.averageRating = averageRating;
    }

    public int getSatisfiedClients() {
        return satisfiedClients;
    }

    public void setSatisfiedClients(int satisfiedClients) {
        this.satisfiedClients = satisfiedClients;
    }

    public int getUnsatisfiedClients() {
        return unsatisfiedClients;
    }

    public void setUnsatisfiedClients(int unsatisfiedClients) {
        this.unsatisfiedClients = unsatisfiedClients;
    }

    public SalesManager getBestManager() {
        return bestSalesManager;
    }

    public void setBestManager(SalesManager bestManager) {
        this.bestSalesManager = bestManager;
    }

    // O(n + m), n = bookings, m = employees
    @Override
    void calculateStatistics() throws IOException {
        DynamicArray<Employee> employeesList = DataManager.getEmployeesList();
        int customersServed = DataManager.getBookingsNumber();
        double averageRating = 0;
        double ratingsSum = 0;
        int satisfiedCustomersNum = 0;
        int unsatisfiedCustomersNum = 0;
        SalesManager bestSalesManager = new SalesManager();
        bestSalesManager.setBookingsNumber(0);
        for (int i = 0; i < 5; i++) ratingCounts[i] = 0;
        for (Booking booking : DataManager.getBookingsList()) { // O(n)
            int serviceRate = booking.getServiceRate();
            ratingsSum += serviceRate;
            if (serviceRate >= 1 && serviceRate <= 5) ratingCounts[serviceRate - 1]++; // O(1)
        }

        // 3, 4 and 5 stars are satisfied, the rest (also not rated) unsatisfied
        satisfiedCustomersNum = countRating(3) + countRating(4) + countRating(5);
        unsatisfiedCustomersNum = customersServed - satisfiedCustomersNum;

        averageRating = customersServed != 0 ? ratingsSum / customersServed : 0;

        for (Employee employee : employeesList) { // O(m)
            if ("Sales".equals(employee.employeeType())) {
                SalesManager salesManager = (SalesManager) employee;
                if (salesManager.getBookingsNumber() > bestSalesManager.getBookingsNumber()) {
                    bestSalesManager = salesManager;
                }
            }
        }

        setCustomersServed(customersServed);
        setAverageRating((int) averageRating);
        setSatisfiedClients(satisfiedCustomersNum);
        setUnsatisfiedClients(unsatisfiedCustomersNum);
        setBestManager(bestSalesManager);
    }

    // stars 1-5, O(1)
    public int countRating(int stars) {
        return ratingCounts[stars - 1];
    }

    // O(5)
    public int mostCommonRating() {
        int best = 0;
        for (int i = 1; i < 5; i++) {
            if (ratingCounts[i] > ratingCounts[best]) best = i;
        }
        return best + 1;
    }

    // "1★ 0 · 2★ 1 · ...", O(5)
    public String ratingsText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5; i++) {
            if (i > 0) sb.append(" · ");
            sb.append(i + 1).append("★ ").append(ratingCounts[i]);
        }
        return sb.toString();
    }

    private String nextTripText() {
        UpcomingTripsOperations trips = DataManager.getUpcomingTrips();
        if (trips.isEmpty()) return "none";
        Booking next = trips.nextTrip();
        return trips.tripCount() + ", next is " + next.getBookingID() + " on "
                + next.getServiceStart().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    private String nextManagerText() {
        ManagerRotationOperations rotation = DataManager.getManagerRotation();
        if (rotation.size() == 0) return "none";
        return rotation.currentManager().getName() + " (1 of " + rotation.size() + ")";
    }

    @Override
    public String toString() {
        return "Customers Served: " + getCustomersServed() + "\n" +
                "Average rating: " + getAverageRating() + "\n" +
                "Satisfied customers: " + getSatisfiedClients() + "\n" +
                "Unsatisfied customers: " + getUnsatisfiedClients() + "\n" +
                "Ratings: " + ratingsText() + "\n" +
                "Most common rating: " + mostCommonRating() + "★\n" +
                "Best Sales Manager: " + getBestManager().getName() + "\n" +
                "Next Sales Manager in turn: " + nextManagerText() + "\n" +
                "Trips waiting for a reminder: " + nextTripText();
    }

    public void generateServiceReportPDF(String path) throws IOException {
        ServiceReport serviceReport = new ServiceReport();
        generatePDF("Service Report", serviceReport.toString(), path, LocalDate.now());
    }

    public void generateServiceReportXLS(String path) throws IOException {
        ServiceReport serviceReport = new ServiceReport();
        generateXLS("Service Report", serviceReport.toString(), path, LocalDate.now());
    }

    /*
    TIME COMPLEXITY
    n = number of bookings, m = number of employees
    - getters, setters, toString: O(1)
    - calculateStatistics: first loop goes over all bookings O(n), second loop goes over all
      employees O(m). the loops are not inside each other so total is O(n + m)
    - constructor: O(n + m) because it calls calculateStatistics
    - generateServiceReportPDF/XLS: O(n + m), they make a new ServiceReport

    SPACE COMPLEXITY
    - calculateStatistics: O(1), only some counters. employeesList is just a reference to the
      list in DataManager, not a copy
    - everything else O(1)
    */
}
