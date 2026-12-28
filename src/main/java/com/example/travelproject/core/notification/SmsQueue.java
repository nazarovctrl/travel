package com.example.travelproject.core.notification;

import com.example.travelproject.core.DynamicArray;
import com.example.travelproject.core.model.Client;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

// Queue: messages go out in the order they were made (FIFO). the SMS gateway sends only
// BATCH_LIMIT messages at a time, the rest wait their turn at the back
public class SmsQueue {

    public static final int BATCH_LIMIT = 10;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static class Sms {
        private long phone;
        private String text;

        public Sms() {
        }

        public Sms(long phone, String text) {
            this.phone = phone;
            this.text = text;
        }

        public long getPhone() { return phone; }
        public void setPhone(long phone) { this.phone = phone; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }

    private final Queue<Sms> messages = new ArrayDeque<>();
    private final String outboxPath;

    public SmsQueue(String outboxPath) {
        this.outboxPath = outboxPath;
    }

    // O(1)
    public void addMessage(long phone, String text) {
        messages.offer(new Sms(phone, text));
    }

    // same text to every client, O(c), c = clients
    public void announceToAll(DynamicArray<Client> clients, String text) {
        for (Client client : clients) {
            addMessage(client.getPhoneNumber(), text);
        }
    }

    // we have no real SMS service, so "sending" writes the message to the outbox file.
    // if writing fails the message stays at the front and is tried again next time, O(1)
    public boolean sendNext() {
        Sms sms = messages.peek();
        if (sms == null) return false;
        try (FileWriter writer = new FileWriter(outboxPath, true)) {
            writer.write(LocalDateTime.now().format(FMT) + " | +" + sms.getPhone() + " | " + sms.getText() + "\n");
        } catch (IOException e) {
            return false;
        }
        messages.poll();
        return true;
    }

    // sends up to "limit" messages, returns how many went out, O(limit)
    public int sendBatch(int limit) {
        int sent = 0;
        while (sent < limit && sendNext()) sent++;
        return sent;
    }

    // O(1)
    public Sms peekNext() {
        return messages.peek();
    }

    // O(1)
    public int pendingCount() {
        return messages.size();
    }

    // O(1)
    public boolean isEmpty() {
        return messages.isEmpty();
    }

    // for saving the waiting messages to json, O(n)
    public List<Sms> pendingMessages() {
        return new ArrayList<>(messages);
    }
}
