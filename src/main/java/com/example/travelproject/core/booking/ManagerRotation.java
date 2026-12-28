package com.example.travelproject.core.booking;

import com.example.travelproject.core.model.SalesManager;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

// java has no ready circular list, so the first manager goes to the end after their turn
public class ManagerRotation implements ManagerRotationOperations {

    private final LinkedList<SalesManager> managers = new LinkedList<>(); // first = current

    // O(1)
    public void addManager(SalesManager manager) {
        managers.addLast(manager);
    }

    // O(1)
    public SalesManager currentManager() {
        return managers.peekFirst();
    }

    // O(1)
    public SalesManager nextManager() {
        if (managers.isEmpty()) return null;
        managers.addLast(managers.removeFirst());
        return managers.getFirst();
    }

    // O(n)
    public void startAfter(SalesManager manager) {
        if (!managers.contains(manager)) return;
        while (currentManager() != manager) nextManager();
        nextManager();
    }

    // O(n)
    public List<SalesManager> turnOrder() {
        return new ArrayList<>(managers);
    }

    // O(1)
    public int size() {
        return managers.size();
    }
}
