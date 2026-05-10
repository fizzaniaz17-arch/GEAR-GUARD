package com.gearguard.model;

/**
 * Represents a Technical Staff member who performs return inspections (UC-07).
 */
public class TechnicalStaff {

    public enum Role { INSPECTOR, SENIOR_INSPECTOR, SHOP_OWNER }

    private String staffId;
    private String name;
    private String email;
    private String passwordHash;
    private String specialization;
    private String certificationLevel;
    private int activeInspections;
    private Role role;

    public TechnicalStaff() {
        this.role = Role.INSPECTOR;
        this.activeInspections = 0;
    }

    public TechnicalStaff(String staffId, String name, String email,
                          String passwordHash, String specialization,
                          String certificationLevel, Role role) {
        this.staffId = staffId;
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.specialization = specialization;
        this.certificationLevel = certificationLevel;
        this.role = role;
        this.activeInspections = 0;
    }

    /** Runs the return checklist for the given equipment type. */
    public boolean runReturnChecklist(String equipmentType) {
        return this.role == Role.INSPECTOR
                || this.role == Role.SENIOR_INSPECTOR
                || this.role == Role.SHOP_OWNER;
    }

    /** Flags invisible/subtle damage discovered during inspection. */
    public void flagInvisibleDamage() {
        this.activeInspections++;
    }

    public String getStaffId()                          { return staffId; }
    public void   setStaffId(String id)                 { this.staffId = id; }

    public String getName()                             { return name; }
    public void   setName(String name)                  { this.name = name; }

    public String getEmail()                            { return email; }
    public void   setEmail(String email)                { this.email = email; }

    public String getPasswordHash()                     { return passwordHash; }
    public void   setPasswordHash(String h)             { this.passwordHash = h; }

    public String getSpecialization()                   { return specialization; }
    public void   setSpecialization(String s)           { this.specialization = s; }

    public String getCertificationLevel()               { return certificationLevel; }
    public void   setCertificationLevel(String c)       { this.certificationLevel = c; }

    public int  getActiveInspections()                  { return activeInspections; }
    public void setActiveInspections(int a)             { this.activeInspections = a; }

    public Role getRole()                               { return role; }
    public void setRole(Role r)                         { this.role = r; }
}