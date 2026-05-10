package com.gearguard.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Customer in the GearGuard system.
 * Implements the Customer entity from the class diagram.
 */
public class Customer {

    // ── Fields ──────────────────────────────────────────────────────────────
    private String customerId;
    private String name;
    private String email;
    private String phone;
    private String passwordHash;
    private String governmentIdNumber;
    private String paymentMethod;       // e.g. "CREDIT_CARD", "DEBIT_CARD"
    private String paymentToken;        // tokenized card reference
    private AccountStatus status;
    private int trustScore;             // 0-100
    private LocalDateTime createdAt;
    private List<RentalAgreement> rentalHistory;

    // ── Enum ─────────────────────────────────────────────────────────────────
    public enum AccountStatus { ACTIVE, SUSPENDED, PENDING_VERIFICATION }

    // ── Constructors ─────────────────────────────────────────────────────────
    public Customer() {
        this.rentalHistory = new ArrayList<>();
        this.status = AccountStatus.PENDING_VERIFICATION;
        this.trustScore = 100;
        this.createdAt = LocalDateTime.now();
    }

    public Customer(String customerId, String name, String email, String phone,
                    String passwordHash, String governmentIdNumber,
                    String paymentMethod, String paymentToken,
                    AccountStatus status, int trustScore, LocalDateTime createdAt) {
        this.customerId = customerId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.governmentIdNumber = governmentIdNumber;
        this.paymentMethod = paymentMethod;
        this.paymentToken = paymentToken;
        this.status = status;
        this.trustScore = trustScore;
        this.createdAt = createdAt;
        this.rentalHistory = new ArrayList<>();
    }

    // ── Business Methods ─────────────────────────────────────────────────────

    /**
     * UC-04 / UC-11: Customer can perform a digital inspection sign-off.
     * Returns true if account is active and trustworthy.
     */
    public boolean performDigitalInspection() {
        return this.status == AccountStatus.ACTIVE && this.trustScore >= 0;
    }

    /**
     * UC-11: Customer submits a damage dispute.
     */
    public boolean submitDamageDispute() {
        return this.status == AccountStatus.ACTIVE;
    }

    /**
     * Returns the customer's current trust score (0-100).
     */
    public int viewTrustScore() {
        return this.trustScore;
    }

    /**
     * Adjusts trust score by delta, clamped to [0, 100].
     */
    public void adjustTrustScore(int delta) {
        this.trustScore = Math.max(0, Math.min(100, this.trustScore + delta));
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public String getCustomerId()                   { return customerId; }
    public void   setCustomerId(String customerId)  { this.customerId = customerId; }

    public String getName()                         { return name; }
    public void   setName(String name)              { this.name = name; }

    public String getEmail()                        { return email; }
    public void   setEmail(String email)            { this.email = email; }

    public String getPhone()                        { return phone; }
    public void   setPhone(String phone)            { this.phone = phone; }

    public String getPasswordHash()                 { return passwordHash; }
    public void   setPasswordHash(String h)         { this.passwordHash = h; }

    public String getGovernmentIdNumber()           { return governmentIdNumber; }
    public void   setGovernmentIdNumber(String id)  { this.governmentIdNumber = id; }

    public String getPaymentMethod()                { return paymentMethod; }
    public void   setPaymentMethod(String m)        { this.paymentMethod = m; }

    public String getPaymentToken()                 { return paymentToken; }
    public void   setPaymentToken(String t)         { this.paymentToken = t; }

    public AccountStatus getStatus()                { return status; }
    public void          setStatus(AccountStatus s) { this.status = s; }

    public int  getTrustScore()                     { return trustScore; }
    public void setTrustScore(int trustScore)       { this.trustScore = trustScore; }

    public LocalDateTime getCreatedAt()             { return createdAt; }
    public void          setCreatedAt(LocalDateTime t) { this.createdAt = t; }

    public List<RentalAgreement> getRentalHistory() { return rentalHistory; }
    public void setRentalHistory(List<RentalAgreement> h) { this.rentalHistory = h; }

    @Override
    public String toString() {
        return "Customer{id='" + customerId + "', name='" + name + "', email='" + email + "'}";
    }
}