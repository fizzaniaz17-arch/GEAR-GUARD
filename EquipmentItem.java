package com.gearguard.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a single rentable equipment item in the GearGuard system.
 * Maps directly to the EquipmentItem entity in the class diagram.
 */
public class EquipmentItem {

    // ── Enums ─────────────────────────────────────────────────────────────────
    public enum EquipmentType { DRONE, CAMERA, LENS, GIMBAL, BATTERY, ACCESSORY, OTHER }

    public enum ItemStatus {
        AVAILABLE, RESERVED, ON_RENT, UNDER_INSPECTION,
        MAINTENANCE_REQUIRED, RETIRED, INSPECTION_PENDING
    }

    // ── Minimum health threshold below which booking is rejected ─────────────
    public static final int DEFAULT_MIN_HEALTH_SCORE = 40;

    // ── Fields ──────────────────────────────────────────────────────────────
    private String itemId;
    private String serialNumber;
    private String name;
    private EquipmentType type;
    private int healthScore;             // 0-100
    private ItemStatus status;
    private BigDecimal marketValue;
    private double flightHours;          // for drones
    private int shutterCount;            // for cameras
    private String description;
    private String kitId;               // null if standalone
    private LocalDateTime lastInspected;
    private int minHealthThreshold;

    // ── Constructor ──────────────────────────────────────────────────────────
    public EquipmentItem() {
        this.healthScore = 100;
        this.status = ItemStatus.AVAILABLE;
        this.minHealthThreshold = DEFAULT_MIN_HEALTH_SCORE;
    }

    public EquipmentItem(String itemId, String serialNumber, String name,
                         EquipmentType type, int healthScore, ItemStatus status,
                         BigDecimal marketValue, double flightHours, int shutterCount,
                         String description, String kitId, LocalDateTime lastInspected,
                         int minHealthThreshold) {
        this.itemId = itemId;
        this.serialNumber = serialNumber;
        this.name = name;
        this.type = type;
        this.healthScore = healthScore;
        this.status = status;
        this.marketValue = marketValue;
        this.flightHours = flightHours;
        this.shutterCount = shutterCount;
        this.description = description;
        this.kitId = kitId;
        this.lastInspected = lastInspected;
        this.minHealthThreshold = minHealthThreshold;
    }

    // ── Business Methods ─────────────────────────────────────────────────────

    /**
     * Adjusts health score by delta, clamped to [0, 100].
     * Logs the change in the calling service.
     */
    public void updateHealthScore(int delta) {
        this.healthScore = Math.max(0, Math.min(100, this.healthScore + delta));
    }

    /**
     * Returns true if healthScore >= minHealthThreshold — safe to rent.
     */
    public boolean checkSafetyThreshold() {
        return this.healthScore >= this.minHealthThreshold;
    }

    /**
     * Transitions item to MAINTENANCE_REQUIRED state if health is critically low.
     */
    public void triggerServiceState() {
        if (this.healthScore < this.minHealthThreshold) {
            this.status = ItemStatus.MAINTENANCE_REQUIRED;
        }
    }

    // ── Getters & Setters ────────────────────────────────────────────────────
    public String getItemId()                       { return itemId; }
    public void   setItemId(String id)              { this.itemId = id; }

    public String getSerialNumber()                 { return serialNumber; }
    public void   setSerialNumber(String s)         { this.serialNumber = s; }

    public String getName()                         { return name; }
    public void   setName(String name)              { this.name = name; }

    public EquipmentType getType()                  { return type; }
    public void          setType(EquipmentType t)   { this.type = t; }

    public int  getHealthScore()                    { return healthScore; }
    public void setHealthScore(int h)               { this.healthScore = h; }

    public ItemStatus getStatus()                   { return status; }
    public void       setStatus(ItemStatus s)       { this.status = s; }

    public BigDecimal getMarketValue()              { return marketValue; }
    public void       setMarketValue(BigDecimal v)  { this.marketValue = v; }

    public double getFlightHours()                  { return flightHours; }
    public void   setFlightHours(double f)          { this.flightHours = f; }

    public int  getShutterCount()                   { return shutterCount; }
    public void setShutterCount(int s)              { this.shutterCount = s; }

    public String getDescription()                  { return description; }
    public void   setDescription(String d)          { this.description = d; }

    public String getKitId()                        { return kitId; }
    public void   setKitId(String k)                { this.kitId = k; }

    public LocalDateTime getLastInspected()         { return lastInspected; }
    public void setLastInspected(LocalDateTime t)   { this.lastInspected = t; }

    public int  getMinHealthThreshold()             { return minHealthThreshold; }
    public void setMinHealthThreshold(int m)        { this.minHealthThreshold = m; }

    @Override
    public String toString() {
        return "EquipmentItem{id='" + itemId + "', name='" + name + "', health=" + healthScore + ", status=" + status + "}";
    }
}