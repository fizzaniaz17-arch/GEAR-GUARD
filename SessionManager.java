package com.gearguard.util;

import com.gearguard.model.Customer;
import com.gearguard.model.TechnicalStaff;

/**
 * Singleton session manager - holds the currently authenticated user.
 * Supports both Customer and TechnicalStaff logins.
 */
public class SessionManager {

    public enum UserType { CUSTOMER, STAFF }

    private static SessionManager instance;

    private Customer currentCustomer;
    private TechnicalStaff currentStaff;
    private UserType currentUserType;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    public void loginAsCustomer(Customer customer) {
        this.currentCustomer = customer;
        this.currentStaff = null;
        this.currentUserType = UserType.CUSTOMER;
    }

    public void loginAsStaff(TechnicalStaff staff) {
        this.currentStaff = staff;
        this.currentCustomer = null;
        this.currentUserType = UserType.STAFF;
    }

    public void logout() {
        this.currentCustomer = null;
        this.currentStaff = null;
        this.currentUserType = null;
    }

    public boolean isLoggedIn()         { return currentUserType != null; }
    public boolean isCustomer()         { return currentUserType == UserType.CUSTOMER; }
    public boolean isStaff()            { return currentUserType == UserType.STAFF; }

    public Customer getCurrentCustomer()    { return currentCustomer; }
    public TechnicalStaff getCurrentStaff() { return currentStaff; }
    public UserType getCurrentUserType()    { return currentUserType; }

    /** Returns the display name of the current user. */
    public String getCurrentUserName() {
        if (isCustomer() && currentCustomer != null) return currentCustomer.getName();
        if (isStaff() && currentStaff != null) return currentStaff.getName();
        return "Unknown";
    }

    /** Returns the ID of the current user. */
    public String getCurrentUserId() {
        if (isCustomer() && currentCustomer != null) return currentCustomer.getCustomerId();
        if (isStaff() && currentStaff != null) return currentStaff.getStaffId();
        return null;
    }
}