package com.gearguard.service;

import com.gearguard.dao.*;
import com.gearguard.model.*;
import com.gearguard.util.IDGenerator;
import com.gearguard.util.SessionManager;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service layer for UC-03 — Reserve Equipment.
 *
 * Business rules enforced:
 *  1. Equipment health score must meet minimum threshold
 *  2. No overlap with existing reservations or buffer windows (ATOMIC check)
 *  3. 24-hour post-rental buffer is auto-inserted on confirmation
 *  4. Deposit = 30% of total cost
 *  5. Equipment status transitions: AVAILABLE → RESERVED
 *
 * Patterns: Service Layer (GRASP), Controller (GRASP)
 */
public class ReservationService {

    private final EquipmentDAO equipmentDAO;
    private final RentalAgreementDAO agreementDAO;
    private final AvailabilityBufferDAO bufferDAO;

    public ReservationService() throws SQLException {
        this.equipmentDAO = new EquipmentDAO();
        this.agreementDAO = new RentalAgreementDAO();
        this.bufferDAO = new AvailabilityBufferDAO();
    }

    // ── Get available equipment ───────────────────────────────────────────────

    public List<EquipmentItem> getAvailableEquipment() throws SQLException {
        return equipmentDAO.findAvailable();
    }

    public List<EquipmentItem> getAllEquipment() throws SQLException {
        return equipmentDAO.findAll();
    }

    // ── UC-03 Core: Create Reservation ───────────────────────────────────────

    /**
     * Validates all business rules and creates a reservation.
     * This is the atomic three-part check described in UC-03.
     */
    public ServiceResult<RentalAgreement> createReservation(
            String customerId,
            List<String> itemIds,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        // ── Basic date validation ──────────────────────────────────────────────
        if (startDate == null || endDate == null)
            return ServiceResult.failure("Start and end dates are required.");
        if (!endDate.isAfter(startDate))
            return ServiceResult.failure("End date must be after start date.");
        if (startDate.isBefore(LocalDateTime.now()))
            return ServiceResult.failure("Start date cannot be in the past.");
        if (itemIds == null || itemIds.isEmpty())
            return ServiceResult.failure("Please select at least one equipment item.");

        try {
            BigDecimal totalCost = BigDecimal.ZERO;

            // ── ATOMIC three-part check ────────────────────────────────────────
            for (String itemId : itemIds) {

                Optional<EquipmentItem> opt = equipmentDAO.findById(itemId);
                if (opt.isEmpty())
                    return ServiceResult.failure("Equipment item not found: " + itemId);

                EquipmentItem item = opt.get();

                // Check 1: Health score threshold
                if (!item.checkSafetyThreshold()) {
                    return ServiceResult.failure(
                            "'" + item.getName() + "' has a health score of " + item.getHealthScore() +
                                    " (minimum required: " + item.getMinHealthThreshold() + "). " +
                                    "This item is marked for maintenance and cannot be reserved.");
                }

                // Check 2: Item must be AVAILABLE
                if (item.getStatus() != EquipmentItem.ItemStatus.AVAILABLE) {
                    return ServiceResult.failure(
                            "'" + item.getName() + "' is currently " +
                                    item.getStatus().name().replace("_", " ") + " and cannot be reserved.");
                }

                // Check 3: No overlap with buffer windows
                List<AvailabilityBuffer> buffers = bufferDAO.findByItem(itemId);
                for (AvailabilityBuffer buffer : buffers) {
                    if (buffer.overlaps(startDate, endDate)) {
                        return ServiceResult.failure(
                                "'" + item.getName() + "' is in a mandatory inspection window " +
                                        "until " + buffer.getEndTime().toLocalDate() + ". " +
                                        "Earliest available date: " + buffer.getEndTime().toLocalDate().plusDays(1));
                    }
                }

                // Calculate cost: market value / 20 per day as base price
                double pricePerDay = item.getMarketValue().doubleValue() / 20.0;
                long days = startDate.until(endDate, java.time.temporal.ChronoUnit.DAYS);
                if (days < 1) days = 1;
                totalCost = totalCost.add(BigDecimal.valueOf(pricePerDay * days));
            }

            // ── Build reservation record ───────────────────────────────────────
            RentalAgreement agreement = new RentalAgreement();
            agreement.setAgreementId(IDGenerator.generateAgreementId());
            agreement.setCustomerId(customerId);
            agreement.setStartDate(startDate);
            agreement.setEndDate(endDate);
            agreement.setStatus(RentalAgreement.AgreementStatus.CONFIRMED);
            agreement.setTotalCost(totalCost.setScale(2, java.math.RoundingMode.HALF_UP));
            BigDecimal deposit = totalCost.multiply(new BigDecimal("0.30"))
                    .setScale(2, java.math.RoundingMode.HALF_UP);
            agreement.setDepositAmount(deposit);
            agreement.setDepositPaid(true);  // mock payment gateway approval
            agreement.setEquipmentItemIds(itemIds);
            agreement.setCreatedAt(LocalDateTime.now());

            // ── Save agreement ─────────────────────────────────────────────────
            agreementDAO.save(agreement);

            // ── Transition equipment status & create buffer windows ────────────
            for (String itemId : itemIds) {
                equipmentDAO.updateStatus(itemId, EquipmentItem.ItemStatus.RESERVED);

                // Auto-insert 24-hour post-rental buffer
                AvailabilityBuffer buffer = new AvailabilityBuffer(
                        IDGenerator.generateBufferId(),
                        itemId,
                        agreement.getAgreementId(),
                        endDate,
                        24,
                        AvailabilityBuffer.BufferPurpose.POST_RENTAL_INSPECTION
                );
                bufferDAO.save(buffer);
            }

            return ServiceResult.success(agreement,
                    "Reservation confirmed! Booking ID: " + agreement.getAgreementId() +
                            ". Deposit of $" + deposit + " has been processed.");

        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    // ── Get agreements for a customer ─────────────────────────────────────────

    public List<RentalAgreement> getCustomerReservations(String customerId) throws SQLException {
        return agreementDAO.findByCustomer(customerId);
    }

    public List<RentalAgreement> getAllActiveReservations() throws SQLException {
        return agreementDAO.findActiveOrReturned();
    }

    public List<RentalAgreement> getAllReservations() throws SQLException {
        return agreementDAO.findAll();
    }

    public Optional<RentalAgreement> getAgreementById(String id) throws SQLException {
        return agreementDAO.findById(id);
    }

    public List<EquipmentItem> getEquipmentForAgreement(String agreementId) throws SQLException {
        return equipmentDAO.findByAgreement(agreementId);
    }

    /** Marks a reservation as IN_USE (equipment picked up). */
    public ServiceResult<RentalAgreement> markAsPickedUp(String agreementId) {
        try {
            Optional<RentalAgreement> opt = agreementDAO.findById(agreementId);
            if (opt.isEmpty()) return ServiceResult.failure("Agreement not found.");
            RentalAgreement ag = opt.get();
            ag.setStatus(RentalAgreement.AgreementStatus.IN_USE);
            agreementDAO.update(ag);
            return ServiceResult.success(ag, "Marked as picked up.");
        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    /** Marks equipment as RETURNED (customer dropped off). */
    public ServiceResult<RentalAgreement> markAsReturned(String agreementId) {
        try {
            Optional<RentalAgreement> opt = agreementDAO.findById(agreementId);
            if (opt.isEmpty()) return ServiceResult.failure("Agreement not found.");
            RentalAgreement ag = opt.get();
            ag.setStatus(RentalAgreement.AgreementStatus.RETURNED);
            agreementDAO.update(ag);
            // Update all linked items to UNDER_INSPECTION
            for (String itemId : ag.getEquipmentItemIds()) {
                equipmentDAO.updateStatus(itemId, EquipmentItem.ItemStatus.UNDER_INSPECTION);
            }
            return ServiceResult.success(ag, "Equipment marked as returned. Ready for inspection.");
        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }
}