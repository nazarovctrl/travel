package com.example.travelproject.core.search;

import com.example.travelproject.core.DynamicArray;
import com.example.travelproject.core.model.Service;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.ListIterator;

// LinkedList in java is already bidirectional, ListIterator can move both ways
public class PriceList implements PriceListOperations {

    private final LinkedList<Service> services = new LinkedList<>();

    // O(n), finds the place by price
    public void addService(Service service) {
        ListIterator<Service> it = services.listIterator();
        while (it.hasNext()) {
            if (it.next().getPrice() > service.getPrice()) {
                it.previous();
                break;
            }
        }
        it.add(service);
    }

    // O(n)
    public DynamicArray<Service> cheapestFirst() {
        DynamicArray<Service> result = new DynamicArray<>();
        for (Service service : services) result.add(service);
        return result;
    }

    // O(n), from the end to the start
    public DynamicArray<Service> expensiveFirst() {
        DynamicArray<Service> result = new DynamicArray<>();
        Iterator<Service> it = services.descendingIterator();
        while (it.hasNext()) result.add(it.next());
        return result;
    }

    // O(n), services with the same price are skipped
    public Service cheaperThan(Service service) {
        ListIterator<Service> it = iteratorAfter(service);
        while (it != null && it.hasPrevious()) {
            Service other = it.previous();
            if (other.getPrice() < service.getPrice()) return other;
        }
        return null;
    }

    // O(n)
    public Service pricierThan(Service service) {
        ListIterator<Service> it = iteratorAfter(service);
        while (it != null && it.hasNext()) {
            Service other = it.next();
            if (other.getPrice() > service.getPrice()) return other;
        }
        return null;
    }

    // O(1)
    public int size() {
        return services.size();
    }

    // iterator standing right after the service, null if it is not in the list
    private ListIterator<Service> iteratorAfter(Service service) {
        ListIterator<Service> it = services.listIterator();
        while (it.hasNext()) {
            if (it.next() == service) return it;
        }
        return null;
    }
}
