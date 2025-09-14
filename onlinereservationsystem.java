import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

// --- Data Model Classes ---

class User {
    private String loginId;
    private String password;

    public User(String loginId, String password) {
        this.loginId = loginId;
        this.password = password;
    }

    public String getLoginId() {
        return loginId;
    }

    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }
}

class Train {
    private int trainNumber;
    private String trainName;
    private String source;
    private String destination;
    private int availableSeats;

    public Train(int trainNumber, String trainName, String source, String destination, int availableSeats) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.availableSeats = availableSeats;
    }

    // Getters
    public int getTrainNumber() { return trainNumber; }
    public String getTrainName() { return trainName; }
    public String getSource() { return source; }
    public String getDestination() { return destination; }
    public int getAvailableSeats() { return availableSeats; }
    
    public void bookSeats(int num) {
        if (num <= availableSeats) {
            availableSeats -= num;
        }
    }
    
    public void cancelSeats(int num) {
        availableSeats += num;
    }

    @Override
    public String toString() {
        return String.format("Train No: %d, Name: %s, From: %s, To: %s, Seats Available: %d",
                trainNumber, trainName, source, destination, availableSeats);
    }
}

class Ticket {
    private static final AtomicInteger pnrCounter = new AtomicInteger(1000); // For unique PNR
    private String pnrNumber;
    private User passenger;
    private Train train;
    private String journeyDate;
    private String classType;
    private boolean isCancelled = false;

    public Ticket(User passenger, Train train, String journeyDate, String classType) {
        this.pnrNumber = "PNR" + pnrCounter.getAndIncrement();
        this.passenger = passenger;
        this.train = train;
        this.journeyDate = journeyDate;
        this.classType = classType;
    }
    
    // Getters
    public String getPnrNumber() { return pnrNumber; }
    public Train getTrain() { return train; }

    public void cancelTicket() {
        this.isCancelled = true;
        this.train.cancelSeats(1); // Assuming 1 ticket = 1 seat
    }
    
    @Override
    public String toString() {
        return String.format("PNR: %s\nPassenger: %s\nTrain: %s\nDate: %s\nClass: %s\nStatus: %s",
                pnrNumber, passenger.getLoginId(), train.getTrainName(), journeyDate, classType,
                isCancelled ? "Cancelled" : "Confirmed");
    }
}

// --- Main Application Class ---

public class ReservationSystem {
    private Map<String, User> users = new HashMap<>();
    private Map<Integer, Train> trains = new HashMap<>();
    private Map<String, Ticket> tickets = new HashMap<>();
    private User currentUser = null;
    private Scanner scanner = new Scanner(System.in);

    public ReservationSystem() {
        // Sample Data
        users.put("aditya", new User("aditya", "pass123"));
        trains.put(123, new Train(123, "Express One", "Pune", "Mumbai", 100));
        trains.put(456, new Train(456, "Super Fast", "Delhi", "Goa", 200));
    }

    public void start() {
        while (true) {
            if (currentUser == null) {
                showLoginMenu();
            } else {
                showMainMenu();
            }
        }
    }

    private void showLoginMenu() {
        System.out.println("\n===== Online Reservation System =====");
        System.out.println("1. Login");
        System.out.println("2. Exit");
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine();

        if ("1".equals(choice)) {
            login();
        } else if ("2".equals(choice)) {
            System.out.println("Exiting system. Goodbye!");
            System.exit(0);
        } else {
            System.out.println("Invalid option. Please try again.");
        }
    }

    private void login() {
        System.out.print("Enter Login ID: ");
        String loginId = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        User user = users.get(loginId);
        if (user != null && user.checkPassword(password)) {
            currentUser = user;
            System.out.println("Login successful!");
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    private void showMainMenu() {
        System.out.println("\n--- Main Menu ---");
        System.out.println("1. Reservation Form");
        System.out.println("2. Cancellation Form");
        System.out.println("3. Logout");
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine();

        switch (choice) {
            case "1": makeReservation(); break;
            case "2": cancelReservation(); break;
            case "3": logout(); break;
            default: System.out.println("Invalid option.");
        }
    }

    private void makeReservation() {
        System.out.println("\n--- Reservation Form ---");
        System.out.println("Available Trains:");
        trains.values().forEach(System.out::println);

        System.out.print("\nEnter Train Number to book: ");
        int trainNumber = Integer.parseInt(scanner.nextLine());
        Train selectedTrain = trains.get(trainNumber);

        if (selectedTrain == null) {
            System.out.println("Invalid Train Number.");
            return;
        }
        
        if (selectedTrain.getAvailableSeats() == 0) {
            System.out.println("Sorry, no seats available on this train.");
            return;
        }

        System.out.print("Enter Journey Date (YYYY-MM-DD): ");
        String date = scanner.nextLine();
        System.out.print("Enter Class Type (e.g., Sleeper, AC): ");
        String classType = scanner.nextLine();

        // Process booking
        selectedTrain.bookSeats(1); // Booking 1 seat
        Ticket newTicket = new Ticket(currentUser, selectedTrain, date, classType);
        tickets.put(newTicket.getPnrNumber(), newTicket);
        
        System.out.println("\nReservation Successful! Your PNR is: " + newTicket.getPnrNumber());
        System.out.println("--- Ticket Details ---");
        System.out.println(newTicket);
    }
    
    private void cancelReservation() {
        System.out.println("\n--- Cancellation Form ---");
        System.out.print("Enter your PNR Number to cancel: ");
        String pnr = scanner.nextLine();

        Ticket ticketToCancel = tickets.get(pnr);

        if (ticketToCancel == null) {
            System.out.println("Invalid PNR Number.");
            return;
        }
        
        System.out.println("\n--- Ticket Information ---");
        System.out.println(ticketToCancel);
        
        System.out.print("\nPress 'OK' to confirm cancellation: ");
        String confirmation = scanner.nextLine();

        if ("OK".equalsIgnoreCase(confirmation)) {
            ticketToCancel.cancelTicket();
            System.out.println("Your ticket has been successfully cancelled.");
        } else {
            System.out.println("Cancellation aborted.");
        }
    }

    private void logout() {
        currentUser = null;
        System.out.println("You have been logged out.");
    }
    
    public static void main(String[] args) {
        ReservationSystem rs = new ReservationSystem();
        rs.start();
    }
}