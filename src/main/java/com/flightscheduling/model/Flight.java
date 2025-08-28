package com.flightscheduling.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a flight in the scheduling system
 */
public class Flight {
    private String flightNumber;
    private String airline;
    private Airport departureAirport;
    private Airport arrivalAirport;
    private LocalDateTime scheduledDeparture;
    private LocalDateTime scheduledArrival;
    private Aircraft aircraft;
    private FlightStatus status;
    private int passengerCapacity;
    private double priority; // Higher priority = more important to schedule
    
    public Flight(String flightNumber, String airline, Airport departureAirport, 
                  Airport arrivalAirport, LocalDateTime scheduledDeparture, 
                  LocalDateTime scheduledArrival, Aircraft aircraft, int passengerCapacity) {
        this.flightNumber = flightNumber;
        this.airline = airline;
        this.departureAirport = departureAirport;
        this.arrivalAirport = arrivalAirport;
        this.scheduledDeparture = scheduledDeparture;
        this.scheduledArrival = scheduledArrival;
        this.aircraft = aircraft;
        this.passengerCapacity = passengerCapacity;
        this.status = FlightStatus.SCHEDULED;
        this.priority = calculatePriority();
    }
    
    private double calculatePriority() {
        // Priority based on passenger capacity and route importance
        double basePriority = passengerCapacity / 100.0;
        
        // Add priority for major hubs
        if (departureAirport.isHub() || arrivalAirport.isHub()) {
            basePriority += 0.5;
        }
        
        return basePriority;
    }
    
    public boolean hasConflictWith(Flight other) {
        // Check aircraft conflict
        if (this.aircraft.equals(other.aircraft)) {
            return timeOverlap(other);
        }
        
        // Check gate conflict at same airport
        if (this.departureAirport.equals(other.departureAirport) || 
            this.arrivalAirport.equals(other.arrivalAirport)) {
            return gateTimeOverlap(other);
        }
        
        return false;
    }
    
    private boolean timeOverlap(Flight other) {
        return this.scheduledDeparture.isBefore(other.scheduledArrival) && 
               this.scheduledArrival.isAfter(other.scheduledDeparture);
    }
    
    private boolean gateTimeOverlap(Flight other) {
        // Assume 30-minute buffer for gate operations
        LocalDateTime thisStart = this.scheduledDeparture.minusMinutes(30);
        LocalDateTime thisEnd = this.scheduledArrival.plusMinutes(30);
        LocalDateTime otherStart = other.scheduledDeparture.minusMinutes(30);
        LocalDateTime otherEnd = other.scheduledArrival.plusMinutes(30);
        
        return thisStart.isBefore(otherEnd) && thisEnd.isAfter(otherStart);
    }
    
    // Getters and Setters
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }
    
    public String getAirline() { return airline; }
    public void setAirline(String airline) { this.airline = airline; }
    
    public Airport getDepartureAirport() { return departureAirport; }
    public void setDepartureAirport(Airport departureAirport) { this.departureAirport = departureAirport; }
    
    public Airport getArrivalAirport() { return arrivalAirport; }
    public void setArrivalAirport(Airport arrivalAirport) { this.arrivalAirport = arrivalAirport; }
    
    public LocalDateTime getScheduledDeparture() { return scheduledDeparture; }
    public void setScheduledDeparture(LocalDateTime scheduledDeparture) { 
        this.scheduledDeparture = scheduledDeparture; 
        this.priority = calculatePriority(); // Recalculate priority
    }
    
    public LocalDateTime getScheduledArrival() { return scheduledArrival; }
    public void setScheduledArrival(LocalDateTime scheduledArrival) { this.scheduledArrival = scheduledArrival; }
    
    public Aircraft getAircraft() { return aircraft; }
    public void setAircraft(Aircraft aircraft) { this.aircraft = aircraft; }
    
    public FlightStatus getStatus() { return status; }
    public void setStatus(FlightStatus status) { this.status = status; }
    
    public int getPassengerCapacity() { return passengerCapacity; }
    public void setPassengerCapacity(int passengerCapacity) { 
        this.passengerCapacity = passengerCapacity;
        this.priority = calculatePriority(); // Recalculate priority
    }
    
    public double getPriority() { return priority; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Flight flight = (Flight) o;
        return Objects.equals(flightNumber, flight.flightNumber);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(flightNumber);
    }
    
    @Override
    public String toString() {
        return String.format("Flight{%s, %s->%s, %s, %s passengers}", 
                flightNumber, 
                departureAirport.getIataCode(), 
                arrivalAirport.getIataCode(), 
                scheduledDeparture, 
                passengerCapacity);
    }
}

