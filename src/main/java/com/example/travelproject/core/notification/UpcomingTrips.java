package com.example.travelproject.core.notification;

import com.example.travelproject.core.model.Booking;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

// java has no ready one direction list, so we use LinkedList and only move forward
public class UpcomingTrips implements UpcomingTripsOperations {

    private final LinkedList<Booking> trips = new LinkedList<>();

    // O(n), finds the place by date
    public void addTrip(Booking booking) {
        int index = 0;
        for (Booking trip : trips) {
            if (trip.getServiceStart().isAfter(booking.getServiceStart())) break;
            index++;
        }
        trips.add(index, booking);
    }

    // O(1)
    public Booking nextTrip() {
        return trips.peekFirst();
    }

    // O(k), k = trips taken
    public List<Booking> takeTripsBefore(LocalDate date) {
        List<Booking> taken = new ArrayList<>();
        while (!trips.isEmpty() && trips.getFirst().getServiceStart().isBefore(date)) {
            taken.add(trips.removeFirst());
        }
        return taken;
    }

    // O(n)
    public boolean removeTrip(Booking booking) {
        return trips.remove(booking);
    }

    // O(1)
    public int tripCount() {
        return trips.size();
    }

    // O(1)
    public boolean isEmpty() {
        return trips.isEmpty();
    }
}
