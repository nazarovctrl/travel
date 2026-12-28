package com.example.travelproject.core.booking;

import com.example.travelproject.core.model.SalesManager;
import java.util.ArrayList;
import java.util.List;

// circular list from scratch: the last node points back to the first one, there is no null at the end
public class ManagerRotationManual implements ManagerRotationOperations {

    private static class Node {
        final SalesManager manager;
        Node next;

        Node(SalesManager manager) {
            this.manager = manager;
        }
    }

    private Node last;    // last.next = first
    private Node current; // whose turn it is
    private int size;

    // O(1)
    public void addManager(SalesManager manager) {
        Node node = new Node(manager);
        if (last == null) {
            node.next = node; // alone, points to itself
            current = node;
        } else {
            node.next = last.next;
            last.next = node;
        }
        last = node;
        size++;
    }

    // O(1)
    public SalesManager currentManager() {
        return current == null ? null : current.manager;
    }

    // O(1)
    public SalesManager nextManager() {
        if (current == null) return null;
        current = current.next;
        return current.manager;
    }

    // O(n), at most one full circle
    public void startAfter(SalesManager manager) {
        Node node = current;
        for (int i = 0; i < size; i++) {
            if (node.manager == manager) {
                current = node.next;
                return;
            }
            node = node.next;
        }
    }

    // O(n), stops when we are back at the start
    public List<SalesManager> turnOrder() {
        List<SalesManager> order = new ArrayList<>();
        if (current == null) return order;
        Node node = current;
        do {
            order.add(node.manager);
            node = node.next;
        } while (node != current);
        return order;
    }

    // O(1)
    public int size() {
        return size;
    }
}
