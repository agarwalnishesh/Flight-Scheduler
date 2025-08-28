package com.flightscheduling.datastructures;

import com.flightscheduling.model.Flight;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Efficient data structure for detecting and managing flight conflicts
 * Optimized for handling 1200+ daily flights with minimal resource conflicts
 */
public class ConflictMatrix {
    private final Map<String, Set<Flight>> aircraftSchedule; // Aircraft -> Flights
    private final Map<String, Map<String, Set<Flight>>> airportGateSchedule; // Airport -> Gate -> Flights
    private final Map<String, Set<String>> conflictMap; // Flight -> Conflicting Flights
    private final Map<String, Flight> flightIndex; // Flight Number -> Flight
    
    public ConflictMatrix() {
        this.aircraftSchedule = new ConcurrentHashMap<>();
        this.airportGateSchedule = new ConcurrentHashMap<>();
        this.conflictMap = new ConcurrentHashMap<>();
        this.flightIndex = new ConcurrentHashMap<>();
    }
    
    /**
     * Add a flight to the conflict matrix
     */
    public synchronized void addFlight(Flight flight) {
        String flightNumber = flight.getFlightNumber();
        String aircraftId = flight.getAircraft().getRegistrationNumber();
        String departureAirport = flight.getDepartureAirport().getIataCode();
        String arrivalAirport = flight.getArrivalAirport().getIataCode();
        
        // Add to indices
        flightIndex.put(flightNumber, flight);
        
        // Track aircraft usage
        aircraftSchedule.putIfAbsent(aircraftId, ConcurrentHashMap.newKeySet());
        aircraftSchedule.get(aircraftId).add(flight);
        
        // Track airport gate usage (simplified - using airport as gate)
        addAirportUsage(departureAirport, flight);
        addAirportUsage(arrivalAirport, flight);
        
        // Check for conflicts and update conflict map
        updateConflicts(flight);
    }
    
    private void addAirportUsage(String airport, Flight flight) {
        airportGateSchedule.putIfAbsent(airport, new ConcurrentHashMap<>());
        airportGateSchedule.get(airport).putIfAbsent("GATE1", ConcurrentHashMap.newKeySet()); // Simplified
        airportGateSchedule.get(airport).get("GATE1").add(flight);
    }
    
    /**
     * Remove a flight from the conflict matrix
     */
    public synchronized void removeFlight(String flightNumber) {
        Flight flight = flightIndex.get(flightNumber);
        if (flight == null) return;
        
        String aircraftId = flight.getAircraft().getRegistrationNumber();
        String departureAirport = flight.getDepartureAirport().getIataCode();
        String arrivalAirport = flight.getArrivalAirport().getIataCode();
        
        // Remove from indices
        flightIndex.remove(flightNumber);
        
        // Remove aircraft usage
        if (aircraftSchedule.containsKey(aircraftId)) {
            aircraftSchedule.get(aircraftId).remove(flight);
            if (aircraftSchedule.get(aircraftId).isEmpty()) {
                aircraftSchedule.remove(aircraftId);
            }
        }
        
        // Remove airport usage
        removeAirportUsage(departureAirport, flight);
        removeAirportUsage(arrivalAirport, flight);
        
        // Remove from conflict map
        conflictMap.remove(flightNumber);
        conflictMap.values().forEach(conflicts -> conflicts.remove(flightNumber));
    }
    
    private void removeAirportUsage(String airport, Flight flight) {
        if (airportGateSchedule.containsKey(airport)) {
            airportGateSchedule.get(airport).values().forEach(flights -> flights.remove(flight));
        }
    }
    
    /**
     * Update conflicts for a flight
     */
    private void updateConflicts(Flight flight) {
        String flightNumber = flight.getFlightNumber();
        conflictMap.putIfAbsent(flightNumber, ConcurrentHashMap.newKeySet());
        
        // Check aircraft conflicts
        String aircraftId = flight.getAircraft().getRegistrationNumber();
        for (Flight otherFlight : aircraftSchedule.getOrDefault(aircraftId, new HashSet<>())) {
            if (!otherFlight.equals(flight) && flight.hasConflictWith(otherFlight)) {
                conflictMap.get(flightNumber).add(otherFlight.getFlightNumber());
                conflictMap.putIfAbsent(otherFlight.getFlightNumber(), ConcurrentHashMap.newKeySet());
                conflictMap.get(otherFlight.getFlightNumber()).add(flightNumber);
            }
        }
        
        // Check airport gate conflicts
        checkAirportConflicts(flight, flight.getDepartureAirport().getIataCode());
        checkAirportConflicts(flight, flight.getArrivalAirport().getIataCode());
    }
    
    private void checkAirportConflicts(Flight flight, String airport) {
        String flightNumber = flight.getFlightNumber();
        
        if (airportGateSchedule.containsKey(airport)) {
            for (Set<Flight> gateFlights : airportGateSchedule.get(airport).values()) {
                for (Flight otherFlight : gateFlights) {
                    if (!otherFlight.equals(flight) && flight.hasConflictWith(otherFlight)) {
                        conflictMap.get(flightNumber).add(otherFlight.getFlightNumber());
                        conflictMap.putIfAbsent(otherFlight.getFlightNumber(), ConcurrentHashMap.newKeySet());
                        conflictMap.get(otherFlight.getFlightNumber()).add(flightNumber);
                    }
                }
            }
        }
    }
    
    /**
     * Get all conflicts for a flight
     */
    public Set<String> getConflicts(String flightNumber) {
        return new HashSet<>(conflictMap.getOrDefault(flightNumber, new HashSet<>()));
    }
    
    /**
     * Check if a flight has any conflicts
     */
    public boolean hasConflicts(String flightNumber) {
        return !conflictMap.getOrDefault(flightNumber, new HashSet<>()).isEmpty();
    }
    
    /**
     * Get all flights with conflicts
     */
    public Set<String> getConflictedFlights() {
        return conflictMap.entrySet().stream()
                .filter(entry -> !entry.getValue().isEmpty())
                .map(Map.Entry::getKey)
                .collect(HashSet::new, HashSet::add, HashSet::addAll);
    }
    
    /**
     * Get conflict count for system health monitoring
     */
    public int getTotalConflictCount() {
        return conflictMap.values().stream()
                .mapToInt(Set::size)
                .sum() / 2; // Divide by 2 since conflicts are bidirectional
    }
    
    /**
     * Get aircraft utilization for performance monitoring
     */
    public Map<String, Integer> getAircraftUtilization() {
        Map<String, Integer> utilization = new HashMap<>();
        aircraftSchedule.forEach((aircraft, flights) -> 
            utilization.put(aircraft, flights.size()));
        return utilization;
    }
    
    /**
     * Get airport utilization for performance monitoring
     */
    public Map<String, Integer> getAirportUtilization() {
        Map<String, Integer> utilization = new HashMap<>();
        airportGateSchedule.forEach((airport, gates) -> {
            int totalFlights = gates.values().stream()
                    .mapToInt(Set::size)
                    .sum();
            utilization.put(airport, totalFlights);
        });
        return utilization;
    }
    
    /**
     * Get flights scheduled for a specific aircraft
     */
    public Set<Flight> getAircraftFlights(String aircraftId) {
        return new HashSet<>(aircraftSchedule.getOrDefault(aircraftId, new HashSet<>()));
    }
    
    /**
     * Check if an aircraft is available for a time slot
     */
    public boolean isAircraftAvailable(String aircraftId, Flight newFlight) {
        Set<Flight> existingFlights = aircraftSchedule.getOrDefault(aircraftId, new HashSet<>());
        return existingFlights.stream().noneMatch(flight -> newFlight.hasConflictWith(flight));
    }
    
    /**
     * Get system performance metrics
     */
    public Map<String, Object> getPerformanceMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("totalFlights", flightIndex.size());
        metrics.put("totalConflicts", getTotalConflictCount());
        metrics.put("conflictRate", flightIndex.isEmpty() ? 0.0 : 
                (double) getTotalConflictCount() / flightIndex.size());
        metrics.put("aircraftCount", aircraftSchedule.size());
        metrics.put("airportCount", airportGateSchedule.size());
        return metrics;
    }
    
    /**
     * Clear all data (for testing/reset)
     */
    public synchronized void clear() {
        aircraftSchedule.clear();
        airportGateSchedule.clear();
        conflictMap.clear();
        flightIndex.clear();
    }
}


