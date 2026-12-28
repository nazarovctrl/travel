package com.example.travelproject.core.search;

import com.example.travelproject.core.DynamicArray;
import com.example.travelproject.core.model.Service;

// bidirectional list from scratch: every node knows the previous and the next one
public class PriceListManual implements PriceListOperations {

    private static class Node {
        final Service service;
        Node prev;
        Node next;

        Node(Service service) {
            this.service = service;
        }
    }

    private Node head; // cheapest
    private Node tail; // most expensive
    private int size;

    // O(n), finds the place by price
    public void addService(Service service) {
        Node node = new Node(service);
        Node after = head;
        while (after != null && after.service.getPrice() <= service.getPrice()) after = after.next;
        Node before = after == null ? tail : after.prev;

        node.prev = before;
        node.next = after;
        if (before == null) head = node;
        else before.next = node;
        if (after == null) tail = node;
        else after.prev = node;
        size++;
    }

    // O(n)
    public DynamicArray<Service> cheapestFirst() {
        DynamicArray<Service> result = new DynamicArray<>();
        for (Node n = head; n != null; n = n.next) result.add(n.service);
        return result;
    }

    // O(n), from the end to the start
    public DynamicArray<Service> expensiveFirst() {
        DynamicArray<Service> result = new DynamicArray<>();
        for (Node n = tail; n != null; n = n.prev) result.add(n.service);
        return result;
    }

    // O(n), services with the same price are skipped
    public Service cheaperThan(Service service) {
        Node n = find(service);
        while (n != null && n.service.getPrice() >= service.getPrice()) n = n.prev;
        return n == null ? null : n.service;
    }

    // O(n)
    public Service pricierThan(Service service) {
        Node n = find(service);
        while (n != null && n.service.getPrice() <= service.getPrice()) n = n.next;
        return n == null ? null : n.service;
    }

    // O(1)
    public int size() {
        return size;
    }

    private Node find(Service service) {
        Node n = head;
        while (n != null && n.service != service) n = n.next;
        return n;
    }
}
