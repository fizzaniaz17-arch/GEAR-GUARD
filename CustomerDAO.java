package com.gearguard.dao;

import com.gearguard.model.Customer;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Customer entity.
 * Follows the DAO pattern (GoF) to separate persistence from business logic.
 */
public class CustomerDAO {

    private final DatabaseConnection db;

    public CustomerDAO() throws SQLException {
        this.db = DatabaseConnection.getInstance();
    }

    // ── Save (INSERT) ─────────────────────────────────────────────────────────
    public boolean save(Customer customer) throws SQLException {
        String sql = """
            INSERT INTO customers
            (customer_id, name, email, phone, password_hash, government_id,
             payment_method, payment_token, status, trust_score, created_at)
            VALUES (?,?,?,?,?,?,?,?,?,?,?)
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, customer.getCustomerId());
            ps.setString(2, customer.getName());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getPhone());
            ps.setString(5, customer.getPasswordHash());
            ps.setString(6, customer.getGovernmentIdNumber());
            ps.setString(7, customer.getPaymentMethod());
            ps.setString(8, customer.getPaymentToken());
            ps.setString(9, customer.getStatus().name());
            ps.setInt(10, customer.getTrustScore());
            ps.setString(11, customer.getCreatedAt().toString());
            return ps.executeUpdate() > 0;
        }
    }

    // ── Update ────────────────────────────────────────────────────────────────
    public boolean update(Customer customer) throws SQLException {
        String sql = """
            UPDATE customers SET name=?, email=?, phone=?, payment_method=?,
            payment_token=?, status=?, trust_score=? WHERE customer_id=?
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getEmail());
            ps.setString(3, customer.getPhone());
            ps.setString(4, customer.getPaymentMethod());
            ps.setString(5, customer.getPaymentToken());
            ps.setString(6, customer.getStatus().name());
            ps.setInt(7, customer.getTrustScore());
            ps.setString(8, customer.getCustomerId());
            return ps.executeUpdate() > 0;
        }
    }

    // ── Find by ID ────────────────────────────────────────────────────────────
    public Optional<Customer> findById(String customerId) throws SQLException {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, customerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    // ── Find by Email ─────────────────────────────────────────────────────────
    public Optional<Customer> findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM customers WHERE email = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapRow(rs));
        }
        return Optional.empty();
    }

    // ── Email exists check ────────────────────────────────────────────────────
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM customers WHERE email = ?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    // ── List all ──────────────────────────────────────────────────────────────
    public List<Customer> findAll() throws SQLException {
        List<Customer> result = new ArrayList<>();
        String sql = "SELECT * FROM customers ORDER BY created_at DESC";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) result.add(mapRow(rs));
        }
        return result;
    }

    // ── Row mapper ────────────────────────────────────────────────────────────
    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getString("customer_id"),
                rs.getString("name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("password_hash"),
                rs.getString("government_id"),
                rs.getString("payment_method"),
                rs.getString("payment_token"),
                Customer.AccountStatus.valueOf(rs.getString("status")),
                rs.getInt("trust_score"),
                LocalDateTime.parse(rs.getString("created_at"))
        );
    }
}