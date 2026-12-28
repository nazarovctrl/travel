package com.example.travelproject.core.notification;

import com.example.travelproject.core.model.Booking;
import com.example.travelproject.core.model.Client;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Queue;

// Queue: receipts are written to the receipts file in the order the bookings were paid (FIFO).
// if writing fails the receipt stays at the front, so the order is never mixed up
public class ReceiptQueue {

    private final Queue<Booking> receipts = new ArrayDeque<>();
    private final String filePath;

    public ReceiptQueue(String filePath) {
        this.filePath = filePath;
    }

    // O(1)
    public void addReceipt(Booking booking) {
        receipts.offer(booking);
    }

    // O(k), k = clients in the booking
    public boolean writeNext() {
        Booking booking = receipts.peek();
        if (booking == null) return false;
        try (FileWriter writer = new FileWriter(filePath, true)) {
            writer.write(receiptText(booking));
        } catch (IOException e) {
            return false;
        }
        receipts.poll();
        return true;
    }

    // O(n)
    public int writeAll() {
        int written = 0;
        while (writeNext()) written++;
        return written;
    }

    // O(1)
    public Booking peekNext() {
        return receipts.peek();
    }

    // O(1)
    public int pendingCount() {
        return receipts.size();
    }

    // O(1)
    public boolean isEmpty() {
        return receipts.isEmpty();
    }

    public static String receiptText(Booking booking) {
        StringBuilder sb = new StringBuilder();
        sb.append("RECEIPT ").append(booking.getBookingID())
                .append("  (").append(booking.getDateOfBook()).append(")\n");
        sb.append(booking.getService().serviceType()).append(": ").append(booking.getService().getName())
                .append(", ").append(booking.getServiceStart()).append(" - ").append(booking.getServiceFinish()).append("\n");
        for (Client client : booking.getClientsList()) {
            sb.append("  ").append(client.getName()).append(" (").append(client.getPassportID()).append(")\n");
        }
        sb.append("Total: ").append(booking.calculateCheck()).append("$, tax included: ")
                .append(booking.calculateTax()).append("$\n");
        sb.append("----------------------------------------\n");
        return sb.toString();
    }
}
