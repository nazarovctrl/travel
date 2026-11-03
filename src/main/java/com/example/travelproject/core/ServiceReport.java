package com.example.travelproject.core;

import java.io.IOException;
import java.time.LocalDate;

public class ServiceReport extends Report {

    private int customersServed; // how many customers served (size of bookings array)
    private int averageRating; // arithmetic average of all bookings' ratings
    private int satisfiedClients; // how many clients put 3-5 stars
    private int unsatisfiedClients; // how many clients put 1-2 stars
    private SalesManager bestSalesManager; //which client generated the most revenue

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
        for (Booking booking : DataManager.getBookingsList()) { // O(n)
            double serviceRate = booking.getServiceRate();
            ratingsSum += serviceRate;
            if (serviceRate >= 3) {
                satisfiedCustomersNum++;
            }
            else {
                unsatisfiedCustomersNum++;
            }
        }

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

    @Override
    public String toString() {
        return "Customers Served: " + getCustomersServed() + "\n" +
                "Average rating: " + getAverageRating() + "\n" +
                "Satisfied customers: " + getSatisfiedClients() + "\n" +
                "Unsatisfied customers: " + getUnsatisfiedClients() + "\n" +
                "Best Sales Manager: " + getBestManager().getName();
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
