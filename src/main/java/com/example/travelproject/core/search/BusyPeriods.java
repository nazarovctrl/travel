package com.example.travelproject.core.search;

import com.example.travelproject.core.DynamicArray;
import com.example.travelproject.core.model.Booking;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

// Stack: bookings sorted by start date can only overlap the LAST period we built,
// so we only look at the top: overlap -> pop, extend, push back; no overlap -> push
public class BusyPeriods {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd MMM");
    private final Stack<LocalDate[]> periods = new Stack<>(); // {start, end}

    // sorts the bookings and merges them, O(n log n) because of the sort
    public void merge(DynamicArray<Booking> bookings) {
        List<Booking> sorted = new ArrayList<>(bookings.toList());
        sorted.sort((a, b) -> a.getServiceStart().compareTo(b.getServiceStart()));
        for (Booking booking : sorted) {
            addBooking(booking.getServiceStart(), booking.getServiceFinish());
        }
    }

    // bookings must come in start date order, O(1)
    public void addBooking(LocalDate start, LocalDate end) {
        if (!periods.empty() && !start.isAfter(periods.peek()[1])) {
            LocalDate[] last = periods.pop();
            if (end.isAfter(last[1])) last[1] = end;
            periods.push(last);
        } else {
            periods.push(new LocalDate[]{start, end});
        }
    }

    // O(1)
    public LocalDate[] lastPeriod() {
        return periods.empty() ? null : periods.peek();
    }

    // O(1)
    public int periodCount() {
        return periods.size();
    }

    // O(1)
    public boolean isEmpty() {
        return periods.empty();
    }

    // pops a copy so the periods stay, top is the latest so we put each one in front, O(p)
    public String asText() {
        if (periods.empty()) return "no bookings";
        Stack<LocalDate[]> copy = new Stack<>();
        copy.addAll(periods);
        StringBuilder sb = new StringBuilder();
        while (!copy.empty()) {
            LocalDate[] p = copy.pop();
            String text = p[0].format(FMT) + " – " + p[1].format(FMT);
            sb.insert(0, sb.length() == 0 ? text : text + ", ");
        }
        return sb.toString();
    }
}
