package com.flightscheduling.dao;

import com.flightscheduling.model.Airport;
import com.flightscheduling.database.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Data Access Object for Airport entities
 */
public class AirportDAO {
    private final DatabaseConnection dbConnection;
    
    public AirportDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Find airport by IATA code
     */
    public Optional<Airport> findByIataCode(String iataCode) {
        String sql = "SELECT * FROM airports WHERE iata_code = ?";
        
        try (ResultSet rs = dbConnection.executeQuery(sql, iataCode)) {
            if (rs.next()) {
                return Optional.of(mapResultSetToAirport(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error finding airport: " + e.getMessage());
        }
        
        return Optional.empty();
    }
    
    /**
     * Get all airports
     */
    public List<Airport> findAll() {
        String sql = "SELECT * FROM airports ORDER BY name";
        List<Airport> airports = new ArrayList<>();
        
        try (ResultSet rs = dbConnection.executeQuery(sql)) {
            while (rs.next()) {
                airports.add(mapResultSetToAirport(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving airports: " + e.getMessage());
        }
        
        return airports;
    }
    
    /**
     * Get hub airports
     */
    public List<Airport> findHubAirports() {
        String sql = "SELECT * FROM airports WHERE is_hub = true ORDER BY max_gates DESC";
        List<Airport> airports = new ArrayList<>();
        
        try (ResultSet rs = dbConnection.executeQuery(sql)) {
            while (rs.next()) {
                airports.add(mapResultSetToAirport(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving hub airports: " + e.getMessage());
        }
        
        return airports;
    }
    
    /**
     * Map ResultSet to Airport object
     */
    private Airport mapResultSetToAirport(ResultSet rs) throws SQLException {
        return new Airport(
            rs.getString("iata_code"),
            rs.getString("name"),
            rs.getString("city"),
            rs.getString("country"),
            rs.getDouble("latitude"),
            rs.getDouble("longitude"),
            rs.getInt("max_gates"),
            rs.getBoolean("is_hub"),
            rs.getString("timezone")
        );
    }
}


