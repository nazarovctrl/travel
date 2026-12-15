package com.example.travelproject.core;

import java.util.Stack;

// Stack: undo has to take back the LAST change first. e.g. a new tour and then a booking
// of that tour: the booking has to be undone before the tour can be removed
public class ChangeHistory {

    public static class Change {
        private final String type; // "BOOKING" or "SERVICE"
        private final Object item;
        private final String description;

        public Change(String type, Object item, String description) {
            this.type = type;
            this.item = item;
            this.description = description;
        }

        public String getType() { return type; }
        public Object getItem() { return item; }
        public String getDescription() { return description; }
    }

    private final Stack<Change> changes = new Stack<>();

    // O(1) (sometimes O(n) when the stack grows)
    public void record(Change change) {
        changes.push(change);
    }

    // O(1)
    public Change undoLast() {
        return changes.empty() ? null : changes.pop();
    }

    // O(1)
    public Change lastChange() {
        return changes.empty() ? null : changes.peek();
    }

    // O(1)
    public boolean canUndo() {
        return !changes.empty();
    }

    // O(1)
    public int changeCount() {
        return changes.size();
    }
}
