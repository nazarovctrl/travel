package com.example.travelproject.core.model;

import com.example.travelproject.core.DataManager;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Booking {

    private String bookingId;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private LocalDate dateOfBook;
    private Service service;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private LocalDate serviceStart;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private LocalDate serviceFinish;
    private List<Client> clientsList = new ArrayList<Client>();
    private boolean paymentCompleted;
    private SalesManager manager;
    private int serviceRate;
    private boolean reminderSent; // SMS before the trip
    public static int TOTAL_BOOKINGS_MADE = 0;

    public Booking() {
        Booking.TOTAL_BOOKINGS_MADE = DataManager.getBookingsNumber();
        generateBookingID();
    }

    public Booking(Service service, LocalDate serviceStart, LocalDate serviceFinish,
                   List<Client> clientsList, boolean paymentCompleted,
                   String managerID, int serviceRate) throws IOException {
        this.dateOfBook = LocalDate.now();
        this.serviceStart = serviceStart;
        this.serviceFinish = serviceFinish;
        this.service = service;
        this.clientsList = clientsList;
        this.paymentCompleted = paymentCompleted;
        this.serviceRate = serviceRate;
        TOTAL_BOOKINGS_MADE = DataManager.getBookingsNumber();
        generateBookingID();
        setManagerID(managerID);
    }

    public LocalDate getDateOfBook() { return dateOfBook; }
    public void setDateOfBook(LocalDate dateOfBook) { this.dateOfBook = dateOfBook; }

    public LocalDate getServiceStart() { return serviceStart; }
    public void setServiceStart(LocalDate serviceStart) { this.serviceStart = serviceStart; }

    public LocalDate getServiceFinish() { return serviceFinish; }
    public void setServiceFinish(LocalDate serviceFinish) { this.serviceFinish = serviceFinish; }

    public boolean isPaymentCompleted() { return paymentCompleted; }
    public void setPaymentCompleted(boolean paymentCompleted) { this.paymentCompleted = paymentCompleted; }

    public int getServiceRate() { return serviceRate; }
    public void setServiceRate(int serviceRate) { this.serviceRate = serviceRate; }

    public boolean isReminderSent() { return reminderSent; }
    public void setReminderSent(boolean reminderSent) { this.reminderSent = reminderSent; }

    private void generateBookingID() {
        bookingId = "BKG-" + DataManager.nextBookingNumber();
    }

    public List<Client> getClientsList() { return clientsList; }
    public void setClientsList(List<Client> clientsList) { this.clientsList = clientsList; }

    public void addClient(Client newClient) { this.clientsList.add(newClient); } // O(1)
    public void removeClient(Client removeClient) { this.clientsList.remove(removeClient); } // O(k) search + shift

    @JsonIgnore
    public Employee getManager() { return manager; }

    @JsonIgnore
    public int getClientsNumber() { return this.clientsList.size(); }

    @JsonIgnore
    public int getAvailablePlaces() { return this.service.getCapacity() - this.getClientsNumber(); }

    // all calculate methods are O(1), price * number of clients
    public double calculateTax() {
        return getService().getPrice() * (DataManager.TAX_RATE / 100) * getClientsNumber();
    }

    public double calculateCost() {
        return getService().getCost()*getClientsNumber();
    }

    public double calculateProfit() {
        return (Math.abs(getService().getPrice() - getService().getCost()))*getClientsNumber() - calculateTax();
    }

    public double calculateCheck() {
        return getService().getPrice() * getClientsNumber();
    }

    @JsonIgnore
    public Service getService() { return service; }
    public void setService(Service service) { this.service = service; }

    @JsonProperty("bookingID")
    public String getBookingID() { return bookingId; }

    @JsonProperty("bookingID")
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    @JsonProperty("managerID")
    public String getManagerID() { return (manager != null) ? manager.getId() : null; }

    @JsonProperty("managerID")
    public void setManagerID(String ID) throws IOException {
        manager = (SalesManager) DataManager.getEmployeeByID(ID);
    }

    @JsonProperty("serviceID")
    public String getServiceID() { return (service != null) ? service.getServiceID() : null; }

    @JsonProperty("serviceID")
    public void setServiceID(String ID) throws IOException {
        service = DataManager.getServiceByID(ID); // O(1) with HashMap
    }

    /*
    TIME COMPLEXITY
    k = number of clients in the booking
    - getters and setters: O(1)
    - getClientsNumber, getAvailablePlaces: O(1), size() is O(1)
    - calculateTax, calculateCost, calculateProfit, calculateCheck: O(1), just multiplying
      price by getClientsNumber, no loop over clients
    - addClient: O(1) (ArrayList add)
    - removeClient: O(k), remove has to find the client and move other elements
    - setManagerID, setServiceID: O(1) because DataManager uses HashMap now (before it was O(n))
    - constructors: O(1)

    SPACE COMPLEXITY
    - one booking keeps a list of k clients so O(k)
    - service and manager are references, not copies
    - all methods use O(1) extra space
    */
}