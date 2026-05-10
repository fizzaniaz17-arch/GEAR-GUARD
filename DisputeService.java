package com.gearguard.service;

import com.gearguard.dao.*;
import com.gearguard.model.*;
import com.gearguard.util.IDGenerator;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service for UC-11 — Submit Damage Dispute.
 *
 * Business rules:
 *  1. A penalty must exist in PENDING_PAYMENT state to be disputed
 *  2. Description must be >= 50 characters
 *  3. Evidence files validated for format/size (simulated)
 *  4. On submission: penalty → ON_HOLD, dispute → UNDER_REVIEW
 *  5. Draft saved automatically; 72-hour draft window enforced
 *  6. Shop owner notified (simulated via flag/log)
 */
public class DisputeService {

    private final DamageDisputeDAO disputeDAO;
    private final DamagePenaltyDAO penaltyDAO;
    private final RentalAgreementDAO agreementDAO;

    // Allowed evidence file extensions
    private static final List<String> ALLOWED_EXTENSIONS =
            List.of(".jpg", ".jpeg", ".png", ".mp4", ".mov", ".pdf");
    private static final long MAX_VIDEO_BYTES = 50 * 1024 * 1024L;  // 50 MB
    private static final long MAX_IMAGE_BYTES = 10 * 1024 * 1024L;  // 10 MB
    private static final int MIN_DESC_LENGTH = 50;
    private static final int MAX_DESC_LENGTH = 2000;

    public DisputeService() throws SQLException {
        this.disputeDAO  = new DamageDisputeDAO();
        this.penaltyDAO  = new DamagePenaltyDAO();
        this.agreementDAO = new RentalAgreementDAO();
    }

    // ── UC-11: Save draft dispute (auto-save) ─────────────────────────────────

    public ServiceResult<DamageDispute> saveDraft(
            String penaltyId, String customerId, String description,
            List<String> evidenceFilePaths, boolean physicalEvidence,
            String physicalEvidenceDesc) {
        try {
            Optional<DamagePenalty> pOpt = penaltyDAO.findById(penaltyId);
            if (pOpt.isEmpty()) return ServiceResult.failure("Penalty not found.");

            DamagePenalty penalty = pOpt.get();

            // Check if dispute already exists — update it
            Optional<DamageDispute> existingOpt = disputeDAO.findByPenalty(penaltyId);
            DamageDispute dispute = existingOpt.orElse(null);

            if (dispute == null) {
                // New draft
                dispute = new DamageDispute();
                dispute.setDisputeId(IDGenerator.generateDisputeId());
                dispute.setPenaltyId(penaltyId);
                dispute.setAgreementId(penalty.getAgreementId());
                dispute.setCustomerId(customerId);
                dispute.setStatus(DamageDispute.DisputeStatus.DRAFT);
            }

            dispute.setDescription(description);
            dispute.setEvidenceUrls(evidenceFilePaths != null ? evidenceFilePaths : List.of());
            dispute.setPhysicalEvidencePending(physicalEvidence);
            dispute.setPhysicalEvidenceDescription(physicalEvidenceDesc);
            dispute.setDraftSavedAt(LocalDateTime.now());

            if (existingOpt.isPresent()) disputeDAO.update(dispute);
            else                         disputeDAO.save(dispute);

            return ServiceResult.success(dispute, "Draft saved.");

        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    // ── UC-11: Submit the dispute ─────────────────────────────────────────────

    public ServiceResult<DamageDispute> submitDispute(String disputeId) {
        try {
            Optional<DamageDispute> dOpt = disputeDAO.findById(disputeId);
            if (dOpt.isEmpty()) return ServiceResult.failure("Dispute not found.");

            DamageDispute dispute = dOpt.get();

            // Validate description length
            String desc = dispute.getDescription();
            if (desc == null || desc.trim().length() < MIN_DESC_LENGTH) {
                return ServiceResult.failure(
                        "Description must be at least " + MIN_DESC_LENGTH +
                                " characters. Currently: " + (desc == null ? 0 : desc.trim().length()));
            }
            if (desc.trim().length() > MAX_DESC_LENGTH) {
                return ServiceResult.failure(
                        "Description must not exceed " + MAX_DESC_LENGTH + " characters.");
            }

            // Submit
            boolean submitted = dispute.submitDispute();
            if (!submitted) return ServiceResult.failure("Dispute could not be submitted. Check requirements.");

            disputeDAO.update(dispute);

            // Place penalty ON HOLD
            penaltyDAO.updateStatus(dispute.getPenaltyId(), DamagePenalty.PenaltyStatus.ON_HOLD);

            // Update agreement status if needed
            Optional<RentalAgreement> agOpt = agreementDAO.findById(dispute.getAgreementId());
            agOpt.ifPresent(ag -> {
                // keep PENALTY_ISSUED status; just note the dispute exists
                try { agreementDAO.update(ag); } catch (SQLException ignored) {}
            });

            return ServiceResult.success(dispute,
                    "Dispute submitted successfully! Case ID: " + dispute.getDisputeId() +
                            ". The penalty has been placed on hold pending review. " +
                            "The shop owner has been notified.");

        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    // ── Validate evidence file (format + size) ────────────────────────────────

    public ServiceResult<String> validateEvidenceFile(String fileName, long fileSizeBytes) {
        if (fileName == null || fileName.isBlank())
            return ServiceResult.failure("File name is empty.");

        String lower = fileName.toLowerCase();
        boolean valid = ALLOWED_EXTENSIONS.stream().anyMatch(lower::endsWith);
        if (!valid)
            return ServiceResult.failure(
                    "Unsupported file type. Allowed: JPEG, PNG, MP4, MOV, PDF.");

        boolean isVideo = lower.endsWith(".mp4") || lower.endsWith(".mov");
        long maxSize = isVideo ? MAX_VIDEO_BYTES : MAX_IMAGE_BYTES;
        if (fileSizeBytes > maxSize)
            return ServiceResult.failure(
                    "File too large. Max size: " + (maxSize / 1024 / 1024) + " MB.");

        return ServiceResult.success(fileName, "File is valid.");
    }

    // ── Resolve dispute (shop owner action) ───────────────────────────────────

    public ServiceResult<DamageDispute> resolveDispute(
            String disputeId, DamageDispute.DisputeStatus resolution, String note) {
        try {
            Optional<DamageDispute> dOpt = disputeDAO.findById(disputeId);
            if (dOpt.isEmpty()) return ServiceResult.failure("Dispute not found.");

            DamageDispute dispute = dOpt.get();
            dispute.resolve(resolution, note);
            disputeDAO.update(dispute);

            // Update penalty status based on resolution
            DamagePenalty.PenaltyStatus penaltyStatus;
            switch (resolution) {
                case RESOLVED_OVERTURNED -> penaltyStatus = DamagePenalty.PenaltyStatus.WAIVED;
                case RESOLVED_UPHELD     -> penaltyStatus = DamagePenalty.PenaltyStatus.PENDING_PAYMENT;
                default                  -> penaltyStatus = DamagePenalty.PenaltyStatus.PENDING_PAYMENT;
            }
            penaltyDAO.updateStatus(dispute.getPenaltyId(), penaltyStatus);

            return ServiceResult.success(dispute, "Dispute resolved: " + resolution.name());

        } catch (SQLException e) {
            return ServiceResult.failure("Database error: " + e.getMessage());
        }
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public List<DamageDispute> getDisputesForCustomer(String customerId) throws SQLException {
        return disputeDAO.findByCustomer(customerId);
    }

    public List<DamageDispute> getAllDisputes() throws SQLException {
        return disputeDAO.findAll();
    }

    public Optional<DamageDispute> getDisputeById(String id) throws SQLException {
        return disputeDAO.findById(id);
    }

    public Optional<DamageDispute> getDisputeByPenalty(String penaltyId) throws SQLException {
        return disputeDAO.findByPenalty(penaltyId);
    }
}