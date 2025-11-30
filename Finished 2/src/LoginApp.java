import java.util.Scanner;

import auth.AuthService;
import dao.CustomerDao;
import dao.PaymentDao;
import dao.ReservationDao;
import dao.ReservationServiceDao;
import dao.RoomDao;
import dao.ServiceDao;
import models.Reservation;
import models.Service;
import models.User;
import utils.BillingUtil;

public class LoginApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AuthService authService = new AuthService();

        System.out.println("===== HOTEL MANAGEMENT LOGIN =====");
        System.out.print("Username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Password: ");
        String password = scanner.nextLine().trim();

        User loggedIn = authService.login(username, password);
        if (loggedIn == null) {
            System.out.println("❌ Login failed. Exiting...");
            scanner.close();
            return;
        }

        String role = loggedIn.getRole().toUpperCase();
        if (role.equals("ADMIN")) {
            showAdminMenu(scanner, loggedIn);
        } else if (role.equals("STAFF")) {
            showStaffMenu(scanner, loggedIn);
        } else {
            System.out.println("⚠️ Unknown role: " + loggedIn.getRole());
        }
        scanner.close();
    }

    // ================= ADMIN MENU =================
    private static void showAdminMenu(Scanner scanner, User user) {
        RoomDao roomDao = new RoomDao();
        ReservationDao reservationDao = new ReservationDao();
        PaymentDao paymentDao = new PaymentDao();
        ServiceDao serviceDao = new ServiceDao();
        ReservationServiceDao rsDao = new ReservationServiceDao();

        while (true) {
            System.out.println("\n===== ADMIN MENU =====");
            System.out.println("Welcome, " + user.getUsername() + "!");
            System.out.println("1. Manage Rooms");
            System.out.println("2. View All Reservations");
            System.out.println("3. View Available Rooms");
            System.out.println("4. Check-In Guest");
            System.out.println("5. Check-Out Guest");
            System.out.println("6. Add Service to Reservation");
            System.out.println("7. View Reservation Services");
            System.out.println("0. Logout");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    manageRooms(scanner, roomDao);
                    break;

                case "2":
                    System.out.println("\n--- All Reservations ---");
                    reservationDao.getAllReservations().forEach(System.out::println);
                    break;

                case "3":
                    System.out.println("\n--- Available Rooms ---");
                    roomDao.getAvailableRooms().forEach(System.out::println);
                    break;

                case "4":
                    System.out.println("\n--- Check-In Guest ---");
                    System.out.print("Enter Reservation ID: ");
                    int resIdCheckIn = Integer.parseInt(scanner.nextLine());
                    Reservation resCheckIn = reservationDao.findById(resIdCheckIn);
                    if (resCheckIn == null) { System.out.println("❌ Reservation not found."); break; }
                    if (!resCheckIn.getStatus().equalsIgnoreCase("Booked")) {
                        System.out.println("⚠️ Only 'Booked' can be checked in. Current: " + resCheckIn.getStatus());
                        break;
                    }
                    if (reservationDao.updateStatus(resIdCheckIn, "Checked-In")) {
                        roomDao.updateRoomStatus(resCheckIn.getRoomId(), "Occupied");
                    }
                    break;

                case "5":
                    System.out.println("\n--- Check-Out Guest ---");
                    System.out.print("Enter Reservation ID: ");
                    int resIdCheckOut = Integer.parseInt(scanner.nextLine());

                    Reservation resCheckOut = reservationDao.findById(resIdCheckOut);
                    if (resCheckOut == null) { System.out.println("❌ Reservation not found."); break; }
                    if (!resCheckOut.getStatus().equalsIgnoreCase("Checked-In")) {
                        System.out.println("⚠️ Only 'Checked-In' can be checked out. Current: " + resCheckOut.getStatus());
                        break;
                    }

                    // --- Compute suggested total ---
                    BillingUtil.Breakdown bill = BillingUtil.computeTotal(resIdCheckOut, reservationDao, roomDao, rsDao);
                    if (bill == null) { System.out.println("❌ Unable to compute total."); break; }

                    System.out.printf("📄 Charges → Nights: %d × %.2f = %.2f | Services: %.2f | Suggested Total: %.2f%n",
                            bill.nights, bill.roomRate, bill.roomSubtotal, bill.servicesTotal, bill.grandTotal);

                    System.out.print("Charge amount [press ENTER for suggested]: ");
                    String amtStr = scanner.nextLine().trim();
                    double amount = amtStr.isEmpty() ? bill.grandTotal : safeParseOrDefault(amtStr, bill.grandTotal);

                    System.out.print("Payment method (Cash/Card): ");
                    String method = scanner.nextLine();

                    int paymentId = paymentDao.createPayment(resIdCheckOut, amount, method, "Paid");
                    if (paymentId == -1) { System.out.println("❌ Payment could not be recorded. Aborting check-out."); break; }

                    if (reservationDao.updateStatus(resIdCheckOut, "Checked-Out")) {
                        roomDao.updateRoomStatus(resCheckOut.getRoomId(), "Available");
                        System.out.println("✅ Check-out complete. Payment ID: " + paymentId);
                    }
                    break;

                case "6":
                    System.out.println("\n--- Add Service to Reservation ---");
                    System.out.print("Reservation ID: ");
                    int rId = Integer.parseInt(scanner.nextLine());
                    System.out.println("\nAvailable Services:");
                    serviceDao.getAllServices().forEach(System.out::println);
                    System.out.print("Service ID: ");
                    int sId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Quantity (default 1): ");
                    String qStr = scanner.nextLine();
                    int qty = (qStr.isBlank() ? 1 : Integer.parseInt(qStr));
                    Service svc = serviceDao.findById(sId);
                    if (svc == null) { System.out.println("❌ Service not found."); break; }
                    rsDao.addServiceToReservation(rId, sId, qty, svc.getPrice());
                    break;

                case "7":
                    System.out.println("\n--- Reservation Services ---");
                    System.out.print("Reservation ID: ");
                    int rId2 = Integer.parseInt(scanner.nextLine());
                    var lines = rsDao.listReservationServices(rId2);
                    if (lines.isEmpty()) {
                        System.out.println("No services added.");
                    } else {
                        lines.forEach(System.out::println);
                        double total = rsDao.totalForReservation(rId2);
                        System.out.printf("Total services amount: %.2f%n", total);
                    }
                    break;

                case "0":
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("⚠️ Invalid option.");
            }
        }
    }

    private static void manageRooms(Scanner scanner, RoomDao roomDao) {
        while (true) {
            System.out.println("\n--- Manage Rooms ---");
            System.out.println("1. View All Rooms");
            System.out.println("2. Add New Room");
            System.out.println("3. Update Room Status");
            System.out.println("0. Back");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.println("\nAll Rooms:");
                    roomDao.getAllRooms().forEach(System.out::println);
                    break;

                case "2":
                    System.out.print("Room Number: ");
                    String roomNumber = scanner.nextLine();
                    System.out.print("Room Type (Standard/Deluxe/Suite): ");
                    String roomType = scanner.nextLine();
                    System.out.print("Price per Night: ");
                    double price = Double.parseDouble(scanner.nextLine());
                    System.out.print("Initial Status (Available/Occupied/Maintenance): ");
                    String status = scanner.nextLine();
                    roomDao.addRoom(roomNumber, roomType, price, status);
                    break;

                case "3":
                    System.out.print("Room ID to update: ");
                    int roomId = Integer.parseInt(scanner.nextLine());
                    System.out.print("New Status (Available/Occupied/Maintenance): ");
                    String newStatus = scanner.nextLine();
                    roomDao.updateRoomStatus(roomId, newStatus);
                    break;

                case "0":
                    return;

                default:
                    System.out.println("⚠️ Invalid option.");
            }
        }
    }

    // ================= STAFF MENU =================
    private static void showStaffMenu(Scanner scanner, User user) {
        CustomerDao customerDao = new CustomerDao();
        ReservationDao reservationDao = new ReservationDao();
        RoomDao roomDao = new RoomDao();
        PaymentDao paymentDao = new PaymentDao();
        ServiceDao serviceDao = new ServiceDao();
        ReservationServiceDao rsDao = new ReservationServiceDao();

        while (true) {
            System.out.println("\n===== STAFF MENU =====");
            System.out.println("Welcome, " + user.getUsername() + "!");
            System.out.println("1. Create Reservation");
            System.out.println("2. View All Reservations");
            System.out.println("3. View Available Rooms");
            System.out.println("4. Check-In Guest");
            System.out.println("5. Check-Out Guest");
            System.out.println("6. Add Service to Reservation");
            System.out.println("7. View Reservation Services");
            System.out.println("0. Logout");
            System.out.print("Choose option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.println("\n--- Create Reservation (Staff) ---");
                    System.out.print("Customer First Name: ");
                    String firstName = scanner.nextLine();
                    System.out.print("Customer Last Name: ");
                    String lastName = scanner.nextLine();
                    System.out.print("Customer Phone: ");
                    String phone = scanner.nextLine();
                    System.out.print("Customer Email: ");
                    String email = scanner.nextLine();

                    int customerId = customerDao.createCustomer(firstName, lastName, phone, email);
                    if (customerId == -1) { System.out.println("❌ Failed to create customer."); break; }

                    System.out.println("\n--- Available Rooms ---");
                    roomDao.getAvailableRooms().forEach(System.out::println);

                    System.out.print("Select Room ID: ");
                    int roomId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Check-in Date (YYYY-MM-DD): ");
                    String checkIn = scanner.nextLine();
                    System.out.print("Check-out Date (YYYY-MM-DD): ");
                    String checkOut = scanner.nextLine();

                    reservationDao.createReservationByStaff(
                            customerId, roomId, checkIn, checkOut, user.getUserId()
                    );
                    break;

                case "2":
                    System.out.println("\n--- All Reservations ---");
                    reservationDao.getAllReservations().forEach(System.out::println);
                    break;

                case "3":
                    System.out.println("\n--- Available Rooms ---");
                    roomDao.getAvailableRooms().forEach(System.out::println);
                    break;

                case "4":
                    System.out.println("\n--- Check-In Guest ---");
                    System.out.print("Enter Reservation ID: ");
                    int resIdCheckIn = Integer.parseInt(scanner.nextLine());
                    Reservation resCheckIn = reservationDao.findById(resIdCheckIn);
                    if (resCheckIn == null) { System.out.println("❌ Reservation not found."); break; }
                    if (!resCheckIn.getStatus().equalsIgnoreCase("Booked")) {
                        System.out.println("⚠️ Only 'Booked' can be checked in. Current: " + resCheckIn.getStatus());
                        break;
                    }
                    if (reservationDao.updateStatus(resIdCheckIn, "Checked-In")) {
                        roomDao.updateRoomStatus(resCheckIn.getRoomId(), "Occupied");
                    }
                    break;

                case "5":
                    System.out.println("\n--- Check-Out Guest ---");
                    System.out.print("Enter Reservation ID: ");
                    int resIdCheckOut = Integer.parseInt(scanner.nextLine());

                    Reservation resCheckOut = reservationDao.findById(resIdCheckOut);
                    if (resCheckOut == null) { System.out.println("❌ Reservation not found."); break; }
                    if (!resCheckOut.getStatus().equalsIgnoreCase("Checked-In")) {
                        System.out.println("⚠️ Only 'Checked-In' can be checked out. Current: " + resCheckOut.getStatus());
                        break;
                    }

                    // --- Compute suggested total ---
                    BillingUtil.Breakdown bill = BillingUtil.computeTotal(resIdCheckOut, reservationDao, roomDao, rsDao);
                    if (bill == null) { System.out.println("❌ Unable to compute total."); break; }

                    System.out.printf("📄 Charges → Nights: %d × %.2f = %.2f | Services: %.2f | Suggested Total: %.2f%n",
                            bill.nights, bill.roomRate, bill.roomSubtotal, bill.servicesTotal, bill.grandTotal);

                    // Allow override, default to suggested if blank
                    System.out.print("Charge amount [press ENTER for suggested]: ");
                    String amtStr = scanner.nextLine().trim();
                    double amount = amtStr.isEmpty() ? bill.grandTotal : safeParseOrDefault(amtStr, bill.grandTotal);

                    System.out.print("Payment method (Cash/Card): ");
                    String method = scanner.nextLine();

                    int paymentId = paymentDao.createPayment(resIdCheckOut, amount, method, "Paid");
                    if (paymentId == -1) { System.out.println("❌ Payment could not be recorded. Aborting check-out."); break; }

                    if (reservationDao.updateStatus(resIdCheckOut, "Checked-Out")) {
                        roomDao.updateRoomStatus(resCheckOut.getRoomId(), "Available");
                        System.out.println("✅ Check-out complete. Payment ID: " + paymentId);
                    }
                    break;

                case "6":
                    System.out.println("\n--- Add Service to Reservation ---");
                    System.out.print("Reservation ID: ");
                    int rId = Integer.parseInt(scanner.nextLine());
                    System.out.println("\nAvailable Services:");
                    serviceDao.getAllServices().forEach(System.out::println);
                    System.out.print("Service ID: ");
                    int sId = Integer.parseInt(scanner.nextLine());
                    System.out.print("Quantity (default 1): ");
                    String qStr = scanner.nextLine();
                    int qty = (qStr.isBlank() ? 1 : Integer.parseInt(qStr));
                    Service svc = serviceDao.findById(sId);
                    if (svc == null) { System.out.println("❌ Service not found."); break; }
                    rsDao.addServiceToReservation(rId, sId, qty, svc.getPrice());
                    break;

                case "7":
                    System.out.println("\n--- Reservation Services ---");
                    System.out.print("Reservation ID: ");
                    int rId2 = Integer.parseInt(scanner.nextLine());
                    var lines = rsDao.listReservationServices(rId2);
                    if (lines.isEmpty()) {
                        System.out.println("No services added.");
                    } else {
                        lines.forEach(System.out::println);
                        double total = rsDao.totalForReservation(rId2);
                        System.out.printf("Total services amount: %.2f%n", total);
                    }
                    break;

                case "0":
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("⚠️ Invalid option.");
            }
        }
    }

    // small helper for number parsing
    private static double safeParseOrDefault(String s, double def) {
        try { return Double.parseDouble(s); } catch (Exception e) { return def; }
    }
}
