package com.flightscheduling.datastructures;

import com.flightscheduling.model.Airport;
import com.flightscheduling.model.Flight;
import java.util.*;

/**
 * Graph representation of airports and flight routes
 * Used for route optimization and conflict detection
 */
public class AirportGraph {
    private final Map<String, Airport> airports;
    private final Map<String, Set<String>> adjacencyList; // Airport -> Connected Airports
    private final Map<String, Map<String, List<Flight>>> routes; // From -> To -> Flights
    private final Map<String, Set<Flight>> airportFlights; // Airport -> All flights (departure + arrival)
    
    public AirportGraph() {
        this.airports = new HashMap<>();
        this.adjacencyList = new HashMap<>();
        this.routes = new HashMap<>();
        this.airportFlights = new HashMap<>();
    }
    
    /**
     * Add an airport to the graph
     */
    public void addAirport(Airport airport) {
        airports.put(airport.getIataCode(), airport);
        adjacencyList.putIfAbsent(airport.getIataCode(), new HashSet<>());
        routes.putIfAbsent(airport.getIataCode(), new HashMap<>());
        airportFlights.putIfAbsent(airport.getIataCode(), new HashSet<>());
    }
    
    /**
     * Add a flight route between airports
     */
    public void addFlight(Flight flight) {
        String from = flight.getDepartureAirport().getIataCode();
        String to = flight.getArrivalAirport().getIataCode();
        
        // Ensure airports exist
        addAirport(flight.getDepartureAirport());
        addAirport(flight.getArrivalAirport());
        
        // Add to adjacency list (bidirectional for route planning)
        adjacencyList.get(from).add(to);
        adjacencyList.get(to).add(from);
        
        // Add to routes
        routes.get(from).putIfAbsent(to, new ArrayList<>());
        routes.get(from).get(to).add(flight);
        
        // Add to airport flights
        airportFlights.get(from).add(flight);
        airportFlights.get(to).add(flight);
    }
    
    /**
     * Remove a flight from the graph
     */
    public void removeFlight(Flight flight) {
        String from = flight.getDepartureAirport().getIataCode();
        String to = flight.getArrivalAirport().getIataCode();
        
        if (routes.containsKey(from) && routes.get(from).containsKey(to)) {
            routes.get(from).get(to).remove(flight);
            
            // Remove empty route
            if (routes.get(from).get(to).isEmpty()) {
                routes.get(from).remove(to);
                
                // Check if we should remove adjacency (no flights in either direction)
                if (!routes.containsKey(to) || !routes.get(to).containsKey(from) || 
                    routes.get(to).get(from).isEmpty()) {
                    adjacencyList.get(from).remove(to);
                    adjacencyList.get(to).remove(from);
                }
            }
        }
        
        airportFlights.get(from).remove(flight);
        airportFlights.get(to).remove(flight);
    }
    
    /**
     * Get all flights departing from an airport
     */
    public List<Flight> getDepartureFlights(String airportCode) {
        return airportFlights.getOrDefault(airportCode, new HashSet<>()).stream()
                .filter(f -> f.getDepartureAirport().getIataCode().equals(airportCode))
                .sorted(Comparator.comparing(Flight::getScheduledDeparture))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    /**
     * Get all flights arriving at an airport
     */
    public List<Flight> getArrivalFlights(String airportCode) {
        return airportFlights.getOrDefault(airportCode, new HashSet<>()).stream()
                .filter(f -> f.getArrivalAirport().getIataCode().equals(airportCode))
                .sorted(Comparator.comparing(Flight::getScheduledArrival))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
    
    /**
     * Find shortest path between airports (for route optimization)
     */
    public List<String> findShortestPath(String fromAirport, String toAirport) {
        if (!airports.containsKey(fromAirport) || !airports.containsKey(toAirport)) {
            return new ArrayList<>();
        }
        
        Map<String, String> previous = new HashMap<>();
        Map<String, Double> distances = new HashMap<>();
        PriorityQueue<String> queue = new PriorityQueue<>(
            Comparator.comparing(distances::get)
        );
        
        // Initialize distances
        for (String airport : airports.keySet()) {
            distances.put(airport, Double.MAX_VALUE);
        }
        distances.put(fromAirport, 0.0);
        queue.offer(fromAirport);
        
        while (!queue.isEmpty()) {
            String current = queue.poll();
            
            if (current.equals(toAirport)) {
                break; // Found shortest path
            }
            
            for (String neighbor : adjacencyList.getOrDefault(current, new HashSet<>())) {
                double distance = airports.get(current).distanceTo(airports.get(neighbor));
                double newDistance = distances.get(current) + distance;
                
                if (newDistance < distances.get(neighbor)) {
                    distances.put(neighbor, newDistance);
                    previous.put(neighbor, current);
                    queue.offer(neighbor);
                }
            }
        }
        
        // Reconstruct path
        List<String> path = new ArrayList<>();
        String current = toAirport;
        while (current != null) {
            path.add(0, current);
            current = previous.get(current);
        }
        
        return path.get(0).equals(fromAirport) ? path : new ArrayList<>();
    }
    
    /**
     * Get all airports connected to a given airport
     */
    public Set<String> getConnectedAirports(String airportCode) {
        return new HashSet<>(adjacencyList.getOrDefault(airportCode, new HashSet<>()));
    }
    
    /**
     * Get airport by IATA code
     */
    public Airport getAirport(String iataCode) {
        return airports.get(iataCode);
    }
    
    /**
     * Get all airports
     */
    public Collection<Airport> getAllAirports() {
        return airports.values();
    }
    
    /**
     * Get direct flights between two airports
     */
    public List<Flight> getDirectFlights(String from, String to) {
        return routes.getOrDefault(from, new HashMap<>())
                .getOrDefault(to, new ArrayList<>());
    }
    
    /**
     * Check if two airports are directly connected
     */
    public boolean areDirectlyConnected(String from, String to) {
        return adjacencyList.getOrDefault(from, new HashSet<>()).contains(to);
    }
    
    /**
     * Get airport utilization (number of flights)
     */
    public int getAirportUtilization(String airportCode) {
        return airportFlights.getOrDefault(airportCode, new HashSet<>()).size();
    }
    
    /**
     * Get hub airports (airports with high connectivity)
     */
    public List<Airport> getHubAirports(int minConnections) {
        return airports.values().stream()
                .filter(airport -> adjacencyList.getOrDefault(airport.getIataCode(), new HashSet<>()).size() >= minConnections)
                .sorted((a1, a2) -> Integer.compare(
                    adjacencyList.get(a2.getIataCode()).size(),
                    adjacencyList.get(a1.getIataCode()).size()
                ))
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }
}

