package com.gearguard.service;

import com.gearguard.dao.*;
import com.gearguard.model.*;
import com.gearguard.util.IDGenerator;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for UC-04 (Pre-Rental Digital Inspection) and UC-07 (Technical Return Inspection).
 *
 * UC-04 business rules:
 *  - Reservation must exist in CONFIRMED / INSPECTION_APPROVED state
 *  - Customer must review all sections before signing off
 *  - Sign-off records timestamp + session metadata (immutable after save)
 *  - Status transitions: CONFIRMED → INSPECTION_APPROVED → PICKUP_READY
 *
 * UC-07 business rules:
 *  - Rental must be in RETURNED or IN_USE state
 *  - Staff works through category-specific checklist
 *  - Delta comparison against pre-rental baseline determines damage
 *  - If damage detected → penalty workflow triggered automatically
 *  - Health score updated; item status set to AVAILABLE / MAINTENANCE / RETIRED
 */
public class InspectionService {

    private final InspectionDAO inspectionDAO;
    private final RentalAgreementDAO agreementDAO;
    private final EquipmentDAO equipmentDAO;
    private final DamagePenaltyDAO penaltyDAO;

    public InspectionService() throws SQLException {
        this.inspectionDAO = new InspectionDAO();
        this.agreementDAO  = new RentalAgreementDAO();
        this.equipmentDAO  = new EquipmentDAO();
        this.penaltyDAO    = new DamagePenaltyDAO();
    }

    // ════════════════════════════════════════════════════════════════════════
    // UC-04: Pre-Rental Digital Inspection
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Initialises a pre-rental inspection record for the given agreement.
     * Called when customer opens the inspection form.
     */
    public ServiceResult<InspectionRecord> initiatePreRentalInspection(
            String agreementId, String customerId) {
        try {
            Optional<RentalAgreement> agOpt = agreementDAO.findById(agreementId);
            if (agOpt.isEmpty()) return ServiceResult.failure("Agreement not found.");

            RentalAgreement ag = agOpt.get();
            if (!ag.getCustomerId().equals(customerId))
                return ServiceResult.failure("This reservation does not belong to your account.");

            // Gather items
            List<EquipmentItem> items = equipmentDAO.findByAgreement(agreementId);
            if (items.isEmpty()) return ServiceResult.failure("No equipment found for this agreement.");

            // Create one inspection record per item (use first item for simplicity in UC-04)
            EquipmentItem item = items.get(0);

            InspectionRecord record = new InspectionRecord();
            record.setRecordId(IDGenerator.generateInspectionId());
            record.setType(InspectionRecord.InspectionType.PRE_RENTAL);
            record.setAgreementId(agreementId);
            record.setEquipmentItemId(item.getItemId());
            record.setPerformedById(customerId);
            record.setDate(LocalDateTime.now());
            record.setConditionBefore(buildConditionSummary(item));
            record.setHealthScoreBefore(item.getHealthScore());
            record.setHealthScoreAfter(item.getHealthScore());
            record.setHealthScoreDelta(0);
            record.setSignOffStatus(InspectionRecord.SignOffStatus.PENDING);

            // Pre-populate checklist based on equipment type
            record.setChecklist(buildPreRentalChecklist(item.getType()));

            inspectionDAO.save(record);

            // Link to agreement
            ag.setPreInspectionId(record.getRecordId());
            agreementDAO.update(ag);

            return ServiceResult.success(record, "Inspection form ready for review.");

        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    /**
     * UC-04: Customer signs off on the pre-rental inspection.
     * Records timestamp, metadata, transitions agreement to INSPECTION_APPROVED.
     */
    public ServiceResult<InspectionRecord> signOffPreRentalInspection(
            String recordId, String customerId,
            String signatureText, String sessionMetadata,
            String flaggedDefects) {

        try {
            Optional<InspectionRecord> rOpt = inspectionDAO.findById(recordId);
            if (rOpt.isEmpty()) return ServiceResult.failure("Inspection record not found.");

            InspectionRecord record = rOpt.get();

            if (record.getSignOffStatus() == InspectionRecord.SignOffStatus.SIGNED)
                return ServiceResult.failure("This inspection has already been signed off.");

            // Record sign-off
            record.signOffInspector(customerId, sessionMetadata);
            record.setSignOffStatus(InspectionRecord.SignOffStatus.SIGNED);

            // Handle flagged defects
            if (flaggedDefects != null && !flaggedDefects.trim().isEmpty()) {
                record.setNotes("Customer flagged: " + flaggedDefects);
            }

            record.setConditionAfter(record.getConditionBefore()); // pre-rental: no change
            inspectionDAO.update(record);

            // Transition agreement to INSPECTION_APPROVED → PICKUP_READY
            Optional<RentalAgreement> agOpt = agreementDAO.findById(record.getAgreementId());
            if (agOpt.isPresent()) {
                RentalAgreement ag = agOpt.get();
                ag.setStatus(RentalAgreement.AgreementStatus.PICKUP_READY);
                agreementDAO.update(ag);
            }

            return ServiceResult.success(record,
                    "Inspection signed off successfully. Equipment is cleared for pickup.");

        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    // ════════════════════════════════════════════════════════════════════════
    // UC-07: Technical Return Inspection
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Initiates a return inspection for a returned item.
     */
    public ServiceResult<InspectionRecord> initiateReturnInspection(
            String agreementId, String staffId) {
        try {
            Optional<RentalAgreement> agOpt = agreementDAO.findById(agreementId);
            if (agOpt.isEmpty()) return ServiceResult.failure("Agreement not found.");

            RentalAgreement ag = agOpt.get();
            List<EquipmentItem> items = equipmentDAO.findByAgreement(agreementId);
            if (items.isEmpty()) return ServiceResult.failure("No equipment found for this agreement.");

            EquipmentItem item = items.get(0);

            // Fetch pre-rental baseline
            InspectionRecord preRecord = null;
            if (ag.getPreInspectionId() != null) {
                preRecord = inspectionDAO.findById(ag.getPreInspectionId()).orElse(null);
            }

            int baselineHealth = preRecord != null ? preRecord.getHealthScoreBefore() : item.getHealthScore();

            InspectionRecord record = new InspectionRecord();
            record.setRecordId(IDGenerator.generateInspectionId());
            record.setType(InspectionRecord.InspectionType.RETURN);
            record.setAgreementId(agreementId);
            record.setEquipmentItemId(item.getItemId());
            record.setPerformedById(staffId);
            record.setDate(LocalDateTime.now());
            record.setConditionBefore(preRecord != null ? preRecord.getConditionBefore() : "No baseline");
            record.setHealthScoreBefore(baselineHealth);
            record.setChecklist(buildReturnChecklist(item.getType()));

            inspectionDAO.save(record);

            ag.setStatus(RentalAgreement.AgreementStatus.UNDER_INSPECTION);
            ag.setReturnInspectionId(record.getRecordId());
            agreementDAO.update(ag);

            return ServiceResult.success(record, "Return inspection initiated.");

        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    /**
     * UC-07: Completes the return inspection with staff findings.
     * Calculates health delta, determines damage, triggers penalty workflow.
     */
    public ServiceResult<InspectionRecord> completeReturnInspection(
            String recordId,
            String staffId,
            int newHealthScore,
            String conditionAfter,
            String notes,
            boolean damageDetected,
            String damageDescription,
            List<InspectionRecord.ChecklistItem> checklist) {

        try {
            Optional<InspectionRecord> rOpt = inspectionDAO.findById(recordId);
            if (rOpt.isEmpty()) return ServiceResult.failure("Inspection record not found.");

            InspectionRecord record = rOpt.get();

            // Clamp score
            newHealthScore = Math.max(0, Math.min(100, newHealthScore));

            record.setConditionAfter(conditionAfter);
            record.setHealthScoreAfter(newHealthScore);
            record.setHealthScoreDelta(newHealthScore - record.getHealthScoreBefore());
            record.setNotes(notes);
            record.setDamageDetected(damageDetected);
            record.setDamageDescription(damageDescription);
            if (checklist != null) record.setChecklist(checklist);
            record.signOffInspector(staffId, "{}");

            inspectionDAO.update(record);

            // Update equipment health score and status
            Optional<EquipmentItem> itemOpt = equipmentDAO.findById(record.getEquipmentItemId());
            if (itemOpt.isPresent()) {
                EquipmentItem item = itemOpt.get();
                equipmentDAO.updateHealthScore(item.getItemId(), newHealthScore);

                if (newHealthScore <= 0) {
                    equipmentDAO.updateStatus(item.getItemId(), EquipmentItem.ItemStatus.RETIRED);
                } else if (newHealthScore < item.getMinHealthThreshold()) {
                    equipmentDAO.updateStatus(item.getItemId(), EquipmentItem.ItemStatus.MAINTENANCE_REQUIRED);
                } else {
                    equipmentDAO.updateStatus(item.getItemId(), EquipmentItem.ItemStatus.AVAILABLE);
                }
            }

            // Auto-trigger penalty if damage detected (UC-07 Extension 5a)
            String penaltyId = null;
            if (damageDetected && record.isDamageBeyondWear(5)) {
                penaltyId = triggerPenaltyWorkflow(record, itemOpt.orElse(null));
            }

            // Close the rental agreement
            Optional<RentalAgreement> agOpt = agreementDAO.findById(record.getAgreementId());
            if (agOpt.isPresent()) {
                RentalAgreement ag = agOpt.get();
                ag.setStatus(damageDetected
                        ? RentalAgreement.AgreementStatus.PENALTY_ISSUED
                        : RentalAgreement.AgreementStatus.CLOSED);
                agreementDAO.update(ag);
            }

            String msg = damageDetected
                    ? "Return inspection complete. Damage detected — penalty workflow initiated. Penalty ID: " + penaltyId
                    : "Return inspection complete. No damage beyond normal wear. Equipment returned to available inventory.";

            return ServiceResult.success(record, msg);

        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    /** Helper: auto-creates a damage penalty record. */
    private String triggerPenaltyWorkflow(InspectionRecord record, EquipmentItem item)
            throws SQLException {
        DamagePenalty penalty = new DamagePenalty();
        penalty.setPenaltyId(IDGenerator.generatePenaltyId());
        penalty.setAgreementId(record.getAgreementId());
        penalty.setEquipmentItemId(record.getEquipmentItemId());
        penalty.setDamageType(record.getDamageDescription() != null
                ? record.getDamageDescription() : "Unspecified damage");
        penalty.setBasis(DamagePenalty.PenaltyBasis.MARKET_VALUE_DEPRECIATION);
        penalty.setPenaltyStatus(DamagePenalty.PenaltyStatus.PENDING_PAYMENT);
        penalty.setCalculatedAt(LocalDateTime.now());

        // Calculate fine: severity based on health delta
        if (item != null && item.getMarketValue() != null) {
            int delta = Math.abs(record.getHealthScoreDelta());
            double severity = delta / 100.0;
            penalty.calculateAsymmetricFine(item.getMarketValue(), severity);
        } else {
            penalty.setAmount(new java.math.BigDecimal("150.00"));
        }

        penaltyDAO.save(penalty);
        return penalty.getPenaltyId();
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public Optional<InspectionRecord> getInspectionById(String id) throws SQLException {
        return inspectionDAO.findById(id);
    }

    public List<InspectionRecord> getInspectionsByAgreement(String agreementId) throws SQLException {
        return inspectionDAO.findByAgreement(agreementId);
    }

    public List<DamagePenalty> getPenaltiesForCustomer(String customerId) throws SQLException {
        return penaltyDAO.findByCustomer(customerId);
    }

    public List<DamagePenalty> getPenaltiesForAgreement(String agreementId) throws SQLException {
        return penaltyDAO.findByAgreement(agreementId);
    }

    // ── Checklist builders ────────────────────────────────────────────────────

    private List<InspectionRecord.ChecklistItem> buildPreRentalChecklist(
            EquipmentItem.EquipmentType type) {
        List<InspectionRecord.ChecklistItem> list = new ArrayList<>();
        if (type == EquipmentItem.EquipmentType.DRONE) {
            list.add(new InspectionRecord.ChecklistItem("Propeller condition", "PASS", "", false));
            list.add(new InspectionRecord.ChecklistItem("Battery charge level", "PASS", "", false));
            list.add(new InspectionRecord.ChecklistItem("Gimbal calibration", "PASS", "", false));
            list.add(new InspectionRecord.ChecklistItem("Body / shell intact", "PASS", "", false));
            list.add(new InspectionRecord.ChecklistItem("Camera sensor clean", "PASS", "", false));
        } else if (type == EquipmentItem.EquipmentType.CAMERA) {
            list.add(new InspectionRecord.ChecklistItem("Sensor condition", "PASS", "", false));
            list.add(new InspectionRecord.ChecklistItem("Shutter mechanism", "PASS", "", false));
            list.add(new InspectionRecord.ChecklistItem("LCD screen", "PASS", "", false));
            list.add(new InspectionRecord.ChecklistItem("Lens mount", "PASS", "", false));
            list.add(new InspectionRecord.ChecklistItem("Battery grip / door", "PASS", "", false));
        } else {
            list.add(new InspectionRecord.ChecklistItem("Physical condition", "PASS", "", false));
            list.add(new InspectionRecord.ChecklistItem("All accessories present", "PASS", "", false));
            list.add(new InspectionRecord.ChecklistItem("Functional test", "PASS", "", false));
        }
        return list;
    }

    private List<InspectionRecord.ChecklistItem> buildReturnChecklist(
            EquipmentItem.EquipmentType type) {
        List<InspectionRecord.ChecklistItem> list = buildPreRentalChecklist(type);
        list.add(new InspectionRecord.ChecklistItem("New scratches / dents", "PASS", "", false));
        list.add(new InspectionRecord.ChecklistItem("All accessories returned", "PASS", "", false));
        if (type == EquipmentItem.EquipmentType.DRONE)
            list.add(new InspectionRecord.ChecklistItem("Flight log extracted", "PASS", "", false));
        if (type == EquipmentItem.EquipmentType.CAMERA)
            list.add(new InspectionRecord.ChecklistItem("Shutter count reading", "PASS", "", false));
        return list;
    }

    private String buildConditionSummary(EquipmentItem item) {
        return String.format("Health: %d/100 | Status: %s | S/N: %s | Last inspected: %s",
                item.getHealthScore(), item.getStatus(),
                item.getSerialNumber(),
                item.getLastInspected() != null ? item.getLastInspected().toLocalDate().toString() : "N/A");
    }
}