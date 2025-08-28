package com.flightscheduling.datastructures;

import com.flightscheduling.model.Flight;
import java.util.*;

/**
 * Priority queue for flights optimized for scheduling operations
 * Higher priority flights are scheduled first
 */
public class FlightPriorityQueue {
    private final PriorityQueue<Flight> queue;
    private final Map<String, Flight> flightMap; // For O(1) lookups
    
    public FlightPriorityQueue() {
        // Higher priority flights come first (reverse order)
        this.queue = new PriorityQueue<>((f1, f2) -> Double.compare(f2.getPriority(), f1.getPriority()));
        this.flightMap = new HashMap<>();
    }
    
    /**
     * Add a flight to the priority queue
     */
    public boolean add(Flight flight) {
        if (flightMap.containsKey(flight.getFlightNumber())) {
            return false; // Flight already exists
        }
        
        queue.offer(flight);
        flightMap.put(flight.getFlightNumber(), flight);
        return true;
    }
    
    /**
     * Remove and return the highest priority flight
     */
    public Flight poll() {
        Flight flight = queue.poll();
        if (flight != null) {
            flightMap.remove(flight.getFlightNumber());
        }
        return flight;
    }
    
    /**
     * Look at the highest priority flight without removing it
     */
    public Flight peek() {
        return queue.peek();
    }
    
    /**
     * Remove a specific flight by flight number
     */
    public boolean remove(String flightNumber) {
        Flight flight = flightMap.get(flightNumber);
        if (flight == null) {
            return false;
        }
        
        boolean removed = queue.remove(flight);
        if (removed) {
            flightMap.remove(flightNumber);
        }
        return removed;
    }
    
    /**
     * Get a flight by flight number
     */
    public Flight getFlight(String flightNumber) {
        return flightMap.get(flightNumber);
    }
    
    /**
     * Check if the queue contains a flight
     */
    public boolean contains(String flightNumber) {
        return flightMap.containsKey(flightNumber);
    }
    
    /**
     * Get all flights as a list (for batch operations)
     */
    public List<Flight> getAllFlights() {
        return new ArrayList<>(flightMap.values());
    }
    
    /**
     * Get flights by departure airport
     */
    public List<Flight> getFlightsByDepartureAirport(String airportCode) {
        return flightMap.values().stream()
                .filter(f -> f.getDepartureAirport().getIataCode().equals(airportCode))
                .sorted((f1, f2) -> Double.compare(f2.getPriority(), f1.getPriority()))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    /**
     * Get flights by aircraft
     */
    public List<Flight> getFlightsByAircraft(String registrationNumber) {
        return flightMap.values().stream()
                .filter(f -> f.getAircraft().getRegistrationNumber().equals(registrationNumber))
                .sorted((f1, f2) -> f1.getScheduledDeparture().compareTo(f2.getScheduledDeparture()))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    /**
     * Clear all flights
     */
    public void clear() {
        queue.clear();
        flightMap.clear();
    }
    
    /**
     * Get the number of flights
     */
    public int size() {
        return queue.size();
    }
    
    /**
     * Check if the queue is empty
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }
    
    /**
     * Get flights within a priority range (for batch processing)
     */
    public List<Flight> getFlightsInPriorityRange(double minPriority, double maxPriority) {
        return flightMap.values().stream()
                .filter(f -> f.getPriority() >= minPriority && f.getPriority() <= maxPriority)
                .sorted((f1, f2) -> Double.compare(f2.getPriority(), f1.getPriority()))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
}

