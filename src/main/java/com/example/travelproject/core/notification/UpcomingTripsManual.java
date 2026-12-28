package com.example.travelproject.core.notification;

import com.example.travelproject.core.model.Booking;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// one direction list from scratch: every node knows only the next one
public class UpcomingTripsManual implements UpcomingTripsOperations {

    private static class Node {
        final Booking booking;
        Node next;

        Node(Booking booking) {
            this.booking = booking;
        }
    }

    private Node head;
    private int size;

    // O(n), finds the place by date
    public void addTrip(Booking booking) {
        Node node = new Node(booking);
        Node before = null;
        Node current = head;
        while (current != null && !current.booking.getServiceStart().isAfter(booking.getServiceStart())) {
            before = current;
            current = current.next;
        }
        node.next = current;
        if (before == null) head = node;
        else before.next = node;
        size++;
    }

    // O(1)
    public Booking nextTrip() {
        return head == null ? null : head.booking;
    }

    // O(k), k = trips taken
    public List<Booking> takeTripsBefore(LocalDate date) {
        List<Booking> taken = new ArrayList<>();
        while (head != null && head.booking.getServiceStart().isBefore(date)) {
            taken.add(head.booking);
            head = head.next;
            size--;
        }
        return taken;
    }

    // O(n), the node before skips over the removed one
    public boolean removeTrip(Booking booking) {
        Node before = null;
        for (Node current = head; current != null; current = current.next) {
            if (current.booking == booking) {
                if (before == null) head = current.next;
                else before.next = current.next;
                size--;
                return true;
            }
            before = current;
        }
        return false;
    }

    // O(1)
    public int tripCount() {
        return size;
    }

    // O(1)
    public boolean isEmpty() {
        return head == null;
    }
}
