package com.flightscheduling.scheduler;

import com.flightscheduling.scheduler.algorithms.ScheduleResult;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.ThreadMXBean;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Performance monitoring and optimization for the flight scheduling system
 * Tracks system metrics to ensure optimal performance under peak load conditions
 */
public class PerformanceMonitor {
    private final Map<String, List<PerformanceMetric>> metrics;
    private final MemoryMXBean memoryBean;
    private final ThreadMXBean threadBean;
    private final Timer metricsTimer;
    
    // Performance thresholds
    private static final long MAX_MEMORY_USAGE_MB = 512;
    private static final long MAX_EXECUTION_TIME_MS = 5000;
    private static final double MIN_SUCCESS_RATE = 0.99;
    private static final int MAX_ACTIVE_THREADS = 20;
    
    public PerformanceMonitor() {
        this.metrics = new ConcurrentHashMap<>();
        this.memoryBean = ManagementFactory.getMemoryMXBean();
        this.threadBean = ManagementFactory.getThreadMXBean();
        this.metricsTimer = new Timer("PerformanceMonitor", true);
        
        // Start periodic metrics collection
        startPeriodicCollection();
    }
    
    /**
     * Record scheduling performance metrics
     */
    public void recordSchedulingMetrics(String algorithmName, ScheduleResult result, 
                                      int inputFlights, long executionTime) {
        String key = algorithmName + "_scheduling";
        
        PerformanceMetric metric = new PerformanceMetric(
            key,
            LocalDateTime.now(),
            executionTime,
            calculateThroughput(inputFlights, executionTime),
            result.getSuccessRate(),
            getCurrentMemoryUsage(),
            threadBean.getThreadCount(),
            inputFlights,
            result.getConflictCount()
        );
        
        metrics.computeIfAbsent(key, k -> new ArrayList<>()).add(metric);
        
        // Check performance thresholds
        checkPerformanceThresholds(metric);
    }
    
    /**
     * Calculate throughput (flights per second)
     */
    private double calculateThroughput(int flights, long timeMs) {
        return timeMs > 0 ? (flights * 1000.0) / timeMs : 0.0;
    }
    
    /**
     * Get current memory usage in MB
     */
    private long getCurrentMemoryUsage() {
        return (memoryBean.getHeapMemoryUsage().getUsed() + 
                memoryBean.getNonHeapMemoryUsage().getUsed()) / (1024 * 1024);
    }
    
    /**
     * Check if performance metrics exceed thresholds
     */
    private void checkPerformanceThresholds(PerformanceMetric metric) {
        List<String> warnings = new ArrayList<>();
        
        if (metric.memoryUsageMB > MAX_MEMORY_USAGE_MB) {
            warnings.add(String.format("High memory usage: %d MB (threshold: %d MB)", 
                metric.memoryUsageMB, MAX_MEMORY_USAGE_MB));
        }
        
        if (metric.executionTimeMs > MAX_EXECUTION_TIME_MS) {
            warnings.add(String.format("Slow execution: %d ms (threshold: %d ms)", 
                metric.executionTimeMs, MAX_EXECUTION_TIME_MS));
        }
        
        if (metric.successRate < MIN_SUCCESS_RATE) {
            warnings.add(String.format("Low success rate: %.2f%% (threshold: %.2f%%)", 
                metric.successRate * 100, MIN_SUCCESS_RATE * 100));
        }
        
        if (metric.activeThreads > MAX_ACTIVE_THREADS) {
            warnings.add(String.format("High thread count: %d (threshold: %d)", 
                metric.activeThreads, MAX_ACTIVE_THREADS));
        }
        
        if (!warnings.isEmpty()) {
            System.err.println("PERFORMANCE WARNING - " + metric.algorithmName + ":");
            warnings.forEach(warning -> System.err.println("  " + warning));
        }
    }
    
    /**
     * Start periodic metrics collection
     */
    private void startPeriodicCollection() {
        metricsTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                collectSystemMetrics();
            }
        }, 10000, 30000); // Every 30 seconds after 10 second delay
    }
    
    /**
     * Collect system-level metrics
     */
    private void collectSystemMetrics() {
        PerformanceMetric systemMetric = new PerformanceMetric(
            "system",
            LocalDateTime.now(),
            0L, // No execution time for system metrics
            0.0, // No throughput for system metrics
            1.0, // Success rate not applicable
            getCurrentMemoryUsage(),
            threadBean.getThreadCount(),
            0, // No input flights
            0  // No conflicts
        );
        
        metrics.computeIfAbsent("system", k -> new ArrayList<>()).add(systemMetric);
    }
    
    /**
     * Get performance summary for a specific algorithm
     */
    public PerformanceSummary getPerformanceSummary(String algorithmName) {
        String key = algorithmName + "_scheduling";
        List<PerformanceMetric> algorithmMetrics = metrics.getOrDefault(key, new ArrayList<>());
        
        if (algorithmMetrics.isEmpty()) {
            return new PerformanceSummary(algorithmName, 0, 0, 0, 0, 0, 0, 0);
        }
        
        // Calculate averages
        double avgExecutionTime = algorithmMetrics.stream()
            .mapToLong(m -> m.executionTimeMs)
            .average()
            .orElse(0.0);
        
        double avgThroughput = algorithmMetrics.stream()
            .mapToDouble(m -> m.throughput)
            .average()
            .orElse(0.0);
        
        double avgSuccessRate = algorithmMetrics.stream()
            .mapToDouble(m -> m.successRate)
            .average()
            .orElse(0.0);
        
        double avgMemoryUsage = algorithmMetrics.stream()
            .mapToLong(m -> m.memoryUsageMB)
            .average()
            .orElse(0.0);
        
        int totalFlights = algorithmMetrics.stream()
            .mapToInt(m -> m.inputFlights)
            .sum();
        
        int totalConflicts = algorithmMetrics.stream()
            .mapToInt(m -> m.conflicts)
            .sum();
        
        return new PerformanceSummary(
            algorithmName,
            algorithmMetrics.size(),
            avgExecutionTime,
            avgThroughput,
            avgSuccessRate,
            avgMemoryUsage,
            totalFlights,
            totalConflicts
        );
    }
    
    /**
     * Get overall system performance report
     */
    public SystemPerformanceReport getSystemReport() {
        Map<String, PerformanceSummary> algorithmSummaries = new HashMap<>();
        
        // Get summaries for all algorithms
        Set<String> algorithms = metrics.keySet().stream()
            .filter(key -> key.endsWith("_scheduling"))
            .map(key -> key.replace("_scheduling", ""))
            .collect(HashSet::new, HashSet::add, HashSet::addAll);
        
        for (String algorithm : algorithms) {
            algorithmSummaries.put(algorithm, getPerformanceSummary(algorithm));
        }
        
        // Get system metrics
        List<PerformanceMetric> systemMetrics = metrics.getOrDefault("system", new ArrayList<>());
        
        return new SystemPerformanceReport(algorithmSummaries, systemMetrics);
    }
    
    /**
     * Clear old metrics to prevent memory buildup
     */
    public void cleanupOldMetrics(int keepLastN) {
        for (List<PerformanceMetric> metricList : metrics.values()) {
            if (metricList.size() > keepLastN) {
                // Keep only the last N metrics
                metricList.subList(0, metricList.size() - keepLastN).clear();
            }
        }
    }
    
    /**
     * Shutdown the performance monitor
     */
    public void shutdown() {
        metricsTimer.cancel();
    }
    
    /**
     * Export metrics to CSV format for analysis
     */
    public String exportToCsv() {
        StringBuilder csv = new StringBuilder();
        csv.append("Algorithm,Timestamp,ExecutionTime(ms),Throughput(flights/s),SuccessRate,MemoryUsage(MB),ActiveThreads,InputFlights,Conflicts\\n");
        
        for (Map.Entry<String, List<PerformanceMetric>> entry : metrics.entrySet()) {
            String algorithmName = entry.getKey();
            for (PerformanceMetric metric : entry.getValue()) {
                csv.append(String.format("%s,%s,%d,%.2f,%.4f,%d,%d,%d,%d\\n",
                    algorithmName,
                    metric.timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                    metric.executionTimeMs,
                    metric.throughput,
                    metric.successRate,
                    metric.memoryUsageMB,
                    metric.activeThreads,
                    metric.inputFlights,
                    metric.conflicts
                ));
            }
        }
        
        return csv.toString();
    }
    
    /**
     * Individual performance metric
     */
    private static class PerformanceMetric {
        final String algorithmName;
        final LocalDateTime timestamp;
        final long executionTimeMs;
        final double throughput;
        final double successRate;
        final long memoryUsageMB;
        final int activeThreads;
        final int inputFlights;
        final int conflicts;
        
        public PerformanceMetric(String algorithmName, LocalDateTime timestamp, 
                               long executionTimeMs, double throughput, double successRate,
                               long memoryUsageMB, int activeThreads, int inputFlights, int conflicts) {
            this.algorithmName = algorithmName;
            this.timestamp = timestamp;
            this.executionTimeMs = executionTimeMs;
            this.throughput = throughput;
            this.successRate = successRate;
            this.memoryUsageMB = memoryUsageMB;
            this.activeThreads = activeThreads;
            this.inputFlights = inputFlights;
            this.conflicts = conflicts;
        }
    }
    
    /**
     * Performance summary for an algorithm
     */
    public static class PerformanceSummary {
        private final String algorithmName;
        private final int executionCount;
        private final double avgExecutionTime;
        private final double avgThroughput;
        private final double avgSuccessRate;
        private final double avgMemoryUsage;
        private final int totalFlights;
        private final int totalConflicts;
        
        public PerformanceSummary(String algorithmName, int executionCount, 
                                double avgExecutionTime, double avgThroughput, double avgSuccessRate,
                                double avgMemoryUsage, int totalFlights, int totalConflicts) {
            this.algorithmName = algorithmName;
            this.executionCount = executionCount;
            this.avgExecutionTime = avgExecutionTime;
            this.avgThroughput = avgThroughput;
            this.avgSuccessRate = avgSuccessRate;
            this.avgMemoryUsage = avgMemoryUsage;
            this.totalFlights = totalFlights;
            this.totalConflicts = totalConflicts;
        }
        
        // Getters
        public String getAlgorithmName() { return algorithmName; }
        public int getExecutionCount() { return executionCount; }
        public double getAvgExecutionTime() { return avgExecutionTime; }
        public double getAvgThroughput() { return avgThroughput; }
        public double getAvgSuccessRate() { return avgSuccessRate; }
        public double getAvgMemoryUsage() { return avgMemoryUsage; }
        public int getTotalFlights() { return totalFlights; }
        public int getTotalConflicts() { return totalConflicts; }
        
        @Override
        public String toString() {
            return String.format(
                "%s: %d executions, %.1fms avg, %.1f flights/s, %.2f%% success, %.1f MB avg memory",
                algorithmName, executionCount, avgExecutionTime, avgThroughput, 
                avgSuccessRate * 100, avgMemoryUsage);
        }
    }
    
    /**
     * Overall system performance report
     */
    public static class SystemPerformanceReport {
        private final Map<String, PerformanceSummary> algorithmSummaries;
        private final List<PerformanceMetric> systemMetrics;
        private final LocalDateTime generatedAt;
        
        public SystemPerformanceReport(Map<String, PerformanceSummary> algorithmSummaries,
                                     List<PerformanceMetric> systemMetrics) {
            this.algorithmSummaries = algorithmSummaries;
            this.systemMetrics = systemMetrics;
            this.generatedAt = LocalDateTime.now();
        }
        
        public void printReport() {
            System.out.println("\\n" + "=".repeat(80));
            System.out.println("                    SYSTEM PERFORMANCE REPORT");
            System.out.println("=".repeat(80));
            System.out.printf("Generated: %s%n", generatedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            System.out.println();
            
            // Algorithm performance
            System.out.println("ALGORITHM PERFORMANCE:");
            System.out.printf("%-20s %-8s %-12s %-15s %-12s %-12s%n", 
                "Algorithm", "Runs", "Avg Time(ms)", "Throughput", "Success Rate", "Memory(MB)");
            System.out.println("-".repeat(80));
            
            for (PerformanceSummary summary : algorithmSummaries.values()) {
                System.out.printf("%-20s %-8d %-12.1f %-15.1f %-12.2f%% %-12.1f%n",
                    summary.algorithmName,
                    summary.executionCount,
                    summary.avgExecutionTime,
                    summary.avgThroughput,
                    summary.avgSuccessRate * 100,
                    summary.avgMemoryUsage);
            }
            
            // System metrics
            if (!systemMetrics.isEmpty()) {
                PerformanceMetric latest = systemMetrics.get(systemMetrics.size() - 1);
                System.out.println("\\nCURRENT SYSTEM STATUS:");
                System.out.printf("Memory Usage: %d MB%n", latest.memoryUsageMB);
                System.out.printf("Active Threads: %d%n", latest.activeThreads);
                System.out.printf("Last Updated: %s%n", 
                    latest.timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
            }
            
            // Performance validation
            System.out.println("\\nPERFORMANCE VALIDATION:");
            validatePerformanceTargets();
        }
        
        private void validatePerformanceTargets() {
            boolean allTargetsMet = true;
            
            for (PerformanceSummary summary : algorithmSummaries.values()) {
                // Check if this algorithm meets performance targets
                boolean meetsTargets = true;
                
                if (summary.avgSuccessRate < MIN_SUCCESS_RATE) {
                    System.out.printf("✗ %s: Success rate %.2f%% below target %.2f%%%n", 
                        summary.algorithmName, summary.avgSuccessRate * 100, MIN_SUCCESS_RATE * 100);
                    meetsTargets = false;
                }
                
                if (summary.avgThroughput < 100) { // Target: 100+ flights/second
                    System.out.printf("✗ %s: Throughput %.1f below target 100 flights/second%n", 
                        summary.algorithmName, summary.avgThroughput);
                    meetsTargets = false;
                }
                
                if (meetsTargets) {
                    System.out.printf("✓ %s: All performance targets met%n", summary.algorithmName);
                } else {
                    allTargetsMet = false;
                }
            }
            
            if (allTargetsMet) {
                System.out.println("\\n✓ OVERALL: All algorithms meet performance targets");
            } else {
                System.out.println("\\n✗ OVERALL: Some algorithms below performance targets");
            }
        }
        
        // Getters
        public Map<String, PerformanceSummary> getAlgorithmSummaries() { return algorithmSummaries; }
        public List<PerformanceMetric> getSystemMetrics() { return systemMetrics; }
        public LocalDateTime getGeneratedAt() { return generatedAt; }
    }
}


