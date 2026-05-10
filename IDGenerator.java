package com.gearguard.util;

import java.util.UUID;

/**
 * Generates unique IDs for all entities.
 * Uses UUID-based generation with entity-specific prefixes.
 */
public class IDGenerator {

    private IDGenerator() {}

    public static String generateCustomerId()   { return "CUST-" + shortUUID(); }
    public static String generateAgreementId()  { return "AGMT-" + shortUUID(); }
    public static String generateItemId()       { return "ITEM-" + shortUUID(); }
    public static String generateInspectionId() { return "INSP-" + shortUUID(); }
    public static String generateBufferId()     { return "BUFF-" + shortUUID(); }
    public static String generatePenaltyId()    { return "PNLT-" + shortUUID(); }
    public static String generateDisputeId()    { return "DISP-" + shortUUID(); }
    public static String generateStaffId()      { return "STFF-" + shortUUID(); }

    private static String shortUUID() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
    }
}