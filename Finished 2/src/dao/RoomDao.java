package dao;

import models.Room;
import utils.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDao {

    // Create a new room (Admin only in UI)
    public int addRoom(String roomNumber, String roomType, double pricePerNight, String status) {
        String sql = "INSERT INTO Rooms (room_number, room_type, price_per_night, status) " +
                     "VALUES (?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, roomNumber);
            stmt.setString(2, roomType);
            stmt.setDouble(3, pricePerNight);
            stmt.setString(4, status);

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                System.out.println("✅ Room created with ID: " + id);
                return id;
            }

        } catch (SQLException e) {
            System.out.println("❌ Error adding room: " + e.getMessage());
        }
        return -1;
    }

    // Get all rooms
    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT room_id, room_number, room_type, price_per_night, status FROM Rooms";

        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                rooms.add(new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_number"),
                        rs.getString("room_type"),
                        rs.getDouble("price_per_night"),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            System.out.println("❌ Error fetching rooms: " + e.getMessage());
        }

        return rooms;
    }

    // Get only available rooms
    public List<Room> getAvailableRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT room_id, room_number, room_type, price_per_night, status " +
                     "FROM Rooms WHERE status = 'Available'";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                rooms.add(new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_number"),
                        rs.getString("room_type"),
                        rs.getDouble("price_per_night"),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            System.out.println("❌ Error fetching available rooms: " + e.getMessage());
        }

        return rooms;
    }

    // Update room status: 'Available', 'Occupied', 'Maintenance', etc.
    public boolean updateRoomStatus(int roomId, String newStatus) {
        String sql = "UPDATE Rooms SET status = ? WHERE room_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, roomId);

            int rows = stmt.executeUpdate();
            if (rows > 0) {
                System.out.println("✅ Room " + roomId + " status updated to " + newStatus);
                return true;
            } else {
                System.out.println("⚠️ No room found with ID: " + roomId);
            }
        } catch (SQLException e) {
            System.out.println("❌ Error updating room status: " + e.getMessage());
        }

        return false;
    }

    // Optional: find room by ID
    public Room findById(int roomId) {
        String sql = "SELECT room_id, room_number, room_type, price_per_night, status " +
                     "FROM Rooms WHERE room_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, roomId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Room(
                        rs.getInt("room_id"),
                        rs.getString("room_number"),
                        rs.getString("room_type"),
                        rs.getDouble("price_per_night"),
                        rs.getString("status")
                );
            }
        } catch (SQLException e) {
            System.out.println("❌ Error finding room: " + e.getMessage());
        }

        return null;
    }
    // Get rooms of a given type that are available for the date range
    // Uses prepared statements -> safe from SQL injection
    public List<models.Room> getAvailableByTypeAndDates(String roomType, String checkInISO, String checkOutISO) {
        String sql = """
            SELECT r.room_id, r.room_number, r.room_type, r.price_per_night, r.status
            FROM Rooms r
            WHERE r.room_type = ?
              AND r.status = 'Available'
              AND NOT EXISTS (
                  SELECT 1
                  FROM Reservations rv
                  WHERE rv.room_id = r.room_id
                    AND NOT (rv.check_out_date <= ? OR rv.check_in_date >= ?)
                    AND rv.status IN ('Booked','Checked-In')
              )
            ORDER BY r.room_number
        """;

        List<models.Room> list = new ArrayList<>();
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, roomType);
            ps.setString(2, checkInISO);
            ps.setString(3, checkOutISO);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new models.Room(
                        rs.getInt("room_id"),
                        rs.getString("room_number"),
                        rs.getString("room_type"),
                        rs.getDouble("price_per_night"),
                        rs.getString("status")
                    ));
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ Error loading available rooms: " + e.getMessage());
        }
        return list;
    }

}

