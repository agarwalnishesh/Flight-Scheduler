package com.flightscheduling.model;

/**
 * Enumeration of possible aircraft statuses
 */
public enum AircraftStatus {
    AVAILABLE("Available"),
    IN_FLIGHT("In Flight"),
    MAINTENANCE("Under Maintenance"),
    OUT_OF_SERVICE("Out of Service"),
    REFUELING("Refueling"),
    BOARDING("Boarding Passengers");
    
    private final String displayName;
    
    AircraftStatus(String displayName) {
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

