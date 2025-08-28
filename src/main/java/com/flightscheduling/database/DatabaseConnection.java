package com.flightscheduling.database;

import java.sql.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Database connection manager using H2 embedded database
 * Handles connection pooling and database initialization
 */
public class DatabaseConnection {
    private static final String DB_URL = "jdbc:h2:mem:flightscheduling;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASSWORD = "";
    
    private static DatabaseConnection instance;
    private Connection connection;
    
    private DatabaseConnection() {
        initializeDatabase();
    }
    
    /**
     * Get singleton instance of database connection
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Get database connection
     */
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            Properties props = new Properties();
            props.setProperty("user", DB_USER);
            props.setProperty("password", DB_PASSWORD);
            connection = DriverManager.getConnection(DB_URL, props);
        }
        return connection;
    }
    
    /**
     * Initialize database schema
     */
    private void initializeDatabase() {
        try {
            Connection conn = getConnection();
            createTables(conn);
            insertSampleData(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }
    
    /**
     * Create database tables
     */
    private void createTables(Connection conn) throws SQLException {
        String[] createTableStatements = {
            // Airports table
            """
            CREATE TABLE IF NOT EXISTS airports (
                iata_code VARCHAR(3) PRIMARY KEY,
                name VARCHAR(255) NOT NULL,
                city VARCHAR(100) NOT NULL,
                country VARCHAR(100) NOT NULL,
                latitude DOUBLE NOT NULL,
                longitude DOUBLE NOT NULL,
                max_gates INTEGER NOT NULL,
                is_hub BOOLEAN NOT NULL,
                timezone VARCHAR(50) NOT NULL
            )
            """,
            
            // Aircraft table
            """
            CREATE TABLE IF NOT EXISTS aircraft (
                registration_number VARCHAR(20) PRIMARY KEY,
                model VARCHAR(100) NOT NULL,
                manufacturer VARCHAR(100) NOT NULL,
                passenger_capacity INTEGER NOT NULL,
                max_range INTEGER NOT NULL,
                fuel_consumption_per_hour DOUBLE NOT NULL,
                status VARCHAR(50) NOT NULL,
                current_location VARCHAR(3),
                maintenance_hours_remaining INTEGER NOT NULL,
                FOREIGN KEY (current_location) REFERENCES airports(iata_code)
            )
            """,
            
            // Flights table
            """
            CREATE TABLE IF NOT EXISTS flights (
                flight_number VARCHAR(20) PRIMARY KEY,
                airline VARCHAR(100) NOT NULL,
                departure_airport VARCHAR(3) NOT NULL,
                arrival_airport VARCHAR(3) NOT NULL,
                scheduled_departure TIMESTAMP NOT NULL,
                scheduled_arrival TIMESTAMP NOT NULL,
                aircraft_registration VARCHAR(20) NOT NULL,
                passenger_capacity INTEGER NOT NULL,
                status VARCHAR(50) NOT NULL,
                priority DOUBLE NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (departure_airport) REFERENCES airports(iata_code),
                FOREIGN KEY (arrival_airport) REFERENCES airports(iata_code),
                FOREIGN KEY (aircraft_registration) REFERENCES aircraft(registration_number)
            )
            """,
            
            // Schedule results table for simulation tracking
            """
            CREATE TABLE IF NOT EXISTS schedule_results (
                id INTEGER AUTO_INCREMENT PRIMARY KEY,
                algorithm_name VARCHAR(100) NOT NULL,
                total_flights INTEGER NOT NULL,
                scheduled_flights INTEGER NOT NULL,
                unscheduled_flights INTEGER NOT NULL,
                conflict_count INTEGER NOT NULL,
                execution_time_ms BIGINT NOT NULL,
                success_rate DOUBLE NOT NULL,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """,
            
            // Performance metrics table
            """
            CREATE TABLE IF NOT EXISTS performance_metrics (
                id INTEGER AUTO_INCREMENT PRIMARY KEY,
                metric_name VARCHAR(100) NOT NULL,
                metric_value DOUBLE NOT NULL,
                metric_type VARCHAR(50) NOT NULL,
                recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """
        };
        
        for (String sql : createTableStatements) {
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(sql);
            }
        }
    }
    
    /**
     * Insert sample data for testing and demonstration
     */
    private void insertSampleData(Connection conn) throws SQLException {
        // Check if data already exists
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM airports")) {
            if (rs.next() && rs.getInt(1) > 0) {
                return; // Data already exists
            }
        }
        
        // Insert sample airports
        String insertAirports = """
            INSERT INTO airports (iata_code, name, city, country, latitude, longitude, max_gates, is_hub, timezone) VALUES
            ('JFK', 'John F Kennedy International Airport', 'New York', 'USA', 40.6413, -73.7781, 80, true, 'America/New_York'),
            ('LAX', 'Los Angeles International Airport', 'Los Angeles', 'USA', 33.9425, -118.4081, 70, true, 'America/Los_Angeles'),
            ('ORD', 'Chicago O''Hare International Airport', 'Chicago', 'USA', 41.9742, -87.9073, 75, true, 'America/Chicago'),
            ('ATL', 'Hartsfield-Jackson Atlanta International Airport', 'Atlanta', 'USA', 33.6407, -84.4277, 90, true, 'America/New_York'),
            ('DFW', 'Dallas/Fort Worth International Airport', 'Dallas', 'USA', 32.8998, -97.0403, 85, true, 'America/Chicago'),
            ('DEN', 'Denver International Airport', 'Denver', 'USA', 39.8561, -104.6737, 60, true, 'America/Denver'),
            ('MIA', 'Miami International Airport', 'Miami', 'USA', 25.7959, -80.2870, 55, true, 'America/New_York'),
            ('SEA', 'Seattle-Tacoma International Airport', 'Seattle', 'USA', 47.4502, -122.3088, 50, false, 'America/Los_Angeles'),
            ('BOS', 'Logan International Airport', 'Boston', 'USA', 42.3656, -71.0096, 45, false, 'America/New_York'),
            ('LAS', 'McCarran International Airport', 'Las Vegas', 'USA', 36.0840, -115.1537, 40, false, 'America/Los_Angeles')
            """;
        
        // Insert sample aircraft
        String insertAircraft = """
            INSERT INTO aircraft (registration_number, model, manufacturer, passenger_capacity, max_range, fuel_consumption_per_hour, status, current_location, maintenance_hours_remaining) VALUES
            ('N123AA', 'A320', 'Airbus', 180, 6150, 550, 'AVAILABLE', 'JFK', 150),
            ('N456BB', 'B737-800', 'Boeing', 189, 5765, 600, 'AVAILABLE', 'LAX', 200),
            ('N789CC', 'A321', 'Airbus', 220, 7400, 650, 'AVAILABLE', 'ORD', 180),
            ('N101DD', 'B777-300', 'Boeing', 396, 11135, 1200, 'AVAILABLE', 'ATL', 190),
            ('N202EE', 'A330-300', 'Airbus', 335, 11750, 1100, 'AVAILABLE', 'DFW', 160),
            ('N303FF', 'B787-9', 'Boeing', 290, 14800, 900, 'AVAILABLE', 'DEN', 220),
            ('N404GG', 'A319', 'Airbus', 156, 6850, 500, 'AVAILABLE', 'MIA', 170),
            ('N505HH', 'B737-900', 'Boeing', 220, 6045, 620, 'AVAILABLE', 'SEA', 140),
            ('N606II', 'A350-900', 'Airbus', 325, 15000, 950, 'AVAILABLE', 'BOS', 250),
            ('N707JJ', 'B767-300', 'Boeing', 269, 11000, 800, 'AVAILABLE', 'LAS', 130)
            """;
        
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(insertAirports);
            stmt.execute(insertAircraft);
        }
    }
    
    /**
     * Execute a query and return the result set
     */
    public ResultSet executeQuery(String sql, Object... params) throws SQLException {
        PreparedStatement pstmt = getConnection().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            pstmt.setObject(i + 1, params[i]);
        }
        return pstmt.executeQuery();
    }
    
    /**
     * Execute an update statement
     */
    public int executeUpdate(String sql, Object... params) throws SQLException {
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                pstmt.setObject(i + 1, params[i]);
            }
            return pstmt.executeUpdate();
        }
    }
    
    /**
     * Close database connection
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }
    
    /**
     * Get database statistics for monitoring
     */
    public Map<String, Integer> getDatabaseStats() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        
        String[] tables = {"airports", "aircraft", "flights", "schedule_results", "performance_metrics"};
        
        for (String table : tables) {
            try (ResultSet rs = executeQuery("SELECT COUNT(*) FROM " + table)) {
                if (rs.next()) {
                    stats.put(table, rs.getInt(1));
                }
            }
        }
        
        return stats;
    }
}
