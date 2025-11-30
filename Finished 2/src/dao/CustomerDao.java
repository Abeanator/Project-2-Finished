package dao;

import models.Customer;
import utils.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDao {

    public int createCustomer(String firstName, String lastName, String phone, String email) {
        String sql = "INSERT INTO Customers (first_name, last_name, phone, email) VALUES (?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, firstName);
            stmt.setString(2, lastName);
            stmt.setString(3, phone);
            stmt.setString(4, email);
            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) {
                int id = rs.getInt(1);
                System.out.println("✅ Customer created with ID: " + id);
                return id;
            }
        } catch (SQLException e) {
            System.out.println("❌ Error creating customer: " + e.getMessage());
        }
        return -1;
    }

    public Customer findById(int customerId) {
        String sql = "SELECT customer_id, first_name, last_name, phone, email FROM Customers WHERE customer_id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, customerId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Customer(
                    rs.getInt("customer_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("phone"),
                    rs.getString("email")
                );
            }
        } catch (SQLException e) {
            System.out.println("❌ Error finding customer: " + e.getMessage());
        }
        return null;
    }

    public List<Customer> getAllCustomers() {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT customer_id, first_name, last_name, phone, email FROM Customers";

        try (Connection conn = DbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Customer(
                    rs.getInt("customer_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("phone"),
                    rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            System.out.println("❌ Error loading customers: " + e.getMessage());
        }
        return list;
    }
    // Find existing customer by email (null if not found)
    public Integer findCustomerIdByEmail(String email) {
        String sql = "SELECT customer_id FROM Customers WHERE email = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("customer_id");
                }
            }
        } catch (SQLException e) {
            System.out.println("❌ findCustomerIdByEmail: " + e.getMessage());
        }
        return null;
    }

    // Use existing customer if email matches, otherwise create new
    public int findOrCreateCustomer(String first, String last, String phone, String email) {
        Integer existing = findCustomerIdByEmail(email);
        if (existing != null) {
            return existing;
        }
        // createCustomer should already use PreparedStatement -> safe
        return createCustomer(first, last, phone, email);
    }

}
