package com.flightscheduling.dao;

import com.flightscheduling.model.Aircraft;
import com.flightscheduling.model.AircraftStatus;
import com.flightscheduling.database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Aircraft entities
 */
public class AircraftDAO {
    private final DatabaseConnection dbConnection;
    
    public AircraftDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Find aircraft by registration number
     */
    public Optional<Aircraft> findByRegistrationNumber(String registrationNumber) {
        String sql = "SELECT * FROM aircraft WHERE registration_number = ?";
        
        try (ResultSet rs = dbConnection.executeQuery(sql, registrationNumber)) {
            if (rs.next()) {
                return Optional.of(mapResultSetToAircraft(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding aircraft: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Get all aircraft
     */
    public List<Aircraft> findAll() {
        String sql = "SELECT * FROM aircraft ORDER BY registration_number";
        List<Aircraft> aircraft = new ArrayList<>();
        
        try (ResultSet rs = dbConnection.executeQuery(sql)) {
            while (rs.next()) {
                aircraft.add(mapResultSetToAircraft(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving aircraft: " + e.getMessage());
        }
        
        return aircraft;
    }
    
    /**
     * Get available aircraft
     */
    public List<Aircraft> findAvailableAircraft() {
        String sql = "SELECT * FROM aircraft WHERE status = 'AVAILABLE' ORDER BY passenger_capacity DESC";
        List<Aircraft> aircraft = new ArrayList<>();
        
        try (ResultSet rs = dbConnection.executeQuery(sql)) {
            while (rs.next()) {
                aircraft.add(mapResultSetToAircraft(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving available aircraft: " + e.getMessage());
        }
        
        return aircraft;
    }
    
    /**
     * Update aircraft status
     */
    public boolean updateStatus(String registrationNumber, AircraftStatus status) {
        String sql = "UPDATE aircraft SET status = ? WHERE registration_number = ?";
        
        try {
            int result = dbConnection.executeUpdate(sql, status.name(), registrationNumber);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error updating aircraft status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Update aircraft location
     */
    public boolean updateLocation(String registrationNumber, String airportCode) {
        String sql = "UPDATE aircraft SET current_location = ? WHERE registration_number = ?";
        
        try {
            int result = dbConnection.executeUpdate(sql, airportCode, registrationNumber);
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error updating aircraft location: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Map ResultSet to Aircraft object
     */
    private Aircraft mapResultSetToAircraft(ResultSet rs) throws SQLException {
        Aircraft aircraft = new Aircraft(
            rs.getString("registration_number"),
            rs.getString("model"),
            rs.getString("manufacturer"),
            rs.getInt("passenger_capacity"),
            rs.getInt("max_range"),
            rs.getDouble("fuel_consumption_per_hour")
        );
        
        aircraft.setStatus(AircraftStatus.valueOf(rs.getString("status")));
        aircraft.setCurrentLocation(rs.getString("current_location"));
        aircraft.setMaintenanceHoursRemaining(rs.getInt("maintenance_hours_remaining"));
        
        return aircraft;
    }
}


