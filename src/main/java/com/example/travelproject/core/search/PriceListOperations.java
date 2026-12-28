package com.example.travelproject.core.search;

import com.example.travelproject.core.DynamicArray;
import com.example.travelproject.core.model.Service;

// Bidirectional list: services sorted by price. from one service we go back to find a cheaper
// one and forward to find a more expensive one, and the list can be read from both ends
public interface PriceListOperations {

    void addService(Service service);

    DynamicArray<Service> cheapestFirst();

    DynamicArray<Service> expensiveFirst();

    // null = there is no cheaper one
    Service cheaperThan(Service service);

    // null = there is no more expensive one
    Service pricierThan(Service service);

    int size();
}
