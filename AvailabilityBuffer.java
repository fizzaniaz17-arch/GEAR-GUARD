package com.gearguard.model;

import java.time.LocalDateTime;

/**
 * Represents the mandatory 24-hour post-rental inspection buffer window.
 * Auto-created when a reservation is confirmed (UC-03).
 */
public class AvailabilityBuffer {

    public enum BufferPurpose { POST_RENTAL_INSPECTION, PRE_RENTAL_PREP, MAINTENANCE }

    private String bufferId;
    private String equipmentItemId;
    private String agreementId;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int durationHours;
    private BufferPurpose purpose;

    public AvailabilityBuffer() {
        this.durationHours = 24;
        this.purpose = BufferPurpose.POST_RENTAL_INSPECTION;
    }

    public AvailabilityBuffer(String bufferId, String equipmentItemId, String agreementId,
                              LocalDateTime startTime, int durationHours, BufferPurpose purpose) {
        this.bufferId = bufferId;
        this.equipmentItemId = equipmentItemId;
        this.agreementId = agreementId;
        this.startTime = startTime;
        this.endTime = startTime.plusHours(durationHours);
        this.durationHours = durationHours;
        this.purpose = purpose;
    }

    /** Schedules buffer immediately after rental end date. */
    public void scheduleBuffer(LocalDateTime rentalEndDate) {
        this.startTime = rentalEndDate;
        this.endTime = rentalEndDate.plusHours(this.durationHours);
    }

    /** Returns true if the given date range overlaps with this buffer. */
    public boolean overlaps(LocalDateTime from, LocalDateTime to) {
        return !endTime.isBefore(from) && !startTime.isAfter(to);
    }

    public String getBufferId()                         { return bufferId; }
    public void   setBufferId(String id)                { this.bufferId = id; }

    public String getEquipmentItemId()                  { return equipmentItemId; }
    public void   setEquipmentItemId(String id)         { this.equipmentItemId = id; }

    public String getAgreementId()                      { return agreementId; }
    public void   setAgreementId(String id)             { this.agreementId = id; }

    public LocalDateTime getStartTime()                 { return startTime; }
    public void          setStartTime(LocalDateTime t)  { this.startTime = t; }

    public LocalDateTime getEndTime()                   { return endTime; }
    public void          setEndTime(LocalDateTime t)    { this.endTime = t; }

    public int  getDurationHours()                      { return durationHours; }
    public void setDurationHours(int d)                 { this.durationHours = d; }

    public BufferPurpose getPurpose()                   { return purpose; }
    public void          setPurpose(BufferPurpose p)    { this.purpose = p; }
}