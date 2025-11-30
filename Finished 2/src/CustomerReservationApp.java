
import java.util.Scanner;
import dao.CustomerDao;
import dao.ReservationDao;

public class CustomerReservationApp {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CustomerDao customerDao = new CustomerDao();
        ReservationDao reservationDao = new ReservationDao();

        System.out.println("===== ONLINE RESERVATION =====");

        System.out.print("First Name: ");
        String firstName = scanner.nextLine();

        System.out.print("Last Name: ");
        String lastName = scanner.nextLine();

        System.out.print("Phone: ");
        String phone = scanner.nextLine();

        System.out.print("Email: ");
        String email = scanner.nextLine();

        int customerId = customerDao.createCustomer(firstName, lastName, phone, email);
        if (customerId == -1) {
            System.out.println("❌ Unable to save your details. Please try again later.");
            return;
        }

        System.out.print("Room ID: ");
        int roomId = Integer.parseInt(scanner.nextLine());

        System.out.print("Check-in Date (YYYY-MM-DD): ");
        String checkIn = scanner.nextLine();

        System.out.print("Check-out Date (YYYY-MM-DD): ");
        String checkOut = scanner.nextLine();

        int resId = reservationDao.createReservationByCustomer(customerId, roomId, checkIn, checkOut);
        if (resId != -1) {
            System.out.println("✅ Reservation created! Your reservation ID is: " + resId);
            System.out.println("Status: Booked (pending staff processing/check-in).");
        }

        scanner.close();
    }
}
