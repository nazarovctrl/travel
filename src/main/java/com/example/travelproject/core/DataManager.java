package com.example.travelproject.core;

import com.example.travelproject.core.booking.*;
import com.example.travelproject.core.model.*;
import com.example.travelproject.core.notification.*;
import com.example.travelproject.core.search.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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

    // step 3
    private static final String DATA_DIR = "src/main/resources/com/example/travelproject/data/";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final ChangeHistory changes = new ChangeHistory();
    private static final SmsQueue smsQueue = new SmsQueue(DATA_DIR + "sms_outbox.txt");
    private static final ReceiptQueue receiptQueue = new ReceiptQueue(DATA_DIR + "receipts.txt");
    private static final ServiceCache searchCache = new ServiceCache();
    // 3 wrong card payments in 5 minutes -> card is blocked, and 10 seconds between tries
    private static final AttemptLimiter cardLimiter =
            new AttemptLimiter(3, Duration.ofMinutes(5), Duration.ofSeconds(10));

    // step 4: true = our own linked lists, false = java.util.LinkedList
    private static final boolean MANUAL_LISTS = true;
    private static final int REMINDER_DAYS = 3;
    private static final UpcomingTripsOperations upcomingTrips =
            MANUAL_LISTS ? new UpcomingTripsManual() : new UpcomingTrips();
    private static final ManagerRotationOperations managerRotation =
            MANUAL_LISTS ? new ManagerRotationManual() : new ManagerRotation();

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
        loadSmsQueue();
        fillUpcomingTrips();
        fillManagerRotation();
        sendReminders(); // also sends messages left from last time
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
        searchCache.clear(); // services changed, cached results can be wrong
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
        saveBookings();
        if (needsReminder(booking)) upcomingTrips.addTrip(booking);
        moveTurnAfter((SalesManager) booking.getManager());

        changes.record(new ChangeHistory.Change("BOOKING", booking,
                "booking " + booking.getBookingID() + " (" + booking.getService().getName() + ")"));
        for (Client client : booking.getClientsList()) {
            smsQueue.addMessage(client.getPhoneNumber(), "Hi " + client.getName() + ", your booking "
                    + booking.getBookingID() + " for " + booking.getService().getName() + " ("
                    + booking.getServiceStart().format(DATE_FMT) + " - " + booking.getServiceFinish().format(DATE_FMT)
                    + ") is confirmed.");
        }
        sendSms();
        receiptQueue.addReceipt(booking);
        receiptQueue.writeAll();
        searchCache.clear();
    }

    // new hotel or tour: first in the list, announced to all clients by SMS, O(n + c)
    public static void addNewService(Service service) {
        servicesList.addAt(0, service);
        servicesMap.put(service.getServiceID().toUpperCase(), service);
        saveServices();
        changes.record(new ChangeHistory.Change("SERVICE", service,
                service.serviceType().toLowerCase() + " " + service.getName()));
        if (service.getActive()) {
            smsQueue.announceToAll(clientsList, "New " + service.serviceType().toLowerCase() + " from our agency: "
                    + service.getName() + " in " + service.getLocation() + ", from " + service.getPrice() + "$.");
            sendSms();
        }
    }

    // takes back the last booking or new service, returns what was undone (null = nothing).
    // SMS that are already sent can not be taken back, O(n)
    public static String undoLastChange() throws IOException {
        ChangeHistory.Change change = changes.undoLast();
        if (change == null) return null;
        if ("BOOKING".equals(change.getType())) {
            Booking booking = (Booking) change.getItem();
            bookingsList.remove(booking);
            saveBookings();
            upcomingTrips.removeTrip(booking); // no reminder for a cancelled trip
            moveTurnAfter(lastBookingManager());
            SalesManager manager = (SalesManager) getEmployeeByID(booking.getManagerID());
            if (manager != null && manager.getBookingsNumber() > 0) {
                manager.setBookingsNumber(manager.getBookingsNumber() - 1);
                updateManager(manager);
            }
            searchCache.clear();
        } else {
            Service service = (Service) change.getItem();
            servicesList.remove(service);
            servicesMap.remove(service.getServiceID().toUpperCase());
            saveServices();
        }
        return change.getDescription();
    }

    public static ChangeHistory getChanges() {
        return changes;
    }

    public static AttemptLimiter getCardLimiter() {
        return cardLimiter;
    }

    public static SmsQueue getSmsQueue() {
        return smsQueue;
    }

    public static ReceiptQueue getReceiptQueue() {
        return receiptQueue;
    }

    public static ServiceCache getSearchCache() {
        return searchCache;
    }

    private static void saveBookings() throws IOException {
        objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(DATA_DIR + "bookings.json"), bookingsList.toList());
    }

    private static boolean needsReminder(Booking booking) {
        return !booking.isReminderSent() && booking.getService() != null && booking.getServiceStart() != null
                && !booking.getServiceStart().isBefore(LocalDate.now());
    }

    // O(n^2) in the worst case, every trip looks for its place by date
    private static void fillUpcomingTrips() {
        for (Booking booking : bookingsList) {
            if (needsReminder(booking)) upcomingTrips.addTrip(booking);
        }
    }

    // reminder SMS for trips that start in the next 3 days
    private static void sendReminders() {
        List<Booking> soon = upcomingTrips.takeTripsBefore(LocalDate.now().plusDays(REMINDER_DAYS + 1));
        for (Booking booking : soon) {
            for (Client client : booking.getClientsList()) {
                smsQueue.addMessage(client.getPhoneNumber(), "Hi " + client.getName() + ", reminder: your trip "
                        + booking.getService().getName() + " (" + booking.getBookingID() + ") starts on "
                        + booking.getServiceStart().format(DATE_FMT) + ".");
            }
            booking.setReminderSent(true);
        }
        sendSms();
        if (soon.isEmpty()) return;
        try {
            saveBookings();
        } catch (IOException e) {
            System.err.println("Could not save sent reminders.");
        }
    }

    private static void fillManagerRotation() {
        for (Employee employee : employeesList) {
            if (employee instanceof SalesManager) managerRotation.addManager((SalesManager) employee);
        }
        moveTurnAfter(lastBookingManager());
    }

    private static void moveTurnAfter(SalesManager manager) {
        if (manager == null) return;
        if (manager == managerRotation.currentManager()) managerRotation.nextManager();
        else managerRotation.startAfter(manager); // somebody else was chosen by hand
    }

    // O(n)
    private static SalesManager lastBookingManager() {
        for (int i = bookingsList.size() - 1; i >= 0; i--) {
            if (bookingsList.get(i).getManager() != null) return (SalesManager) bookingsList.get(i).getManager();
        }
        return null;
    }

    public static UpcomingTripsOperations getUpcomingTrips() {
        return upcomingTrips;
    }

    public static ManagerRotationOperations getManagerRotation() {
        return managerRotation;
    }

    private static PriceListOperations newPriceList() {
        return MANUAL_LISTS ? new PriceListManual() : new PriceList();
    }

    // O(n^2) in the worst case, every service looks for its place by price
    public static DynamicArray<Service> sortByPrice(Iterable<Service> services, boolean cheapestFirst) {
        PriceListOperations prices = newPriceList();
        for (Service service : services) prices.addService(service);
        return cheapestFirst ? prices.cheapestFirst() : prices.expensiveFirst();
    }

    // closest cheaper and more expensive hotel (or tour) for this many clients
    public static String priceNeighboursOf(Service service, int clientsNum) throws IOException {
        PriceListOperations prices = newPriceList();
        for (Service other : servicesList) {
            if (!other.getActive() || other.getClass() != service.getClass()) continue;
            boolean fits = other instanceof Hotel ? ((Hotel) other).isAvailable(clientsNum)
                    : ((Tour) other).isAvailable(clientsNum);
            if (fits) prices.addService(other);
        }
        if (prices.size() < 2) return "No other options to compare.";
        return "Cheaper: " + priceText(prices.cheaperThan(service))
                + " · More expensive: " + priceText(prices.pricierThan(service));
    }

    private static String priceText(Service service) {
        return service == null ? "none" : service.getName() + ", " + service.getLocation()
                + " (" + service.getPrice() + "$)";
    }

    // sends the next batch and saves the ones still waiting
    private static void sendSms() {
        smsQueue.sendBatch(SmsQueue.BATCH_LIMIT);
        try {
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(DATA_DIR + "sms_queue.json"), smsQueue.pendingMessages());
        } catch (IOException e) {
            System.err.println("Could not save the SMS queue.");
        }
    }

    private static void loadSmsQueue() {
        File file = new File(DATA_DIR + "sms_queue.json");
        if (!file.exists()) return;
        try {
            List<SmsQueue.Sms> saved = objectMapper.readValue(file, new TypeReference<ArrayList<SmsQueue.Sms>>() {});
            for (SmsQueue.Sms sms : saved) smsQueue.addMessage(sms.getPhone(), sms.getText());
        } catch (IOException e) {
            System.err.println("Could not load the SMS queue.");
        }
    }

    // dynamic array: we don't know how many services match. same search again comes from the cache
    public static DynamicArray<Service> searchServices(String type, String from, String to, int clientsNum) throws IOException {
        String key = type + "|" + from + "|" + to + "|" + clientsNum;
        DynamicArray<Service> cached = searchCache.get(key);
        if (cached != null) return cached;

        DynamicArray<Service> results = new DynamicArray<>();
        for (Service service : servicesList) { // O(n)
            if (!service.getActive() || !service.getLocation().toLowerCase().contains(to.toLowerCase())) continue;
            if ("hotel".equals(type) && service instanceof Hotel) {
                if (((Hotel) service).isAvailable(clientsNum)) results.add(service);
            } else if ("tour".equals(type) && service instanceof Tour) {
                Tour tour = (Tour) service;
                if (tour.getStartLocation().toLowerCase().contains(from.toLowerCase())
                        && tour.isAvailable(clientsNum)) results.add(tour);
            }
        }
        results = sortByPrice(results, true);
        searchCache.put(key, results);
        return results;
    }

    // dynamic array: bookings of one service that are not over yet, O(n)
    public static DynamicArray<Booking> upcomingBookingsOf(Service service) {
        DynamicArray<Booking> result = new DynamicArray<>();
        LocalDate today = LocalDate.now();
        for (Booking booking : bookingsList) {
            if (booking.getService() == service && booking.getServiceStart() != null
                    && booking.getServiceFinish() != null && !booking.getServiceFinish().isBefore(today)) {
                result.add(booking);
            }
        }
        return result;
    }

    // "10 Jun – 25 Jun, 01 Jul – 08 Jul", O(n log n)
    public static String busyPeriodsOf(Service service) {
        BusyPeriods periods = new BusyPeriods();
        periods.merge(upcomingBookingsOf(service));
        return periods.asText();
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
