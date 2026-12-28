package com.example.travelproject.core.model;

import com.example.travelproject.core.DataManager;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.LocalDate;

public class Client {
    private String clientID;
    private String name;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private LocalDate dateOfBirth;
    private long phoneNumber;
    private String passportID;
    public static int TOTAL_CLIENTS_NUMBER;

    public String getPassportID() {
        return passportID;
    }

    public void setPassportID(String passportID) {
        this.passportID = passportID;
    }

    public static int getTotalClientsNumber() {
        return TOTAL_CLIENTS_NUMBER;
    }

    public static void setTotalClientsNumber(int totalClientsNumber) {
        TOTAL_CLIENTS_NUMBER = totalClientsNumber;
    }

    public Client() {
        TOTAL_CLIENTS_NUMBER = DataManager.getClientsNumber();
        clientID = "CL-" + TOTAL_CLIENTS_NUMBER;
    }

    public Client(String name, LocalDate dateOfBirth, long phoneNumber, String passportID) {
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.phoneNumber = phoneNumber;
        this.passportID = passportID;
    }


    public String getClientID() {
        return clientID;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public long getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(long phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @JsonIgnore
    public boolean isMature() {
        return (LocalDate.now().getYear() - dateOfBirth.getYear())>18;
    }
}
