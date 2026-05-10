package com.gearguard.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a damage penalty charged against a rental agreement.
 * Used in UC-07 (return inspection) and UC-11 (dispute).
 */
public class DamagePenalty {

    // ── Enums ─────────────────────────────────────────────────────────────────
    public enum PenaltyStatus {
        PENDING_PAYMENT, ON_HOLD, PAID, WAIVED, UNDER_DISPUTE
    }

    public enum PenaltyBasis { MARKET_VALUE_DEPRECIATION, FLAT_RATE, CUSTOM }

    // ── Fields ──────────────────────────────────────────────────────────────
    private String penaltyId;
    private String agreementId;
    private String equipmentItemId;
    private String damageType;
    private BigDecimal amount;
    private LocalDateTime calculatedAt;
    private PenaltyBasis basis;
    private PenaltyStatus penaltyStatus;
    private boolean isPaid;
    private LocalDateTime paidAt;
    private String notes;

    // ── Constructor ──────────────────────────────────────────────────────────
    public DamagePenalty() {
        this.penaltyStatus = PenaltyStatus.PENDING_PAYMENT;
        this.calculatedAt = LocalDateTime.now();
    }

    // ── Business Methods ─────────────────────────────────────────────────────

    /**
     * Calculates asymmetric fine based on market value and damage severity (0.0 - 1.0).
     */
    public BigDecimal calculateAsymmetricFine(BigDecimal marketValue, double severityFactor) {
        if (marketValue == null || severityFactor <= 0) return BigDecimal.ZERO;
        // Asymmetric: minor damage = 20%, moderate = 40%, severe = full replacement
        double multiplier = severityFactor < 0.3 ? 0.20 : severityFactor < 0.7 ? 0.40 : 1.0;
        this.amount = marketValue.multiply(BigDecimal.valueOf(multiplier))
                .setScale(2, java.math.RoundingMode.HALF_UP);
        this.basis = PenaltyBasis.MARKET_VALUE_DEPRECIATION;
        return this.amount;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public String getPenaltyId()                        { return penaltyId; }
    public void   setPenaltyId(String id)               { this.penaltyId = id; }

    public String getAgreementId()                      { return agreementId; }
    public void   setAgreementId(String id)             { this.agreementId = id; }

    public String getEquipmentItemId()                  { return equipmentItemId; }
    public void   setEquipmentItemId(String id)         { this.equipmentItemId = id; }

    public String getDamageType()                       { return damageType; }
    public void   setDamageType(String t)               { this.damageType = t; }

    public BigDecimal getAmount()                       { return amount; }
    public void       setAmount(BigDecimal a)           { this.amount = a; }

    public LocalDateTime getCalculatedAt()              { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime t)        { this.calculatedAt = t; }

    public PenaltyBasis getBasis()                      { return basis; }
    public void         setBasis(PenaltyBasis b)        { this.basis = b; }

    public PenaltyStatus getPenaltyStatus()             { return penaltyStatus; }
    public void          setPenaltyStatus(PenaltyStatus s) { this.penaltyStatus = s; }

    public boolean isPaid()                             { return isPaid; }
    public void    setPaid(boolean p)                   { this.isPaid = p; }

    public LocalDateTime getPaidAt()                    { return paidAt; }
    public void          setPaidAt(LocalDateTime t)     { this.paidAt = t; }

    public String getNotes()                            { return notes; }
    public void   setNotes(String n)                    { this.notes = n; }
}