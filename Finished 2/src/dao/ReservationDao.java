package dao;

import models.Reservation;
import utils.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDao {

    // ================= CREATE =================

    // Staff-created (created_by = staff user_id)
    public int createReservationByStaff(int customerId, int roomId,
                                        String checkInDate, String checkOutDate,
                                        int createdByUserId) {

        String sql = "INSERT INTO Reservations " +
                "(customer_id, room_id, check_in_date, check_out_date, status, created_by) " +
                "VALUES (?, ?, ?, ?, 'Booked', ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, customerId);
            stmt.setInt(2, roomId);
            stmt.setString(3, checkInDate);
            stmt.setString(4, checkOutDate);
            stmt.setInt(5, createdByUserId);

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                System.out.println("✅ Reservation (staff) created with ID: " + id);
                return id;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error creating reservation (staff): " + e.getMessage());
        }
        return -1;
    }

    // Customer self-service (created_by = NULL)
    public int createReservationByCustomer(int customerId, int roomId,
                                           String checkInDate, String checkOutDate) {
        String sql = "INSERT INTO Reservations " +
                "(customer_id, room_id, check_in_date, check_out_date, status, created_by) " +
                "VALUES (?, ?, ?, ?, 'Booked', NULL)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, customerId);
            stmt.setInt(2, roomId);
            stmt.setString(3, checkInDate);
            stmt.setString(4, checkOutDate);

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                System.out.println("✅ Reservation (customer) created with ID: " + id);
                return id;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error creating reservation (customer): " + e.getMessage());
        }
        return -1;
    }

    // ================= READ =================

    public Reservation findById(int reservationId) {
        String sql = "SELECT reservation_id, customer_id, room_id, check_in_date, check_out_date, status, created_by " +
                     "FROM Reservations WHERE reservation_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                Integer createdBy = (Integer) rs.getObject("created_by"); // returns null if SQL NULL
                return new Reservation(
                        rs.getInt("reservation_id"),
                        rs.getInt("customer_id"),
                        rs.getInt("room_id"),
                        rs.getString("check_in_date"),
                        rs.getString("check_out_date"),
                        rs.getString("status"),
                        createdBy
                );
            }

        } catch (SQLException e) {
            System.out.println("❌ Error finding reservation: " + e.getMessage());
        }
        return null;
    }

    // Existing method (kept). Now returns in natural order; feel free to keep as-is.
    public List<Reservation> getAllReservations() {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT reservation_id, customer_id, room_id, " +
                     "check_in_date, check_out_date, status, created_by " +
                     "FROM Reservations";

        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Integer createdBy = (Integer) rs.getObject("created_by");
                list.add(new Reservation(
                    rs.getInt("reservation_id"),
                    rs.getInt("customer_id"),
                    rs.getInt("room_id"),
                    rs.getString("check_in_date"),
                    rs.getString("check_out_date"),
                    rs.getString("status"),
                    createdBy
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error loading reservations: " + e.getMessage());
        }
        return list;
    }

    // ===== NEW for Swing table =====

    /** Same as getAllReservations but ordered newest-first (used by GUI). */
    public List<Reservation> getAllReservationsList() {
        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT reservation_id, customer_id, room_id, check_in_date, check_out_date, status, created_by " +
                     "FROM Reservations ORDER BY reservation_id DESC";
        try (Connection conn = DbConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Integer createdBy = (Integer) rs.getObject("created_by");
                list.add(new Reservation(
                    rs.getInt("reservation_id"),
                    rs.getInt("customer_id"),
                    rs.getInt("room_id"),
                    rs.getString("check_in_date"),
                    rs.getString("check_out_date"),
                    rs.getString("status"),
                    createdBy
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error loading reservations: " + e.getMessage());
        }
        return list;
    }

    /** Filter by status ("Booked", "Checked-In", "Checked-Out"). Pass "All" or null to get all. */
    public List<Reservation> getReservationsByStatus(String status) {
        if (status == null || status.equalsIgnoreCase("All")) {
            return getAllReservationsList();
        }

        List<Reservation> list = new ArrayList<>();
        String sql = "SELECT reservation_id, customer_id, room_id, check_in_date, check_out_date, status, created_by " +
                     "FROM Reservations WHERE status = ? ORDER BY reservation_id DESC";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Integer createdBy = (Integer) rs.getObject("created_by");
                list.add(new Reservation(
                    rs.getInt("reservation_id"),
                    rs.getInt("customer_id"),
                    rs.getInt("room_id"),
                    rs.getString("check_in_date"),
                    rs.getString("check_out_date"),
                    rs.getString("status"),
                    createdBy
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error loading reservations by status: " + e.getMessage());
        }
        return list;
    }

    // ================= UPDATE =================

    public boolean updateStatus(int reservationId, String newStatus) {
        String sql = "UPDATE Reservations SET status = ? WHERE reservation_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, reservationId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Reservation " + reservationId + " status updated to " + newStatus);
                return true;
            } else {
                System.out.println("⚠️ No reservation found with ID: " + reservationId);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error updating reservation status: " + e.getMessage());
        }
        return false;
    }
}
