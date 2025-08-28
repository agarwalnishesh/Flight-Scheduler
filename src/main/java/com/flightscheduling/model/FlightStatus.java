package com.flightscheduling.model;

/**
 * Enumeration of possible flight statuses
 */
public enum FlightStatus {
    SCHEDULED("Scheduled"),
    CONFIRMED("Confirmed"),
    DELAYED("Delayed"),
    CANCELLED("Cancelled"),
    IN_FLIGHT("In Flight"),
    ARRIVED("Arrived"),
    BOARDING("Boarding");
    
    private final String displayName;
    
    FlightStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}

