import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class HotelReservationSystem {

    static Scanner scanner = new Scanner(System.in);
    static final Path ROOMS_FILE = Path.of("rooms.txt");
    static final Path BOOKINGS_FILE = Path.of("bookings.txt");

    static List<Room> rooms = new ArrayList<>();
    static List<Reservation> reservations = new ArrayList<>();

    public static void main(String[] args) {
        loadData();

        while (true) {
            System.out.println("\n==============================================");
            System.out.println("       HOTEL RESERVATION SYSTEM");
            System.out.println("==============================================");
            System.out.println("1. Search and Book Room");
            System.out.println("2. View Booking Details");
            System.out.println("3. Cancel Reservation");
            System.out.println("4. View All Reservations");
            System.out.println("5. Exit");
            System.out.print("Enter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    searchAndBookRoom();
                    break;
                case "2":
                    viewBookingDetails();
                    break;
                case "3":
                    cancelReservation();
                    break;
                case "4":
                    viewAllReservations();
                    break;
                case "5":
                    System.out.println("Thank you for using the system.");
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    static void loadData() {
        try {
            if (!Files.exists(ROOMS_FILE)) {
                rooms.add(new Room("101", "Standard", 2, 2000));
                rooms.add(new Room("102", "Standard", 2, 2000));
                rooms.add(new Room("103", "Standard", 2, 2000));
                rooms.add(new Room("201", "Deluxe", 3, 3500));
                rooms.add(new Room("202", "Deluxe", 3, 3500));
                rooms.add(new Room("301", "Suite", 4, 6000));
                rooms.add(new Room("302", "Suite", 4, 6000));
                saveRooms();
            } else {
                for (String line : Files.readAllLines(ROOMS_FILE, StandardCharsets.UTF_8)) {
                    if (!line.trim().isEmpty()) {
                        String[] data = line.split("\\|");
                        rooms.add(new Room(
                                data[0],
                                data[1],
                                Integer.parseInt(data[2]),
                                Double.parseDouble(data[3])
                        ));
                    }
                }
            }

            if (Files.exists(BOOKINGS_FILE)) {
                for (String line : Files.readAllLines(BOOKINGS_FILE, StandardCharsets.UTF_8)) {
                    if (!line.trim().isEmpty()) {
                        String[] data = line.split("\\|");
                        reservations.add(new Reservation(
                                data[0], data[1], data[2], data[3], data[4],
                                LocalDate.parse(data[5]),
                                LocalDate.parse(data[6]),
                                Integer.parseInt(data[7]),
                                Integer.parseInt(data[8]),
                                Double.parseDouble(data[9]),
                                data[10], data[11], data[12]
                        ));
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error loading data: " + e.getMessage());
        }
    }

    static void saveRooms() {
        List<String> lines = new ArrayList<>();

        for (Room room : rooms) {
            lines.add(room.roomNumber + "|" + room.category + "|" +
                    room.capacity + "|" + room.pricePerNight);
        }

        try {
            Files.write(ROOMS_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Error saving rooms.");
        }
    }

    static void saveReservations() {
        List<String> lines = new ArrayList<>();

        for (Reservation reservation : reservations) {
            lines.add(reservation.toFileString());
        }

        try {
            Files.write(BOOKINGS_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Error saving bookings.");
        }
    }

    static void searchAndBookRoom() {
        System.out.println("\n--- Search Available Rooms ---");

        LocalDate checkIn = readDate("Enter check-in date (YYYY-MM-DD): ");
        LocalDate checkOut;

        do {
            checkOut = readDate("Enter check-out date (YYYY-MM-DD): ");

            if (!checkOut.isAfter(checkIn)) {
                System.out.println("Check-out date must be after check-in date.");
            }
        } while (!checkOut.isAfter(checkIn));

        int guests = readPositiveInteger("Number of guests: ");

        System.out.print("Room category (Standard/Deluxe/Suite or press Enter for all): ");
        String category = scanner.nextLine().trim();

        List<Room> availableRooms = new ArrayList<>();

        for (Room room : rooms) {
            boolean categoryMatch = category.isEmpty()
                    || room.category.equalsIgnoreCase(category);

            if (room.capacity >= guests
                    && categoryMatch
                    && isRoomAvailable(room.roomNumber, checkIn, checkOut)) {
                availableRooms.add(room);
            }
        }

        if (availableRooms.isEmpty()) {
            System.out.println("No rooms available for your search.");
            return;
        }

        System.out.println("\nAvailable Rooms:");
        System.out.println("------------------------------------------------");
        System.out.printf("%-10s %-12s %-10s %-12s%n",
                "Room No.", "Category", "Capacity", "Price/Night");
        System.out.println("------------------------------------------------");

        for (Room room : availableRooms) {
            System.out.printf("%-10s %-12s %-10d Rs. %.2f%n",
                    room.roomNumber, room.category,
                    room.capacity, room.pricePerNight);
        }

        System.out.print("\nEnter room number to book: ");
        String selectedRoomNumber = scanner.nextLine().trim();

        Room selectedRoom = null;

        for (Room room : availableRooms) {
            if (room.roomNumber.equals(selectedRoomNumber)) {
                selectedRoom = room;
                break;
            }
        }

        if (selectedRoom == null) {
            System.out.println("Invalid room number.");
            return;
        }

        System.out.print("Enter guest name: ");
        String guestName = scanner.nextLine().trim();

        System.out.print("Enter phone number: ");
        String phone = scanner.nextLine().trim();

        if (guestName.isEmpty() || phone.isEmpty()) {
            System.out.println("Guest name and phone number are required.");
            return;
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        double totalAmount = selectedRoom.pricePerNight * nights;

        System.out.println("\n--- Payment Simulation ---");
        System.out.println("Total nights: " + nights);
        System.out.println("Total amount: Rs. " + totalAmount);
        System.out.print("Payment method (Card/UPI/Cash): ");
        String paymentMethod = scanner.nextLine().trim();

        if (paymentMethod.isEmpty()) {
            paymentMethod = "Cash";
        }

        System.out.print("Confirm payment and booking? (yes/no): ");
        String confirmation = scanner.nextLine().trim();

        if (!confirmation.equalsIgnoreCase("yes")) {
            System.out.println("Booking cancelled.");
            return;
        }

        String bookingId = "HRS-" + UUID.randomUUID()
                .toString()
                .substring(0, 6)
                .toUpperCase();

        Reservation reservation = new Reservation(
                bookingId,
                guestName,
                phone,
                selectedRoom.roomNumber,
                selectedRoom.category,
                checkIn,
                checkOut,
                guests,
                (int) nights,
                totalAmount,
                paymentMethod,
                "Paid (Simulated)",
                "Confirmed"
        );

        reservations.add(reservation);
        saveReservations();

        System.out.println("\nBooking successful.");
        System.out.println("Your Booking ID: " + bookingId);
        displayReservation(reservation);
    }

    static boolean isRoomAvailable(String roomNumber, LocalDate checkIn, LocalDate checkOut) {
        for (Reservation reservation : reservations) {
            boolean dateOverlap = checkIn.isBefore(reservation.checkOut)
                    && checkOut.isAfter(reservation.checkIn);

            if (reservation.roomNumber.equals(roomNumber)
                    && reservation.status.equalsIgnoreCase("Confirmed")
                    && dateOverlap) {
                return false;
            }
        }

        return true;
    }

    static void viewBookingDetails() {
        System.out.print("Enter booking ID: ");
        String bookingId = scanner.nextLine().trim();

        Reservation reservation = findReservation(bookingId);

        if (reservation == null) {
            System.out.println("Booking not found.");
            return;
        }

        displayReservation(reservation);
    }

    static void cancelReservation() {
        System.out.print("Enter booking ID to cancel: ");
        String bookingId = scanner.nextLine().trim();

        Reservation reservation = findReservation(bookingId);

        if (reservation == null) {
            System.out.println("Booking not found.");
            return;
        }

        if (reservation.status.equalsIgnoreCase("Cancelled")) {
            System.out.println("This booking is already cancelled.");
            return;
        }

        displayReservation(reservation);

        System.out.print("Confirm cancellation? (yes/no): ");
        String confirmation = scanner.nextLine().trim();

        if (confirmation.equalsIgnoreCase("yes")) {
            reservation.status = "Cancelled";
            reservation.paymentStatus = "Refund Initiated (Simulated)";
            saveReservations();

            System.out.println("Reservation cancelled successfully.");
            System.out.println("Refund initiated (simulation).");
        } else {
            System.out.println("Cancellation stopped.");
        }
    }

    static void viewAllReservations() {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found.");
            return;
        }

        System.out.println("\n--- All Reservations ---");
        System.out.println("--------------------------------------------------------------------------");
        System.out.printf("%-13s %-18s %-8s %-22s %-12s%n",
                "Booking ID", "Guest", "Room", "Stay Dates", "Status");
        System.out.println("--------------------------------------------------------------------------");

        for (Reservation reservation : reservations) {
            System.out.printf("%-13s %-18s %-8s %-22s %-12s%n",
                    reservation.bookingId,
                    reservation.guestName,
                    reservation.roomNumber,
                    reservation.checkIn + " to " + reservation.checkOut,
                    reservation.status);
        }
    }

    static Reservation findReservation(String bookingId) {
        for (Reservation reservation : reservations) {
            if (reservation.bookingId.equalsIgnoreCase(bookingId)) {
                return reservation;
            }
        }

        return null;
    }

    static void displayReservation(Reservation reservation) {
        System.out.println("\n----------------------------------------");
        System.out.println("           BOOKING DETAILS");
        System.out.println("----------------------------------------");
        System.out.println("Booking ID      : " + reservation.bookingId);
        System.out.println("Guest Name      : " + reservation.guestName);
        System.out.println("Phone Number    : " + reservation.phone);
        System.out.println("Room Number     : " + reservation.roomNumber);
        System.out.println("Room Category   : " + reservation.roomCategory);
        System.out.println("Check-in Date   : " + reservation.checkIn);
        System.out.println("Check-out Date  : " + reservation.checkOut);
        System.out.println("Guests          : " + reservation.guests);
        System.out.println("Nights          : " + reservation.nights);
        System.out.println("Total Amount    : Rs. " + reservation.totalAmount);
        System.out.println("Payment Method  : " + reservation.paymentMethod);
        System.out.println("Payment Status  : " + reservation.paymentStatus);
        System.out.println("Booking Status  : " + reservation.status);
        System.out.println("----------------------------------------");
    }

    static LocalDate readDate(String message) {
        while (true) {
            try {
                System.out.print(message);
                LocalDate date = LocalDate.parse(scanner.nextLine().trim());

                if (date.isBefore(LocalDate.now())) {
                    System.out.println("Please enter today's date or a future date.");
                    continue;
                }

                return date;

            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use YYYY-MM-DD format.");
            }
        }
    }

    static int readPositiveInteger(String message) {
        while (true) {
            try {
                System.out.print(message);
                int value = Integer.parseInt(scanner.nextLine().trim());

                if (value > 0) {
                    return value;
                }

                System.out.println("Enter a positive number.");

            } catch (NumberFormatException e) {
                System.out.println("Enter a valid whole number.");
            }
        }
    }

    static class Room {
        String roomNumber;
        String category;
        int capacity;
        double pricePerNight;

        Room(String roomNumber, String category, int capacity, double pricePerNight) {
            this.roomNumber = roomNumber;
            this.category = category;
            this.capacity = capacity;
            this.pricePerNight = pricePerNight;
        }
    }

    static class Reservation {
        String bookingId;
        String guestName;
        String phone;
        String roomNumber;
        String roomCategory;
        LocalDate checkIn;
        LocalDate checkOut;
        int guests;
        int nights;
        double totalAmount;
        String paymentMethod;
        String paymentStatus;
        String status;

        Reservation(String bookingId, String guestName, String phone,
                    String roomNumber, String roomCategory,
                    LocalDate checkIn, LocalDate checkOut,
                    int guests, int nights, double totalAmount,
                    String paymentMethod, String paymentStatus,
                    String status) {

            this.bookingId = bookingId;
            this.guestName = guestName;
            this.phone = phone;
            this.roomNumber = roomNumber;
            this.roomCategory = roomCategory;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            this.guests = guests;
            this.nights = nights;
            this.totalAmount = totalAmount;
            this.paymentMethod = paymentMethod;
            this.paymentStatus = paymentStatus;
            this.status = status;
        }

        String toFileString() {
            return bookingId + "|" +
                    guestName.replace("|", "/") + "|" +
                    phone.replace("|", "/") + "|" +
                    roomNumber + "|" +
                    roomCategory + "|" +
                    checkIn + "|" +
                    checkOut + "|" +
                    guests + "|" +
                    nights + "|" +
                    totalAmount + "|" +
                    paymentMethod.replace("|", "/") + "|" +
                    paymentStatus + "|" +
                    status;
        }
    }
}