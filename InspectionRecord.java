package com.gearguard.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents either a pre-rental or return inspection record.
 * Covers UC-04 (Pre-Rental Digital Inspection) and UC-07 (Technical Return Inspection).
 */
public class InspectionRecord {

    // ── Enums ─────────────────────────────────────────────────────────────────
    public enum InspectionType { PRE_RENTAL, RETURN }

    public enum SignOffStatus { PENDING, SIGNED, DISPUTED }

    // ── Inner class: ChecklistItem ────────────────────────────────────────────
    public static class ChecklistItem {
        private String itemLabel;
        private String result;        // "PASS", "FAIL", "NOTE", "DEFERRED"
        private String note;
        private boolean automated;   // true if value came from hardware

        public ChecklistItem() {}
        public ChecklistItem(String itemLabel, String result, String note, boolean automated) {
            this.itemLabel = itemLabel;
            this.result = result;
            this.note = note;
            this.automated = automated;
        }

        public String getItemLabel()              { return itemLabel; }
        public void   setItemLabel(String l)      { this.itemLabel = l; }
        public String getResult()                 { return result; }
        public void   setResult(String r)         { this.result = r; }
        public String getNote()                   { return note; }
        public void   setNote(String n)           { this.note = n; }
        public boolean isAutomated()              { return automated; }
        public void    setAutomated(boolean a)    { this.automated = a; }
    }

    // ── Fields ──────────────────────────────────────────────────────────────
    private String recordId;
    private InspectionType type;
    private String agreementId;
    private String equipmentItemId;
    private String performedById;       // customerId (pre) or staffId (return)
    private LocalDateTime date;
    private String conditionBefore;
    private String conditionAfter;
    private int healthScoreBefore;
    private int healthScoreAfter;
    private int healthScoreDelta;
    private String notes;
    private SignOffStatus signOffStatus;
    private LocalDateTime signOffTimestamp;
    private String signOffMetadata;     // JSON: { ip, device, sessionId }
    private List<ChecklistItem> checklist;
    private List<String> evidenceUrls;  // uploaded photo/file URLs
    private boolean damageDetected;
    private String damageDescription;

    // ── Constructor ──────────────────────────────────────────────────────────
    public InspectionRecord() {
        this.checklist = new ArrayList<>();
        this.evidenceUrls = new ArrayList<>();
        this.signOffStatus = SignOffStatus.PENDING;
        this.date = LocalDateTime.now();
    }

    // ── Business Methods ─────────────────────────────────────────────────────

    /**
     * Records the condition transition (before → after).
     */
    public void logConditionTransition(String before, String after, int scoreBefore, int scoreAfter) {
        this.conditionBefore = before;
        this.conditionAfter = after;
        this.healthScoreBefore = scoreBefore;
        this.healthScoreAfter = scoreAfter;
        this.healthScoreDelta = scoreAfter - scoreBefore;
    }

    /**
     * Records inspector sign-off with metadata.
     */
    public void signOffInspector(String performedById, String metadata) {
        this.performedById = performedById;
        this.signOffStatus = SignOffStatus.SIGNED;
        this.signOffTimestamp = LocalDateTime.now();
        this.signOffMetadata = metadata;
    }

    /**
     * Checks whether damage exceeds normal wear (delta worse than threshold).
     * threshold is typically -10 per rental.
     */
    public boolean isDamageBeyondWear(int wearTolerance) {
        return this.healthScoreDelta < -wearTolerance;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public String getRecordId()                         { return recordId; }
    public void   setRecordId(String id)                { this.recordId = id; }

    public InspectionType getType()                     { return type; }
    public void           setType(InspectionType t)     { this.type = t; }

    public String getAgreementId()                      { return agreementId; }
    public void   setAgreementId(String id)             { this.agreementId = id; }

    public String getEquipmentItemId()                  { return equipmentItemId; }
    public void   setEquipmentItemId(String id)         { this.equipmentItemId = id; }

    public String getPerformedById()                    { return performedById; }
    public void   setPerformedById(String id)           { this.performedById = id; }

    public LocalDateTime getDate()                      { return date; }
    public void          setDate(LocalDateTime d)       { this.date = d; }

    public String getConditionBefore()                  { return conditionBefore; }
    public void   setConditionBefore(String c)          { this.conditionBefore = c; }

    public String getConditionAfter()                   { return conditionAfter; }
    public void   setConditionAfter(String c)           { this.conditionAfter = c; }

    public int  getHealthScoreBefore()                  { return healthScoreBefore; }
    public void setHealthScoreBefore(int s)             { this.healthScoreBefore = s; }

    public int  getHealthScoreAfter()                   { return healthScoreAfter; }
    public void setHealthScoreAfter(int s)              { this.healthScoreAfter = s; }

    public int  getHealthScoreDelta()                   { return healthScoreDelta; }
    public void setHealthScoreDelta(int d)              { this.healthScoreDelta = d; }

    public String getNotes()                            { return notes; }
    public void   setNotes(String n)                    { this.notes = n; }

    public SignOffStatus getSignOffStatus()             { return signOffStatus; }
    public void setSignOffStatus(SignOffStatus s)       { this.signOffStatus = s; }

    public LocalDateTime getSignOffTimestamp()          { return signOffTimestamp; }
    public void setSignOffTimestamp(LocalDateTime t)    { this.signOffTimestamp = t; }

    public String getSignOffMetadata()                  { return signOffMetadata; }
    public void   setSignOffMetadata(String m)          { this.signOffMetadata = m; }

    public List<ChecklistItem> getChecklist()           { return checklist; }
    public void setChecklist(List<ChecklistItem> c)     { this.checklist = c; }

    public List<String> getEvidenceUrls()               { return evidenceUrls; }
    public void setEvidenceUrls(List<String> e)         { this.evidenceUrls = e; }

    public boolean isDamageDetected()                   { return damageDetected; }
    public void    setDamageDetected(boolean b)         { this.damageDetected = b; }

    public String getDamageDescription()                { return damageDescription; }
    public void   setDamageDescription(String d)        { this.damageDescription = d; }
}