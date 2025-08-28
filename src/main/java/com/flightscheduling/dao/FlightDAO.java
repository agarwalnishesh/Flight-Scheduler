package com.flightscheduling.dao;

import com.flightscheduling.model.*;
import com.flightscheduling.database.DatabaseConnection;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Data Access Object for Flight entities
 * Handles all database operations for flights
 */
public class FlightDAO {
    private final DatabaseConnection dbConnection;
    private final AirportDAO airportDAO;
    private final AircraftDAO aircraftDAO;
    
    public FlightDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.airportDAO = new AirportDAO();
        this.aircraftDAO = new AircraftDAO();
    }
    
    /**
     * Save a flight to the database
     */
    public boolean save(Flight flight) {
        String sql = """
            INSERT INTO flights (flight_number, airline, departure_airport, arrival_airport, 
                               scheduled_departure, scheduled_arrival, aircraft_registration, 
                               passenger_capacity, status, priority)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                airline = VALUES(airline),
                departure_airport = VALUES(departure_airport),
                arrival_airport = VALUES(arrival_airport),
                scheduled_departure = VALUES(scheduled_departure),
                scheduled_arrival = VALUES(scheduled_arrival),
                aircraft_registration = VALUES(aircraft_registration),
                passenger_capacity = VALUES(passenger_capacity),
                status = VALUES(status),
                priority = VALUES(priority),
                updated_at = CURRENT_TIMESTAMP
            """;
        
        try {
            int result = dbConnection.executeUpdate(sql,
                flight.getFlightNumber(),
                flight.getAirline(),
                flight.getDepartureAirport().getIataCode(),
                flight.getArrivalAirport().getIataCode(),
                Timestamp.valueOf(flight.getScheduledDeparture()),
                Timestamp.valueOf(flight.getScheduledArrival()),
                flight.getAircraft().getRegistrationNumber(),
                flight.getPassengerCapacity(),
                flight.getStatus().name(),
                flight.getPriority()
            );
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error saving flight: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Find a flight by flight number
     */
    public Optional<Flight> findByFlightNumber(String flightNumber) {
        String sql = """
            SELECT f.*, a1.*, a2.*, ac.*
            FROM flights f
            JOIN airports a1 ON f.departure_airport = a1.iata_code
            JOIN airports a2 ON f.arrival_airport = a2.iata_code
            JOIN aircraft ac ON f.aircraft_registration = ac.registration_number
            WHERE f.flight_number = ?
            """;
        
        try (ResultSet rs = dbConnection.executeQuery(sql, flightNumber)) {
            if (rs.next()) {
                return Optional.of(mapResultSetToFlight(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding flight: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Get all flights
     */
    public List<Flight> findAll() {
        String sql = """
            SELECT f.*, a1.*, a2.*, ac.*
            FROM flights f
            JOIN airports a1 ON f.departure_airport = a1.iata_code
            JOIN airports a2 ON f.arrival_airport = a2.iata_code
            JOIN aircraft ac ON f.aircraft_registration = ac.registration_number
            ORDER BY f.scheduled_departure
            """;
        
        List<Flight> flights = new ArrayList<>();
        
        try (ResultSet rs = dbConnection.executeQuery(sql)) {
            while (rs.next()) {
                flights.add(mapResultSetToFlight(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving all flights: " + e.getMessage());
        }
        
        return flights;
    }
    
    /**
     * Get flights by date range
     */
    public List<Flight> findByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        String sql = """
            SELECT f.*, a1.*, a2.*, ac.*
            FROM flights f
            JOIN airports a1 ON f.departure_airport = a1.iata_code
            JOIN airports a2 ON f.arrival_airport = a2.iata_code
            JOIN aircraft ac ON f.aircraft_registration = ac.registration_number
            WHERE f.scheduled_departure BETWEEN ? AND ?
            ORDER BY f.scheduled_departure
            """;
        
        List<Flight> flights = new ArrayList<>();
        
        try (ResultSet rs = dbConnection.executeQuery(sql, 
                Timestamp.valueOf(startDate), Timestamp.valueOf(endDate))) {
            while (rs.next()) {
                flights.add(mapResultSetToFlight(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving flights by date range: " + e.getMessage());
        }
        
        return flights;
    }
    
    /**
     * Get flights by aircraft
     */
    public List<Flight> findByAircraft(String registrationNumber) {
        String sql = """
            SELECT f.*, a1.*, a2.*, ac.*
            FROM flights f
            JOIN airports a1 ON f.departure_airport = a1.iata_code
            JOIN airports a2 ON f.arrival_airport = a2.iata_code
            JOIN aircraft ac ON f.aircraft_registration = ac.registration_number
            WHERE f.aircraft_registration = ?
            ORDER BY f.scheduled_departure
            """;
        
        List<Flight> flights = new ArrayList<>();
        
        try (ResultSet rs = dbConnection.executeQuery(sql, registrationNumber)) {
            while (rs.next()) {
                flights.add(mapResultSetToFlight(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving flights by aircraft: " + e.getMessage());
        }
        
        return flights;
    }
    
    /**
     * Get flights by airport (departure or arrival)
     */
    public List<Flight> findByAirport(String airportCode) {
        String sql = """
            SELECT f.*, a1.*, a2.*, ac.*
            FROM flights f
            JOIN airports a1 ON f.departure_airport = a1.iata_code
            JOIN airports a2 ON f.arrival_airport = a2.iata_code
            JOIN aircraft ac ON f.aircraft_registration = ac.registration_number
            WHERE f.departure_airport = ? OR f.arrival_airport = ?
            ORDER BY f.scheduled_departure
            """;
        
        List<Flight> flights = new ArrayList<>();
        
        try (ResultSet rs = dbConnection.executeQuery(sql, airportCode, airportCode)) {
            while (rs.next()) {
                flights.add(mapResultSetToFlight(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving flights by airport: " + e.getMessage());
        }
        
        return flights;
    }
    
    /**
     * Update flight status
     */
    public boolean updateStatus(String flightNumber, FlightStatus status) {
        String sql = "UPDATE flights SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE flight_number = ?";
        
        try {
            int result = dbConnection.executeUpdate(sql, status.name(), flightNumber);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error updating flight status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Delete a flight
     */
    public boolean delete(String flightNumber) {
        String sql = "DELETE FROM flights WHERE flight_number = ?";
        
        try {
            int result = dbConnection.executeUpdate(sql, flightNumber);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting flight: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Save multiple flights in batch for better performance
     */
    public int saveBatch(List<Flight> flights) {
        String sql = """
            INSERT INTO flights (flight_number, airline, departure_airport, arrival_airport, 
                               scheduled_departure, scheduled_arrival, aircraft_registration, 
                               passenger_capacity, status, priority)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        
        int savedCount = 0;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false);
            
            for (Flight flight : flights) {
                pstmt.setString(1, flight.getFlightNumber());
                pstmt.setString(2, flight.getAirline());
                pstmt.setString(3, flight.getDepartureAirport().getIataCode());
                pstmt.setString(4, flight.getArrivalAirport().getIataCode());
                pstmt.setTimestamp(5, Timestamp.valueOf(flight.getScheduledDeparture()));
                pstmt.setTimestamp(6, Timestamp.valueOf(flight.getScheduledArrival()));
                pstmt.setString(7, flight.getAircraft().getRegistrationNumber());
                pstmt.setInt(8, flight.getPassengerCapacity());
                pstmt.setString(9, flight.getStatus().name());
                pstmt.setDouble(10, flight.getPriority());
                
                pstmt.addBatch();
                savedCount++;
                
                // Execute batch every 100 records
                if (savedCount % 100 == 0) {
                    pstmt.executeBatch();
                }
            }
            
            pstmt.executeBatch(); // Execute remaining records
            conn.commit();
            conn.setAutoCommit(true);
            
        } catch (SQLException e) {
            System.err.println("Error saving flight batch: " + e.getMessage());
            savedCount = 0;
        }
        
        return savedCount;
    }
    
    /**
     * Get flight statistics for reporting
     */
    public Map<String, Object> getFlightStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        try {
            // Total flights
            try (ResultSet rs = dbConnection.executeQuery("SELECT COUNT(*) FROM flights")) {
                if (rs.next()) {
                    stats.put("totalFlights", rs.getInt(1));
                }
            }
            
            // Flights by status
            try (ResultSet rs = dbConnection.executeQuery(
                    "SELECT status, COUNT(*) as count FROM flights GROUP BY status")) {
                Map<String, Integer> statusCounts = new HashMap<>();
                while (rs.next()) {
                    statusCounts.put(rs.getString("status"), rs.getInt("count"));
                }
                stats.put("flightsByStatus", statusCounts);
            }
            
            // Flights by airline
            try (ResultSet rs = dbConnection.executeQuery(
                    "SELECT airline, COUNT(*) as count FROM flights GROUP BY airline ORDER BY count DESC LIMIT 10")) {
                Map<String, Integer> airlineCounts = new HashMap<>();
                while (rs.next()) {
                    airlineCounts.put(rs.getString("airline"), rs.getInt("count"));
                }
                stats.put("flightsByAirline", airlineCounts);
            }
            
            // Average priority
            try (ResultSet rs = dbConnection.executeQuery("SELECT AVG(priority) FROM flights")) {
                if (rs.next()) {
                    stats.put("averagePriority", rs.getDouble(1));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting flight statistics: " + e.getMessage());
        }
        
        return stats;
    }
    
    /**
     * Map ResultSet to Flight object
     */
    private Flight mapResultSetToFlight(ResultSet rs) throws SQLException {
        // Map departure airport (using a1 alias)
        Airport departureAirport = new Airport(
            rs.getString("a1.iata_code"),
            rs.getString("a1.name"),
            rs.getString("a1.city"),
            rs.getString("a1.country"),
            rs.getDouble("a1.latitude"),
            rs.getDouble("a1.longitude"),
            rs.getInt("a1.max_gates"),
            rs.getBoolean("a1.is_hub"),
            rs.getString("a1.timezone")
        );
        
        // Map arrival airport (using a2 alias)
        Airport arrivalAirport = new Airport(
            rs.getString("a2.iata_code"),
            rs.getString("a2.name"),
            rs.getString("a2.city"),
            rs.getString("a2.country"),
            rs.getDouble("a2.latitude"),
            rs.getDouble("a2.longitude"),
            rs.getInt("a2.max_gates"),
            rs.getBoolean("a2.is_hub"),
            rs.getString("a2.timezone")
        );
        
        // Map aircraft (using ac alias)
        Aircraft aircraft = new Aircraft(
            rs.getString("ac.registration_number"),
            rs.getString("ac.model"),
            rs.getString("ac.manufacturer"),
            rs.getInt("ac.passenger_capacity"),
            rs.getInt("ac.max_range"),
            rs.getDouble("ac.fuel_consumption_per_hour")
        );
        aircraft.setStatus(AircraftStatus.valueOf(rs.getString("ac.status")));
        aircraft.setCurrentLocation(rs.getString("ac.current_location"));
        aircraft.setMaintenanceHoursRemaining(rs.getInt("ac.maintenance_hours_remaining"));
        
        // Create flight
        Flight flight = new Flight(
            rs.getString("f.flight_number"),
            rs.getString("f.airline"),
            departureAirport,
            arrivalAirport,
            rs.getTimestamp("f.scheduled_departure").toLocalDateTime(),
            rs.getTimestamp("f.scheduled_arrival").toLocalDateTime(),
            aircraft,
            rs.getInt("f.passenger_capacity")
        );
        
        flight.setStatus(FlightStatus.valueOf(rs.getString("f.status")));
        
        return flight;
    }
}
