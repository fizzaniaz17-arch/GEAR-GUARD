package com.gearguard.service;

import com.gearguard.dao.CustomerDAO;
import com.gearguard.dao.DatabaseConnection;
import com.gearguard.model.Customer;
import com.gearguard.model.TechnicalStaff;
import com.gearguard.util.IDGenerator;
import com.gearguard.util.PasswordUtil;
import com.gearguard.util.SessionManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service layer for UC-01 — Register Customer Account.
 * Also handles authentication for both Customers and TechnicalStaff.
 *
 * Design Patterns:
 *   - Service Layer (GRASP): centralises business logic
 *   - Facade (GoF): provides a simple API over DAOs and utilities
 */
public class CustomerService {

    private final CustomerDAO customerDAO;
    private final DatabaseConnection db;

    public CustomerService() throws SQLException {
        this.customerDAO = new CustomerDAO();
        this.db = DatabaseConnection.getInstance();
    }

    // ── UC-01: Register Customer Account ─────────────────────────────────────

    /**
     * Validates and registers a new customer account.
     * @return ServiceResult with success/error message
     */
    public ServiceResult<Customer> registerCustomer(
            String name, String email, String phone,
            String plainPassword, String confirmPassword,
            String governmentId, String paymentMethod) {

        // ── Validation ────────────────────────────────────────────────────────
        if (name == null || name.trim().length() < 2)
            return ServiceResult.failure("Name must be at least 2 characters.");

        if (email == null || !email.matches("^[\\w.+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"))
            return ServiceResult.failure("Please enter a valid email address.");

        if (phone == null || phone.trim().length() < 7)
            return ServiceResult.failure("Please enter a valid phone number.");

        if (plainPassword == null || plainPassword.length() < 8)
            return ServiceResult.failure("Password must be at least 8 characters.");

        if (!plainPassword.equals(confirmPassword))
            return ServiceResult.failure("Passwords do not match.");

        if (governmentId == null || governmentId.trim().isEmpty())
            return ServiceResult.failure("Government ID is required.");

        if (paymentMethod == null || paymentMethod.trim().isEmpty())
            return ServiceResult.failure("Payment method is required.");

        try {
            // ── Check email uniqueness ─────────────────────────────────────────
            if (customerDAO.emailExists(email.toLowerCase().trim()))
                return ServiceResult.failure("An account with this email already exists.");

            // ── Create customer entity ─────────────────────────────────────────
            Customer customer = new Customer();
            customer.setCustomerId(IDGenerator.generateCustomerId());
            customer.setName(name.trim());
            customer.setEmail(email.toLowerCase().trim());
            customer.setPhone(phone.trim());
            customer.setPasswordHash(PasswordUtil.hash(plainPassword));
            customer.setGovernmentIdNumber(governmentId.trim());
            customer.setPaymentMethod(paymentMethod);
            customer.setPaymentToken("TOKEN-" + System.currentTimeMillis()); // mock tokenization
            customer.setStatus(Customer.AccountStatus.ACTIVE);
            customer.setTrustScore(100);
            customer.setCreatedAt(LocalDateTime.now());

            // ── Persist ────────────────────────────────────────────────────────
            boolean saved = customerDAO.save(customer);
            if (!saved) return ServiceResult.failure("Registration failed. Please try again.");

            return ServiceResult.success(customer, "Account created successfully! Welcome to GearGuard.");

        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    // ── Authentication ────────────────────────────────────────────────────────

    /**
     * Authenticates a customer and creates a session.
     */
    public ServiceResult<Customer> loginCustomer(String email, String plainPassword) {
        if (email == null || plainPassword == null)
            return ServiceResult.failure("Email and password are required.");

        try {
            Optional<Customer> opt = customerDAO.findByEmail(email.toLowerCase().trim());
            if (opt.isEmpty())
                return ServiceResult.failure("No account found with that email address.");

            Customer customer = opt.get();

            if (!PasswordUtil.verify(plainPassword, customer.getPasswordHash()))
                return ServiceResult.failure("Incorrect password. Please try again.");

            if (customer.getStatus() == Customer.AccountStatus.SUSPENDED)
                return ServiceResult.failure("Your account has been suspended. Contact support.");

            SessionManager.getInstance().loginAsCustomer(customer);
            return ServiceResult.success(customer, "Welcome back, " + customer.getName() + "!");

        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    /**
     * Authenticates technical staff / shop owner and creates a session.
     */
    public ServiceResult<TechnicalStaff> loginStaff(String email, String plainPassword) {
        if (email == null || plainPassword == null)
            return ServiceResult.failure("Email and password are required.");

        try {
            String sql = "SELECT * FROM technical_staff WHERE email = ?";
            try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
                ps.setString(1, email.toLowerCase().trim());
                ResultSet rs = ps.executeQuery();
                if (!rs.next())
                    return ServiceResult.failure("No staff account found with that email.");

                TechnicalStaff staff = new TechnicalStaff(
                        rs.getString("staff_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        rs.getString("specialization"),
                        rs.getString("certification_level"),
                        TechnicalStaff.Role.valueOf(rs.getString("role"))
                );

                if (!PasswordUtil.verify(plainPassword, staff.getPasswordHash()))
                    return ServiceResult.failure("Incorrect password.");

                SessionManager.getInstance().loginAsStaff(staff);
                return ServiceResult.success(staff, "Welcome, " + staff.getName() + "!");
            }
        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    public void logout() {
        SessionManager.getInstance().logout();
    }

    public Optional<Customer> findById(String id) throws SQLException {
        return customerDAO.findById(id);
    }
}