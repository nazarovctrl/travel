package com.example.travelproject.core;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class DataManager {
    // n = number of elements in a list (services, employees, bookings or clients)
    public static DynamicArray<Service> servicesList = new DynamicArray<Service>();
    public static DynamicArray<Employee> employeesList = new DynamicArray<Employee>();
    public static DynamicArray<Booking> bookingsList = new DynamicArray<Booking>();
    public static double TAX_RATE = 10;

    private static DynamicArray<Client> clientsList = new DynamicArray<Client>();

    // improvement 1: maps for searching by ID in O(1)
    private static HashMap<String, Employee> employeesMap = new HashMap<>();
    private static HashMap<String, Service> servicesMap = new HashMap<>();
    // improvement 2: set of passports for checking clients in O(1)
    private static HashSet<String> passports = new HashSet<>();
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

    public static DynamicArray<Client> getClientsList() {
        return clientsList;
    }

    public static DynamicArray<Employee> getEmployeesList() {
        return employeesList;
    }

    public static DynamicArray<Service> getServicesList() {
        return servicesList;
    }

    // O(n) time, O(n) space because it makes a new list
    public static List<Hotel> getHotelsList() {
        List<Hotel> hotelsList = new ArrayList<Hotel>();
        for (Service service : getServicesList()) {
            if (service.getServiceID().startsWith("HTL")) {
                hotelsList.add((Hotel) service);
            }
        }
        return hotelsList;
    }

    // O(n) time, O(n) space
    public static List<Tour> getToursList() {
        List<Tour> toursList = new ArrayList<Tour>();
        for (Service service : getServicesList()) {
            if (service.getServiceID().startsWith("TOR")) {
                toursList.add((Tour) service);
            }
        }
        return toursList;
    }

    public static DynamicArray<Booking> getBookingsList() {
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
        objectMapper.writeValue(new File("/com/example/travelproject/data/clients.json"), clientsList.toList());
        updateClientsList();
    }

    // all update methods: O(n) time and O(n) space, read the whole json file
    public static void updateServicesList() throws IOException {
        File file = new File("src/main/resources/com/example/travelproject/data/services.json");
        if (file.exists()) {
            TypeReference<ArrayList<Service>> typeReference = new TypeReference<>() {};
            servicesList = DynamicArray.fromList(objectMapper.readValue(file, typeReference));
        } else {
            // fallback to classpath for first run / fresh install
            InputStream inputStream = DataManager.class.getResourceAsStream(
                    "/com/example/travelproject/data/services.json");
            TypeReference<ArrayList<Service>> typeReference = new TypeReference<>() {};
            servicesList = DynamicArray.fromList(objectMapper.readValue(inputStream, typeReference));
        }
        servicesMap.clear();
        for (Service service : servicesList) { // O(n)
            servicesMap.put(service.getServiceID().toUpperCase(), service);
        }
    }

    public static void updateEmployeesList() throws IOException {
        File file = new File("src/main/resources/com/example/travelproject/data/employees.json");
        if (file.exists()) {
            TypeReference<ArrayList<Employee>> typeReference = new TypeReference<>() {};
            employeesList = DynamicArray.fromList(objectMapper.readValue(file, typeReference));
        } else {
            // fallback to classpath for first run / fresh install
            InputStream inputStream = DataManager.class.getResourceAsStream(
                    "/com/example/travelproject/data/employees.json");
            TypeReference<ArrayList<Employee>> typeReference = new TypeReference<>() {};
            employeesList = DynamicArray.fromList(objectMapper.readValue(inputStream, typeReference));
        }
        employeesMap.clear();
        for (Employee employee : employeesList) { // O(n)
            employeesMap.put(employee.getId().toUpperCase(), employee);
        }
    }

    public static void updateBookingsList() throws IOException {
        File file = new File("src/main/resources/com/example/travelproject/data/bookings.json");
        if (file.exists()) {
            TypeReference<ArrayList<Booking>> typeReference = new TypeReference<>() {};
            bookingsList = DynamicArray.fromList(objectMapper.readValue(file, typeReference));
        } else {
            // fallback to classpath for first run / fresh install
            InputStream inputStream = DataManager.class.getResourceAsStream(
                    "/com/example/travelproject/data/bookings.json");
            TypeReference<ArrayList<Booking>> typeReference = new TypeReference<>() {};
            bookingsList = DynamicArray.fromList(objectMapper.readValue(inputStream, typeReference));
        }
    }

    public static void updateClientsList() throws IOException {
        File file = new File("src/main/resources/com/example/travelproject/data/clients.json");
        if (file.exists()) {
            TypeReference<ArrayList<Client>> typeReference = new TypeReference<>() {};
            clientsList = DynamicArray.fromList(objectMapper.readValue(file, typeReference));
        } else {
            // fallback to classpath for first run / fresh install
            InputStream inputStream = DataManager.class.getResourceAsStream(
                    "/com/example/travelproject/data/clients.json");
            TypeReference<ArrayList<Client>> typeReference = new TypeReference<>() {};
            clientsList = DynamicArray.fromList(objectMapper.readValue(inputStream, typeReference));
        }
        passports.clear();
        for (Client client : clientsList) { // O(n)
            passports.add(client.getPassportID().toUpperCase());
        }
    }

    /*
    IMPROVEMENT 1 (time)
    before getEmployeeByID and getServiceByID were like this:
        for (Employee employee : getEmployeesList()) {
            if (employee.getId().equalsIgnoreCase(ID))
                return employee;
        }
        return null;
    this is O(n). the problem is jackson calls them for every service and every booking when
    loading the json files (setManagerID and setServiceID), so loading was O(n*m).
    now I put everything in a HashMap when the list is loaded and get() from the map is O(1).
    so loading is O(n) now. the map takes O(n) more memory but its ok.
    */
    public static Employee getEmployeeByID(String ID) throws IOException {
        if (ID == null) return null;
        return employeesMap.get(ID.toUpperCase()); // O(1)
    }

    public static Service getServiceByID(String ID) throws IOException {
        if (ID == null) return null;
        return servicesMap.get(ID.toUpperCase()); // O(1)
    }

    // O(n), loop over all services
    public static Service getServiceByName(String name) throws IOException {
        for (Service service : getServicesList()) {
            if (service.getName().equalsIgnoreCase(name))
                return service;
        }
        return null;
    }

    // O(n)
    public static Client getClientByID(String ID) throws IOException {
        for (Client client : getClientsList()) {
            if (client.getClientID().equalsIgnoreCase(ID))
                return client;
        }
        return null;
    }

    // O(n)
    public static Booking getBookingByID(String ID) throws IOException {
        for (Booking booking : getBookingsList()) {
            if (booking.getBookingID().equalsIgnoreCase(ID))
                return booking;
        }
        return null;
    }

    // O(n) time and space, copies the list
    public static void setServicesList(List<Service> newServices) throws IOException {
        servicesList = DynamicArray.fromList(newServices);
        servicesMap.clear();
        for (Service service : servicesList) {
            servicesMap.put(service.getServiceID().toUpperCase(), service);
        }
        saveServices();
    }

    /*
    IMPROVEMENT 3 (space)
    before ServicesScreen made a new list with hotels + tours (O(n)) and called setServicesList,
    which made another copy with new ArrayList<>(newServices) (O(n) again). but the screen
    changes the same Service objects that are already in servicesList, so these copies were
    not needed. now the screen just calls saveServices() which writes servicesList, so we don't
    make 2 extra copies of the services. (toList is still needed for jackson)
    */
    public static void saveServices() {
        try {
            File file = new File("src/main/resources/com/example/travelproject/data/services.json");

            // Tell Jackson to treat elements as Service (not Hotel/Tour) so @JsonTypeInfo fires
            objectMapper.writerWithDefaultPrettyPrinter()
                    .forType(objectMapper.getTypeFactory()
                            .constructCollectionType(List.class, Service.class))
                    .writeValue(file, servicesList.toList());
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed to write to JSON file.");
        }
    }

    // O(n) because we save the whole list to the file
    public static void addBookingToList(Booking booking) throws IOException {
        bookingsList.add(booking);
        File file = new File("src/main/resources/com/example/travelproject/data/bookings.json");
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, bookingsList.toList());
    }

    private static int lastBookingNumber = -1;

    // biggest BKG number + 1, and never a number we already gave out, so IDs stay unique, O(n)
    public static int nextBookingNumber() {
        int max = lastBookingNumber;
        for (Booking booking : bookingsList) {
            String id = booking.getBookingID();
            if (id == null || !id.startsWith("BKG-")) continue;
            try {
                max = Math.max(max, Integer.parseInt(id.substring(4)));
            } catch (NumberFormatException ignored) {
            }
        }
        lastBookingNumber = max + 1;
        return lastBookingNumber;
    }

    /**
     * Finds the given SalesManager in the employees list by ID, replaces their entry,
     * and writes the updated list back to employees.json (preserving type info).
     * O(n), loop to find the manager + saving
     */
    public static void updateManager(SalesManager manager) throws IOException {
        for (int i = 0; i < employeesList.size(); i++) {
            if (employeesList.get(i).getId().equalsIgnoreCase(manager.getId())) {
                employeesList.set(i, manager);
                break;
            }
        }
        employeesMap.put(manager.getId().toUpperCase(), manager);
        File file = new File("src/main/resources/com/example/travelproject/data/employees.json");
        objectMapper.writerWithDefaultPrettyPrinter()
                .forType(objectMapper.getTypeFactory()
                        .constructCollectionType(List.class, Employee.class))
                .writeValue(file, employeesList.toList());
    }

    /**
     * Returns true if a client with the same passport ID already exists in the list.
     */
    public static boolean checkClientRegistration(Client client) {
        return passports.contains(client.getPassportID().toUpperCase()); // O(1)
    }

    /*
    IMPROVEMENT 2 (time)
    before checkClientRegistration had a loop over all clients (O(n)) and addClients called it
    inside its own loop, so it was O(m*n) (m = new clients, n = all clients).
    now passports are in a HashSet, contains() and add() are O(1), so the loop is O(m)
    and the whole method is O(m + n) because saving the file is O(n).
    */
    public static void addClients(List<Client> newClients) throws IOException {
        for (Client client : newClients) { // m times
            if (!checkClientRegistration(client)) { // O(1)
                clientsList.add(client);
                passports.add(client.getPassportID().toUpperCase());
            }
        }
        File file = new File("src/main/resources/com/example/travelproject/data/clients.json");
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, clientsList.toList());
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

    /*
    TIME COMPLEXITY
    - getters and get...Number methods: O(1), size is saved in DynamicArray
    - getEmployeeByID, getServiceByID: O(1) because of HashMap (was O(n))
    - checkClientRegistration: O(1) because of HashSet (was O(n))
    - getServiceByName, getClientByID, getBookingByID: O(n), one loop
    - getHotelsList, getToursList: O(n), one loop over services
    - update...List methods: O(n), jackson reads n objects and then one loop to fill the map.
      setManagerID/setServiceID are called for every object but they are O(1) now
    - addEmployee, addBooking, addService, addClient: they write to file and read the list again so O(n)
    - addBookingToList, saveServices, setServicesList: O(n) because whole list is written to the file
    - updateManager: O(n), loop to find the manager and then save
    - addClients: O(m + n) (was O(m*n))

    SPACE COMPLEXITY
    - the 4 lists are O(n) and the maps and the set are also O(n) (same objects, only references)
    - getters, ...ByID, checkClientRegistration: O(1) extra
    - getHotelsList, getToursList: O(n) extra, new list every time
    - update...List: O(n), jackson makes an ArrayList and then we copy it into DynamicArray
    - saving methods: O(n) because toList() makes a list for jackson
    - addClients: O(1) extra besides saving
    */
}
