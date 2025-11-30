package dao;

import models.Payment;
import utils.DbConnection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PaymentDao {

    public int createPayment(int reservationId,
                             double amount,
                             String method,
                             String status) {

        String sql = "INSERT INTO Payments " +
                     "(reservation_id, amount, payment_date, method, status) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, reservationId);
            stmt.setDouble(2, amount);
            stmt.setString(3, LocalDateTime.now().toString()); // ISO timestamp
            stmt.setString(4, method);
            stmt.setString(5, status);

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int paymentId = rs.getInt(1);
                System.out.println("✅ Payment recorded with ID: " + paymentId);
                return paymentId;
            }

        } catch (SQLException e) {
            System.out.println("❌ Error creating payment: " + e.getMessage());
        }

        return -1;
    }

    public List<Payment> getPaymentsByReservation(int reservationId) {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT payment_id, reservation_id, amount, payment_date, method, status " +
                     "FROM Payments WHERE reservation_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(new Payment(
                        rs.getInt("payment_id"),
                        rs.getInt("reservation_id"),
                        rs.getDouble("amount"),
                        rs.getString("payment_date"),
                        rs.getString("method"),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            System.out.println("❌ Error fetching payments by reservation: " + e.getMessage());
        }

        return list;
    }

    public List<Payment> getAllPayments() {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT payment_id, reservation_id, amount, payment_date, method, status FROM Payments";

        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Payment(
                        rs.getInt("payment_id"),
                        rs.getInt("reservation_id"),
                        rs.getDouble("amount"),
                        rs.getString("payment_date"),
                        rs.getString("method"),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            System.out.println("❌ Error fetching all payments: " + e.getMessage());
        }

        return list;
    }
}
