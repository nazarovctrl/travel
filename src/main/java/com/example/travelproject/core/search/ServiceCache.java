package com.example.travelproject.core.search;

import com.example.travelproject.core.DynamicArray;
import com.example.travelproject.core.model.Service;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;

// Deque: newest search at the FRONT, oldest at the BACK. a hit moves to the front,
// a new search goes in at the front and when it is full the oldest leaves from the back
public class ServiceCache {

    public static final int LIMIT = 5;

    private static class Entry {
        final String key;
        final DynamicArray<Service> results;

        Entry(String key, DynamicArray<Service> results) {
            this.key = key;
            this.results = results;
        }
    }

    private final Deque<Entry> entries = new ArrayDeque<>();

    // null if we don't have this search, O(LIMIT)
    public DynamicArray<Service> get(String key) {
        Iterator<Entry> it = entries.iterator();
        while (it.hasNext()) {
            Entry entry = it.next();
            if (entry.key.equals(key)) {
                it.remove();
                entries.offerFirst(entry); // used again -> newest
                return entry.results;
            }
        }
        return null;
    }

    // O(1)
    public void put(String key, DynamicArray<Service> results) {
        entries.offerFirst(new Entry(key, results));
        if (entries.size() > LIMIT) entries.pollLast(); // the one not used for the longest time
    }

    // O(1)
    public String newest() {
        return entries.isEmpty() ? null : entries.peekFirst().key;
    }

    // O(1)
    public String oldest() {
        return entries.isEmpty() ? null : entries.peekLast().key;
    }

    // O(1)
    public int size() {
        return entries.size();
    }

    // services or bookings changed, old results can be wrong now, O(n)
    public void clear() {
        entries.clear();
    }
}
