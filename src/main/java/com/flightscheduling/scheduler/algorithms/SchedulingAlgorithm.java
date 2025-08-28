package com.flightscheduling.scheduler.algorithms;

import com.flightscheduling.model.Flight;
import java.util.List;

/**
 * Interface for flight scheduling algorithms
 */
public interface SchedulingAlgorithm {
    
    /**
     * Schedule a list of flights, optimizing for minimal conflicts
     * @param flights List of flights to schedule
     * @return ScheduleResult containing scheduled flights and metrics
     */
    ScheduleResult schedule(List<Flight> flights);
    
    /**
     * Get the name of the algorithm
     */
    String getAlgorithmName();
    
    /**
     * Get algorithm-specific performance metrics
     */
    AlgorithmMetrics getMetrics();
}

/**
 * Container for scheduling results
 */
class ScheduleResult {
    private final List<Flight> scheduledFlights;
    private final List<Flight> unscheduledFlights;
    private final int conflictCount;
    private final long executionTimeMs;
    private final double successRate;
    
    public ScheduleResult(List<Flight> scheduledFlights, List<Flight> unscheduledFlights, 
                         int conflictCount, long executionTimeMs) {
        this.scheduledFlights = scheduledFlights;
        this.unscheduledFlights = unscheduledFlights;
        this.conflictCount = conflictCount;
        this.executionTimeMs = executionTimeMs;
        
        int totalFlights = scheduledFlights.size() + unscheduledFlights.size();
        this.successRate = totalFlights == 0 ? 1.0 : (double) scheduledFlights.size() / totalFlights;
    }
    
    // Getters
    public List<Flight> getScheduledFlights() { return scheduledFlights; }
    public List<Flight> getUnscheduledFlights() { return unscheduledFlights; }
    public int getConflictCount() { return conflictCount; }
    public long getExecutionTimeMs() { return executionTimeMs; }
    public double getSuccessRate() { return successRate; }
    
    @Override
    public String toString() {
        return String.format("ScheduleResult{scheduled=%d, unscheduled=%d, conflicts=%d, successRate=%.2f%%, time=%dms}",
                scheduledFlights.size(), unscheduledFlights.size(), conflictCount, successRate * 100, executionTimeMs);
    }
}

/**
 * Algorithm performance metrics
 */
class AlgorithmMetrics {
    private long totalExecutionTime;
    private int totalFlightsProcessed;
    private int totalConflictsResolved;
    private double averageSuccessRate;
    private int runsCompleted;
    
    public void recordRun(ScheduleResult result, int inputSize) {
        totalExecutionTime += result.getExecutionTimeMs();
        totalFlightsProcessed += inputSize;
        totalConflictsResolved += result.getConflictCount();
        averageSuccessRate = ((averageSuccessRate * runsCompleted) + result.getSuccessRate()) / (runsCompleted + 1);
        runsCompleted++;
    }
    
    public double getAverageExecutionTime() {
        return runsCompleted == 0 ? 0.0 : (double) totalExecutionTime / runsCompleted;
    }
    
    public double getFlightsPerSecond() {
        return totalExecutionTime == 0 ? 0.0 : (totalFlightsProcessed * 1000.0) / totalExecutionTime;
    }
    
    // Getters
    public long getTotalExecutionTime() { return totalExecutionTime; }
    public int getTotalFlightsProcessed() { return totalFlightsProcessed; }
    public int getTotalConflictsResolved() { return totalConflictsResolved; }
    public double getAverageSuccessRate() { return averageSuccessRate; }
    public int getRunsCompleted() { return runsCompleted; }
    
    @Override
    public String toString() {
        return String.format("Metrics{runs=%d, avgTime=%.2fms, avgSuccess=%.2f%%, throughput=%.1f flights/sec}",
                runsCompleted, getAverageExecutionTime(), averageSuccessRate * 100, getFlightsPerSecond());
    }
}


