package com.gearguard.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a damage dispute case submitted by a customer (UC-11).
 */
public class DamageDispute {

    // ── Enums ─────────────────────────────────────────────────────────────────
    public enum DisputeStatus {
        DRAFT,          // saved but not submitted
        UNDER_REVIEW,   // submitted, awaiting shop owner
        RESOLVED_UPHELD,    // penalty confirmed
        RESOLVED_OVERTURNED, // penalty waived
        RESOLVED_PARTIAL,   // partial penalty applied
        CLOSED          // archived
    }

    // ── Fields ──────────────────────────────────────────────────────────────
    private String disputeId;
    private String penaltyId;
    private String agreementId;
    private String customerId;
    private DisputeStatus status;
    private String description;
    private List<String> evidenceUrls;
    private LocalDateTime submittedAt;
    private LocalDateTime resolvedAt;
    private String resolutionNote;
    private boolean physicalEvidencePending;
    private String physicalEvidenceDescription;
    private LocalDateTime draftSavedAt;

    // ── Constructor ──────────────────────────────────────────────────────────
    public DamageDispute() {
        this.evidenceUrls = new ArrayList<>();
        this.status = DisputeStatus.DRAFT;
        this.draftSavedAt = LocalDateTime.now();
    }

    // ── Business Methods ─────────────────────────────────────────────────────

    /**
     * Submits the dispute — transitions from DRAFT to UNDER_REVIEW.
     * Returns false if description is too short.
     */
    public boolean submitDispute() {
        if (description == null || description.trim().length() < 50) return false;
        this.status = DisputeStatus.UNDER_REVIEW;
        this.submittedAt = LocalDateTime.now();
        return true;
    }

    /**
     * Adds an evidence URL after validation (performed in service layer).
     */
    public void uploadCounterEvidence(String url) {
        if (url != null && !url.isBlank()) {
            this.evidenceUrls.add(url);
        }
    }

    /**
     * Resolves the dispute with a given outcome.
     */
    public void resolve(DisputeStatus outcome, String note) {
        this.status = outcome;
        this.resolutionNote = note;
        this.resolvedAt = LocalDateTime.now();
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public String getDisputeId()                        { return disputeId; }
    public void   setDisputeId(String id)               { this.disputeId = id; }

    public String getPenaltyId()                        { return penaltyId; }
    public void   setPenaltyId(String id)               { this.penaltyId = id; }

    public String getAgreementId()                      { return agreementId; }
    public void   setAgreementId(String id)             { this.agreementId = id; }

    public String getCustomerId()                       { return customerId; }
    public void   setCustomerId(String id)              { this.customerId = id; }

    public DisputeStatus getStatus()                    { return status; }
    public void          setStatus(DisputeStatus s)     { this.status = s; }

    public String getDescription()                      { return description; }
    public void   setDescription(String d)              { this.description = d; }

    public List<String> getEvidenceUrls()               { return evidenceUrls; }
    public void setEvidenceUrls(List<String> e)         { this.evidenceUrls = e; }

    public LocalDateTime getSubmittedAt()               { return submittedAt; }
    public void          setSubmittedAt(LocalDateTime t){ this.submittedAt = t; }

    public LocalDateTime getResolvedAt()                { return resolvedAt; }
    public void          setResolvedAt(LocalDateTime t) { this.resolvedAt = t; }

    public String getResolutionNote()                   { return resolutionNote; }
    public void   setResolutionNote(String n)           { this.resolutionNote = n; }

    public boolean isPhysicalEvidencePending()          { return physicalEvidencePending; }
    public void    setPhysicalEvidencePending(boolean b){ this.physicalEvidencePending = b; }

    public String getPhysicalEvidenceDescription()      { return physicalEvidenceDescription; }
    public void   setPhysicalEvidenceDescription(String d) { this.physicalEvidenceDescription = d; }

    public LocalDateTime getDraftSavedAt()              { return draftSavedAt; }
    public void          setDraftSavedAt(LocalDateTime t){ this.draftSavedAt = t; }
}