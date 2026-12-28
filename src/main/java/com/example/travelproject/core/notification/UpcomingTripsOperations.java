package com.example.travelproject.core.notification;

import com.example.travelproject.core.model.Booking;
import java.time.LocalDate;
import java.util.List;

// One direction list: future trips that still need a reminder SMS, nearest start date first.
// we only read forward from the nearest trip, and a new trip is linked in without shifting others
public interface UpcomingTripsOperations {

    void addTrip(Booking booking);

    Booking nextTrip();

    // removes and returns the trips that start before the date
    List<Booking> takeTripsBefore(LocalDate date);

    boolean removeTrip(Booking booking);

    int tripCount();

    boolean isEmpty();
}
