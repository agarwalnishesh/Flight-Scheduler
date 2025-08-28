package com.flightscheduling.scheduler;

import com.flightscheduling.model.*;
import com.flightscheduling.scheduler.algorithms.*;
import com.flightscheduling.dao.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Basic integration tests for the flight scheduling system
 */
public class FlightSchedulingTest {
    
    private List<Flight> testFlights;
    private PriorityBasedScheduler priorityScheduler;
    private OptimizedScheduler optimizedScheduler;
    
    @BeforeEach
    void setUp() {
        priorityScheduler = new PriorityBasedScheduler();
        optimizedScheduler = new OptimizedScheduler();
        testFlights = createTestFlights();
    }
    
    @Test
    void testPriorityBasedScheduling() {
        ScheduleResult result = priorityScheduler.schedule(testFlights);
        
        assertNotNull(result);
        assertTrue(result.getScheduledFlights().size() > 0);
        assertTrue(result.getSuccessRate() > 0.8); // At least 80% success rate
        assertTrue(result.getExecutionTimeMs() < 5000); // Under 5 seconds
    }
    
    @Test
    void testOptimizedScheduling() {
        ScheduleResult result = optimizedScheduler.schedule(testFlights);
        
        assertNotNull(result);
        assertTrue(result.getScheduledFlights().size() > 0);
        assertTrue(result.getSuccessRate() > 0.9); // At least 90% success rate
        assertTrue(result.getExecutionTimeMs() < 5000); // Under 5 seconds
        
        optimizedScheduler.shutdown();
    }
    
    @Test
    void testAlgorithmComparison() {
        ScheduleResult priorityResult = priorityScheduler.schedule(new ArrayList<>(testFlights));
        ScheduleResult optimizedResult = optimizedScheduler.schedule(new ArrayList<>(testFlights));
        
        // Optimized algorithm should perform better or equal
        assertTrue(optimizedResult.getSuccessRate() >= priorityResult.getSuccessRate());
        
        optimizedScheduler.shutdown();
    }
    
    @Test
    void testSimulationFramework() {
        FlightSimulation simulation = new FlightSimulation();
        FlightSimulation.SimulationReport report = simulation.runComprehensiveSimulation(100);
        
        assertNotNull(report);
        assertEquals(100, report.getTotalFlights());
        assertTrue(report.getResults().size() >= 1);
        
        simulation.shutdown();
    }
    
    private List<Flight> createTestFlights() {
        List<Flight> flights = new ArrayList<>();
        
        // Create test airports
        Airport jfk = new Airport("JFK", "JFK Airport", "New York", "USA", 
                                 40.6413, -73.7781, 80, true, "America/New_York");
        Airport lax = new Airport("LAX", "LAX Airport", "Los Angeles", "USA", 
                                 33.9425, -118.4081, 70, true, "America/Los_Angeles");
        
        // Create test aircraft
        Aircraft aircraft1 = new Aircraft("N123AA", "A320", "Airbus", 180, 6150, 550);
        Aircraft aircraft2 = new Aircraft("N456BB", "B737", "Boeing", 189, 5765, 600);
        
        // Create test flights
        LocalDateTime baseTime = LocalDateTime.now().plusHours(1);
        
        flights.add(new Flight("AA001", "American Airlines", jfk, lax, 
                              baseTime, baseTime.plusHours(6), aircraft1, 180));
        
        flights.add(new Flight("AA002", "American Airlines", lax, jfk, 
                              baseTime.plusHours(8), baseTime.plusHours(14), aircraft1, 180));
        
        flights.add(new Flight("UA003", "United Airlines", jfk, lax, 
                              baseTime.plusHours(2), baseTime.plusHours(8), aircraft2, 189));
        
        return flights;
    }
}


