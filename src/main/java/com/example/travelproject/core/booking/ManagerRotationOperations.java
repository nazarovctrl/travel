package com.example.travelproject.core.booking;

import com.example.travelproject.core.model.SalesManager;
import java.util.List;

// Circular list: sales managers take new bookings in turns.
// after the last manager it is the first one's turn again, so the list has no end
public interface ManagerRotationOperations {

    void addManager(SalesManager manager);

    // whose turn it is
    SalesManager currentManager();

    // moves the turn to the next manager and returns them
    SalesManager nextManager();

    // this manager just got a booking, so the turn goes to the one after
    void startAfter(SalesManager manager);

    // everybody once, starting from the current manager
    List<SalesManager> turnOrder();

    int size();
}
