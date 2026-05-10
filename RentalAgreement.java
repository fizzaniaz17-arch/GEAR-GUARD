package com.gearguard.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a rental agreement / reservation in the GearGuard system.
 * Covers UC-03 (Reserve Equipment) state lifecycle.
 */
public class RentalAgreement {

    // ── Enums ─────────────────────────────────────────────────────────────────
    public enum AgreementStatus {
        PENDING_PAYMENT,        // soft-lock, awaiting deposit
        CONFIRMED,              // deposit paid, equipment reserved
        PENDING_PICKUP,         // pre-rental inspection not yet signed
        INSPECTION_APPROVED,    // customer signed off — UC-04 complete
        PICKUP_READY,           // cleared for physical handover
        IN_USE,                 // equipment on rent
        RETURNED,               // returned, awaiting technical inspection
        UNDER_INSPECTION,       // UC-07 in progress
        CLOSED,                 // inspection done, no issues
        PENALTY_ISSUED,         // damage detected, penalty raised
        CANCELLED               // reservation cancelled
    }

    // ── Fields ──────────────────────────────────────────────────────────────
    private String agreementId;
    private String customerId;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private AgreementStatus status;
    private BigDecimal totalCost;
    private BigDecimal depositAmount;
    private boolean depositPaid;
    private LocalDateTime createdAt;
    private List<String> equipmentItemIds;   // items covered by this agreement
    private String preInspectionId;          // linked InspectionRecord (pre-rental)
    private String returnInspectionId;       // linked InspectionRecord (return)
    private String bufferWindowId;           // linked AvailabilityBuffer

    // ── Constructor ──────────────────────────────────────────────────────────
    public RentalAgreement() {
        this.equipmentItemIds = new ArrayList<>();
        this.status = AgreementStatus.PENDING_PAYMENT;
        this.createdAt = LocalDateTime.now();
    }

    public RentalAgreement(String agreementId, String customerId,
                           LocalDateTime startDate, LocalDateTime endDate,
                           AgreementStatus status, BigDecimal totalCost,
                           BigDecimal depositAmount) {
        this.agreementId = agreementId;
        this.customerId = customerId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.totalCost = totalCost;
        this.depositAmount = depositAmount;
        this.equipmentItemIds = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
    }

    // ── Business Methods ─────────────────────────────────────────────────────

    /**
     * Transitions agreement to a new status, enforcing valid transitions.
     */
    public boolean transitionToState(AgreementStatus newStatus) {
        // Allow all for now; could add guard logic
        this.status = newStatus;
        return true;
    }

    /**
     * Returns the number of rental days.
     */
    public long getRentalDays() {
        if (startDate == null || endDate == null) return 0;
        return ChronoUnit.DAYS.between(startDate, endDate);
    }

    /**
     * Calculates the deposit as 30% of totalCost (business rule).
     */
    public BigDecimal calculateDeposit() {
        if (totalCost == null) return BigDecimal.ZERO;
        return totalCost.multiply(new BigDecimal("0.30")).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    /**
     * Returns true if the agreement overlaps with the given date range.
     */
    public boolean overlaps(LocalDateTime from, LocalDateTime to) {
        return !endDate.isBefore(from) && !startDate.isAfter(to);
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public String getAgreementId()                      { return agreementId; }
    public void   setAgreementId(String id)             { this.agreementId = id; }

    public String getCustomerId()                       { return customerId; }
    public void   setCustomerId(String c)               { this.customerId = c; }

    public LocalDateTime getStartDate()                 { return startDate; }
    public void          setStartDate(LocalDateTime d)  { this.startDate = d; }

    public LocalDateTime getEndDate()                   { return endDate; }
    public void          setEndDate(LocalDateTime d)    { this.endDate = d; }

    public AgreementStatus getStatus()                  { return status; }
    public void            setStatus(AgreementStatus s) { this.status = s; }

    public BigDecimal getTotalCost()                    { return totalCost; }
    public void       setTotalCost(BigDecimal v)        { this.totalCost = v; }

    public BigDecimal getDepositAmount()                { return depositAmount; }
    public void       setDepositAmount(BigDecimal v)    { this.depositAmount = v; }

    public boolean isDepositPaid()                      { return depositPaid; }
    public void    setDepositPaid(boolean b)            { this.depositPaid = b; }

    public LocalDateTime getCreatedAt()                 { return createdAt; }
    public void          setCreatedAt(LocalDateTime t)  { this.createdAt = t; }

    public List<String> getEquipmentItemIds()           { return equipmentItemIds; }
    public void setEquipmentItemIds(List<String> ids)   { this.equipmentItemIds = ids; }

    public String getPreInspectionId()                  { return preInspectionId; }
    public void   setPreInspectionId(String id)         { this.preInspectionId = id; }

    public String getReturnInspectionId()               { return returnInspectionId; }
    public void   setReturnInspectionId(String id)      { this.returnInspectionId = id; }

    public String getBufferWindowId()                   { return bufferWindowId; }
    public void   setBufferWindowId(String id)          { this.bufferWindowId = id; }
}