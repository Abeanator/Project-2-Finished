package dao;

import utils.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationServiceDao {

    // Add a service to a reservation (stores a price snapshot)
    public boolean addServiceToReservation(int reservationId, int serviceId, int quantity, double priceEach) {
        String sql = "INSERT INTO Reservation_Services (reservation_id, service_id, quantity, price_each) " +
                     "VALUES (?, ?, ?, ?) " +
                     "ON CONFLICT(reservation_id, service_id) DO UPDATE SET " +
                     "quantity = Reservation_Services.quantity + excluded.quantity";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ps.setInt(2, serviceId);
            ps.setInt(3, quantity);
            ps.setDouble(4, priceEach);
            ps.executeUpdate();
            System.out.println("✅ Service added to reservation.");
            return true;
        } catch (SQLException e) {
            System.out.println("❌ Error adding service to reservation: " + e.getMessage());
            return false;
        }
    }

    // List services on a reservation
    public List<String> listReservationServices(int reservationId) {
        List<String> rows = new ArrayList<>();
        String sql = "SELECT rs.service_id, s.name, rs.quantity, rs.price_each, " +
                     "(rs.quantity * rs.price_each) AS line_total " +
                     "FROM Reservation_Services rs " +
                     "JOIN Services s ON s.service_id = rs.service_id " +
                     "WHERE rs.reservation_id = ? " +
                     "ORDER BY s.name";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(
                    String.format("Service #%d - %s | qty=%d x %.2f = %.2f",
                        rs.getInt("service_id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price_each"),
                        rs.getDouble("line_total"))
                );
            }
        } catch (SQLException e) {
            System.out.println("❌ Error listing reservation services: " + e.getMessage());
        }
        return rows;
    }
 // In: src/dao/ReservationDao.java
    public List<models.Reservation> getAllReservationsList() {
        List<models.Reservation> list = new ArrayList<>();
        String sql = "SELECT reservation_id, customer_id, room_id, check_in_date, check_out_date, status, created_by " +
                     "FROM Reservations ORDER BY reservation_id DESC";
        try (Connection conn = utils.DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new models.Reservation(
                    rs.getInt("reservation_id"),
                    rs.getInt("customer_id"),
                    rs.getInt("room_id"),
                    rs.getString("check_in_date"),
                    rs.getString("check_out_date"),
                    rs.getString("status"),
                    (Integer) rs.getObject("created_by")
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error loading reservations: " + e.getMessage());
        }
        return list;
    }

    public List<models.Reservation> getReservationsByStatus(String status) {
        if (status == null || status.equalsIgnoreCase("All")) {
            return getAllReservationsList();
        }
        List<models.Reservation> list = new ArrayList<>();
        String sql = "SELECT reservation_id, customer_id, room_id, check_in_date, check_out_date, status, created_by " +
                     "FROM Reservations WHERE status = ? ORDER BY reservation_id DESC";
        try (Connection conn = utils.DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new models.Reservation(
                    rs.getInt("reservation_id"),
                    rs.getInt("customer_id"),
                    rs.getInt("room_id"),
                    rs.getString("check_in_date"),
                    rs.getString("check_out_date"),
                    rs.getString("status"),
                    (Integer) rs.getObject("created_by")
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error loading reservations by status: " + e.getMessage());
        }
        return list;
    }
    // Compute total services amount for a reservation
    public double totalForReservation(int reservationId) {
        String sql = "SELECT COALESCE(SUM(quantity * price_each), 0) AS total " +
                     "FROM Reservation_Services WHERE reservation_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reservationId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble("total");
        } catch (SQLException e) {
            System.out.println("❌ Error totaling reservation services: " + e.getMessage());
        }
        return 0.0;
    }
}
