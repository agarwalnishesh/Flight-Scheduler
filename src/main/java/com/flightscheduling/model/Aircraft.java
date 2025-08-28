package com.flightscheduling.model;

import java.util.Objects;

/**
 * Represents an aircraft in the flight scheduling system
 */
public class Aircraft {
    private String registrationNumber;
    private String model;
    private String manufacturer;
    private int passengerCapacity;
    private int maxRange; // in kilometers
    private double fuelConsumptionPerHour; // in gallons
    private AircraftStatus status;
    private String currentLocation; // Airport IATA code
    private int maintenanceHoursRemaining;
    
    public Aircraft(String registrationNumber, String model, String manufacturer, 
                    int passengerCapacity, int maxRange, double fuelConsumptionPerHour) {
        this.registrationNumber = registrationNumber;
        this.model = model;
        this.manufacturer = manufacturer;
        this.passengerCapacity = passengerCapacity;
        this.maxRange = maxRange;
        this.fuelConsumptionPerHour = fuelConsumptionPerHour;
        this.status = AircraftStatus.AVAILABLE;
        this.maintenanceHoursRemaining = 200; // Default maintenance cycle
    }
    
    /**
     * Check if aircraft can handle a route based on range
     */
    public boolean canHandleRoute(Airport departure, Airport arrival) {
        double distance = departure.distanceTo(arrival);
        return distance <= maxRange * 0.9; // 10% safety margin
    }
    
    /**
     * Check if aircraft needs maintenance
     */
    public boolean needsMaintenance() {
        return maintenanceHoursRemaining <= 10; // Needs maintenance within 10 hours
    }
    
    /**
     * Reduce maintenance hours after a flight
     */
    public void reduceMaintenanceHours(int flightHours) {
        this.maintenanceHoursRemaining = Math.max(0, this.maintenanceHoursRemaining - flightHours);
    }
    
    /**
     * Reset maintenance hours after maintenance
     */
    public void performMaintenance() {
        this.maintenanceHoursRemaining = 200;
        this.status = AircraftStatus.AVAILABLE;
    }
    
    // Getters and Setters
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    
    public int getPassengerCapacity() { return passengerCapacity; }
    public void setPassengerCapacity(int passengerCapacity) { this.passengerCapacity = passengerCapacity; }
    
    public int getMaxRange() { return maxRange; }
    public void setMaxRange(int maxRange) { this.maxRange = maxRange; }
    
    public double getFuelConsumptionPerHour() { return fuelConsumptionPerHour; }
    public void setFuelConsumptionPerHour(double fuelConsumptionPerHour) { this.fuelConsumptionPerHour = fuelConsumptionPerHour; }
    
    public AircraftStatus getStatus() { return status; }
    public void setStatus(AircraftStatus status) { this.status = status; }
    
    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }
    
    public int getMaintenanceHoursRemaining() { return maintenanceHoursRemaining; }
    public void setMaintenanceHoursRemaining(int maintenanceHoursRemaining) { this.maintenanceHoursRemaining = maintenanceHoursRemaining; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Aircraft aircraft = (Aircraft) o;
        return Objects.equals(registrationNumber, aircraft.registrationNumber);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(registrationNumber);
    }
    
    @Override
    public String toString() {
        return String.format("%s %s (%s) - %d passengers, %d km range", 
                manufacturer, model, registrationNumber, passengerCapacity, maxRange);
    }
}

