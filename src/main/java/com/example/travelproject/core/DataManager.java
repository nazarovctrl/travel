package com.example.travelproject.core;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    public static List<Service> servicesList = new ArrayList<Service>();
    public static List<Employee> employeesList = new ArrayList<Employee>();
    public static List<Booking> bookingsList = new ArrayList<Booking>();
    public static double TAX_RATE = 10;

    private static List<Client> clientsList = new ArrayList<Client>();
    static ObjectMapper objectMapper = new ObjectMapper();
    static SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy");

    static {
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        objectMapper.setDateFormat(df);
        try {
            updateEmployeesList();
            updateServicesList();
            updateBookingsList();
            updateClientsList();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static List<Client> getClientsList() {
        return clientsList;
    }

    public static List<Employee> getEmployeesList() {
        return employeesList;
    }

    public static List<Service> getServicesList() {
        return servicesList;
    }

    public static List<Hotel> getHotelsList() {
        List<Hotel> hotelsList = new ArrayList<Hotel>();
        for (Service service : getServicesList()) {
            if (service.getServiceID().startsWith("HTL")) {
                hotelsList.add((Hotel) service);
            }
        }
        return hotelsList;
    }

    public static List<Tour> getToursList() {
        List<Tour> toursList = new ArrayList<Tour>();
        for (Service service : getServicesList()) {
            if (service.getServiceID().startsWith("TOR")) {
                toursList.add((Tour) service);
            }
        }
        return toursList;
    }

    public static List<Booking> getBookingsList() {
        return bookingsList;
    }

    public static void addEmployee(Employee employee) throws IOException {
        employeesList.add(employee);
        objectMapper.writeValue(new File("/com/example/travelproject/data/employees.json"), employee);
        updateEmployeesList();
    }

    public static void addBooking(Booking booking) throws IOException {
        bookingsList.add(booking);
        objectMapper.writeValue(new File("/com/example/travelproject/data/bookings.json"), booking);
        updateBookingsList();
    }

    public static void addService(Service service) throws IOException {
        servicesList.add(service);
        objectMapper.writeValue(new File("/com/example/travelproject/data/services.json"), service);
        updateServicesList();
    }

    public static void addClient(Client client) throws IOException {
        clientsList.add(client);
        objectMapper.writeValue(new File("/com/example/travelproject/data/clients.json"), clientsList);
        updateClientsList();
    }

    public static void updateServicesList() throws IOException {
        File file = new File("src/main/resources/com/example/travelproject/data/services.json");
        if (file.exists()) {
            TypeReference<ArrayList<Service>> typeReference = new TypeReference<>() {};
            servicesList = objectMapper.readValue(file, typeReference);
        } else {
            // fallback to classpath for first run / fresh install
            InputStream inputStream = DataManager.class.getResourceAsStream(
                    "/com/example/travelproject/data/services.json");
            TypeReference<ArrayList<Service>> typeReference = new TypeReference<>() {};
            servicesList = objectMapper.readValue(inputStream, typeReference);
        }
    }

    public static void updateEmployeesList() throws IOException {
        File file = new File("src/main/resources/com/example/travelproject/data/employees.json");
        if (file.exists()) {
            TypeReference<ArrayList<Employee>> typeReference = new TypeReference<>() {};
            employeesList = objectMapper.readValue(file, typeReference);
        } else {
            // fallback to classpath for first run / fresh install
            InputStream inputStream = DataManager.class.getResourceAsStream(
                    "/com/example/travelproject/data/employees.json");
            TypeReference<ArrayList<Employee>> typeReference = new TypeReference<>() {};
            employeesList = objectMapper.readValue(inputStream, typeReference);
        }
    }

    public static void updateBookingsList() throws IOException {
        File file = new File("src/main/resources/com/example/travelproject/data/bookings.json");
        if (file.exists()) {
            TypeReference<ArrayList<Booking>> typeReference = new TypeReference<>() {};
            bookingsList = objectMapper.readValue(file, typeReference);
        } else {
            // fallback to classpath for first run / fresh install
            InputStream inputStream = DataManager.class.getResourceAsStream(
                    "/com/example/travelproject/data/bookings.json");
            TypeReference<ArrayList<Booking>> typeReference = new TypeReference<>() {};
            bookingsList = objectMapper.readValue(inputStream, typeReference);
        }
    }

    public static void updateClientsList() throws IOException {
        File file = new File("src/main/resources/com/example/travelproject/data/clients.json");
        if (file.exists()) {
            TypeReference<ArrayList<Client>> typeReference = new TypeReference<>() {};
            clientsList = objectMapper.readValue(file, typeReference);
        } else {
            // fallback to classpath for first run / fresh install
            InputStream inputStream = DataManager.class.getResourceAsStream(
                    "/com/example/travelproject/data/clients.json");
            TypeReference<ArrayList<Client>> typeReference = new TypeReference<>() {};
            clientsList = objectMapper.readValue(inputStream, typeReference);
        }
    }

    public static Employee getEmployeeByID(String ID) throws IOException {
        for (Employee employee : getEmployeesList()) {
            if (employee.getId().equalsIgnoreCase(ID))
                return employee;
        }
        return null;
    }

    public static Service getServiceByID(String ID) throws IOException {
        for (Service service : getServicesList()) {
            if (service.getServiceID().equalsIgnoreCase(ID))
                return service;
        }
        return null;
    }

    public static Service getServiceByName(String name) throws IOException {
        for (Service service : getServicesList()) {
            if (service.getName().equalsIgnoreCase(name))
                return service;
        }
        return null;
    }

    public static Client getClientByID(String ID) throws IOException {
        for (Client client : getClientsList()) {
            if (client.getClientID().equalsIgnoreCase(ID))
                return client;
        }
        return null;
    }

    public static Booking getBookingByID(String ID) throws IOException {
        for (Booking booking : getBookingsList()) {
            if (booking.getBookingID().equalsIgnoreCase(ID))
                return booking;
        }
        return null;
    }

    public static void setServicesList(List<Service> newServices) throws IOException {
        try {
            servicesList = new ArrayList<>(newServices);
            File file = new File("src/main/resources/com/example/travelproject/data/services.json");

            // Tell Jackson to treat elements as Service (not Hotel/Tour) so @JsonTypeInfo fires
            objectMapper.writerWithDefaultPrettyPrinter()
                    .forType(objectMapper.getTypeFactory()
                            .constructCollectionType(List.class, Service.class))
                    .writeValue(file, servicesList);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to write to JSON file.");
        }
    }

    public static void addBookingToList(Booking booking) throws IOException {
        bookingsList.add(booking);
        File file = new File("src/main/resources/com/example/travelproject/data/bookings.json");
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, bookingsList);
    }

    /**
     * Finds the given SalesManager in the employees list by ID, replaces their entry,
     * and writes the updated list back to employees.json (preserving type info).
     */
    public static void updateManager(SalesManager manager) throws IOException {
        for (int i = 0; i < employeesList.size(); i++) {
            if (employeesList.get(i).getId().equalsIgnoreCase(manager.getId())) {
                employeesList.set(i, manager);
                break;
            }
        }
        File file = new File("src/main/resources/com/example/travelproject/data/employees.json");
        objectMapper.writerWithDefaultPrettyPrinter()
                .forType(objectMapper.getTypeFactory()
                        .constructCollectionType(List.class, Employee.class))
                .writeValue(file, employeesList);
    }

    /**
     * Returns true if a client with the same passport ID already exists in the list.
     */
    public static boolean checkClientRegistration(Client client) {
        for (Client existing : clientsList) {
            if (existing.getPassportID().equalsIgnoreCase(client.getPassportID())) {
                return true;
            }
        }
        return false;
    }

    public static void addClients(List<Client> newClients) throws IOException {
        for (Client client : newClients) {
            if (!checkClientRegistration(client)) {
                clientsList.add(client);
            }
        }
        File file = new File("src/main/resources/com/example/travelproject/data/clients.json");
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, clientsList);
    }

    public static int getBookingsNumber() {
        return bookingsList.size();
    }

    public static int getServicesNumber() {
        return servicesList.size();
    }

    public static int getEmployeesNumber() {
        return employeesList.size();
    }

    public static int getClientsNumber() {
        return clientsList.size();
    }
}
