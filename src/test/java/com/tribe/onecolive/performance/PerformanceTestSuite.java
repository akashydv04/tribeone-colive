package com.tribe.onecolive.performance;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Performance testing suite for measuring application performance
 * Tests response times, throughput, and memory usage patterns
 * These tests focus on algorithmic and computational performance
 */
public class PerformanceTestSuite {

    private static final int SMALL_LOAD = 100;
    private static final int MEDIUM_LOAD = 1000;
    private static final int LARGE_LOAD = 10000;
    
    @BeforeEach
    void setUp() {
        // Force garbage collection before each test
        System.gc();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    @DisplayName("Test String Processing Performance")
    void testStringProcessingPerformance() {
        List<Long> processingTimes = new ArrayList<>();
        
        for (int i = 0; i < SMALL_LOAD; i++) {
            long startTime = System.nanoTime();
            
            // Simulate string processing operations common in web applications
            String testData = "user@example.com";
            String processed = testData.toLowerCase()
                    .replace("@", "_at_")
                    .concat("_processed")
                    .substring(0, Math.min(20, testData.length() + 10));
            
            assertNotNull(processed);
            
            long endTime = System.nanoTime();
            processingTimes.add(endTime - startTime);
        }
        
        double avgTime = processingTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
        long maxTime = processingTimes.stream().mapToLong(Long::longValue).max().orElse(0L);
        
        System.out.println("String Processing Performance:");
        System.out.println("Operations: " + SMALL_LOAD);
        System.out.println("Average time: " + String.format("%.2f", avgTime / 1000) + " microseconds");
        System.out.println("Max time: " + (maxTime / 1000) + " microseconds");
        
        // Performance assertions (string operations should be very fast)
        assertTrue(avgTime < 100000, "Average string processing time should be under 100 microseconds");
        assertTrue(maxTime < 1000000, "Max string processing time should be under 1 millisecond");
    }

    @Test
    @DisplayName("Test Collection Operations Performance")
    void testCollectionOperationsPerformance() {
        List<Long> operationTimes = new ArrayList<>();
        
        for (int i = 0; i < SMALL_LOAD; i++) {
            long startTime = System.nanoTime();
            
            // Simulate collection operations common in data processing
            List<Integer> numbers = IntStream.range(0, 100).boxed().toList();
            List<Integer> filtered = numbers.stream()
                    .filter(n -> n % 2 == 0)
                    .map(n -> n * 2)
                    .sorted()
                    .toList();
            
            assertEquals(50, filtered.size());
            
            long endTime = System.nanoTime();
            operationTimes.add(endTime - startTime);
        }
        
        double avgTime = operationTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
        long maxTime = operationTimes.stream().mapToLong(Long::longValue).max().orElse(0L);
        
        System.out.println("Collection Operations Performance:");
        System.out.println("Operations: " + SMALL_LOAD);
        System.out.println("Average time: " + String.format("%.2f", avgTime / 1000) + " microseconds");
        System.out.println("Max time: " + (maxTime / 1000) + " microseconds");
        
        // Performance assertions
        assertTrue(avgTime < 1000000, "Average collection operation time should be under 1 millisecond");
        assertTrue(maxTime < 10000000, "Max collection operation time should be under 10 milliseconds");
    }

    @Test
    @DisplayName("Test Concurrent Processing Performance")
    void testConcurrentProcessingPerformance() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(10);
        List<CompletableFuture<Long>> futures = new ArrayList<>();
        
        long startTime = System.currentTimeMillis();
        
        // Submit concurrent tasks
        for (int i = 0; i < 50; i++) {
            CompletableFuture<Long> future = CompletableFuture.supplyAsync(() -> {
                long taskStart = System.nanoTime();
                
                // Simulate CPU-intensive task
                int sum = IntStream.range(0, 1000)
                        .map(n -> n * n)
                        .sum();
                
                assertTrue(sum > 0);
                
                return System.nanoTime() - taskStart;
            }, executor);
            
            futures.add(future);
        }
        
        // Wait for all tasks to complete
        List<Long> taskTimes = new ArrayList<>();
        for (CompletableFuture<Long> future : futures) {
            taskTimes.add(future.get(5, TimeUnit.SECONDS));
        }
        
        long totalTime = System.currentTimeMillis() - startTime;
        
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));
        
        double avgTaskTime = taskTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
        double throughput = (futures.size() * 1000.0) / totalTime;
        
        System.out.println("Concurrent Processing Performance:");
        System.out.println("Tasks: " + futures.size());
        System.out.println("Total time: " + totalTime + "ms");
        System.out.println("Average task time: " + String.format("%.2f", avgTaskTime / 1000000) + "ms");
        System.out.println("Throughput: " + String.format("%.2f", throughput) + " tasks/second");
        
        // Performance assertions
        assertTrue(throughput >= 10, "Throughput should be at least 10 tasks per second");
        assertTrue(totalTime < 10000, "Total processing time should be under 10 seconds");
    }

    @Test
    @DisplayName("Test Memory Usage Patterns")
    void testMemoryUsagePatterns() {
        Runtime runtime = Runtime.getRuntime();
        
        // Force garbage collection
        System.gc();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
        
        // Create and process data to test memory patterns
        List<String> dataList = new ArrayList<>();
        for (int i = 0; i < MEDIUM_LOAD; i++) {
            dataList.add("TestData_" + i + "_" + System.nanoTime());
        }
        
        // Process the data
        List<String> processedData = dataList.stream()
                .filter(s -> s.contains("TestData"))
                .map(String::toUpperCase)
                .sorted()
                .toList();
        
        assertEquals(MEDIUM_LOAD, processedData.size());
        
        long peakMemory = runtime.totalMemory() - runtime.freeMemory();
        
        // Clear references
        dataList.clear();
        processedData = null;
        
        // Force garbage collection
        System.gc();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long finalMemory = runtime.totalMemory() - runtime.freeMemory();
        
        long memoryIncrease = peakMemory - initialMemory;
        long memoryRecovered = peakMemory - finalMemory;
        
        System.out.println("Memory Usage Patterns:");
        System.out.println("Initial memory: " + (initialMemory / 1024 / 1024) + " MB");
        System.out.println("Peak memory: " + (peakMemory / 1024 / 1024) + " MB");
        System.out.println("Final memory: " + (finalMemory / 1024 / 1024) + " MB");
        System.out.println("Memory increase: " + (memoryIncrease / 1024 / 1024) + " MB");
        System.out.println("Memory recovered: " + (memoryRecovered / 1024 / 1024) + " MB");
        
        // Memory assertions
        assertTrue(memoryIncrease < 100 * 1024 * 1024, "Memory increase should be under 100MB");
        assertTrue(memoryRecovered > memoryIncrease * 0.5, "At least 50% of memory should be recoverable");
    }

    @Test
    @DisplayName("Test Algorithm Performance")
    void testAlgorithmPerformance() {
        List<Long> sortingTimes = new ArrayList<>();
        List<Long> searchTimes = new ArrayList<>();
        
        for (int i = 0; i < 10; i++) {
            // Generate test data
            List<Integer> data = IntStream.range(0, MEDIUM_LOAD)
                    .map(n -> (int) (Math.random() * MEDIUM_LOAD))
                    .boxed()
                    .toList();
            
            // Test sorting performance
            long sortStart = System.nanoTime();
            List<Integer> sorted = data.stream().sorted().toList();
            long sortEnd = System.nanoTime();
            sortingTimes.add(sortEnd - sortStart);
            
            // Test search performance
            int searchTarget = sorted.get(sorted.size() / 2);
            long searchStart = System.nanoTime();
            boolean found = sorted.contains(searchTarget);
            long searchEnd = System.nanoTime();
            searchTimes.add(searchEnd - searchStart);
            
            assertTrue(found);
            assertEquals(MEDIUM_LOAD, sorted.size());
        }
        
        double avgSortTime = sortingTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
        double avgSearchTime = searchTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
        
        System.out.println("Algorithm Performance:");
        System.out.println("Data size: " + MEDIUM_LOAD);
        System.out.println("Average sort time: " + String.format("%.2f", avgSortTime / 1000000) + "ms");
        System.out.println("Average search time: " + String.format("%.2f", avgSearchTime / 1000) + " microseconds");
        
        // Performance assertions
        assertTrue(avgSortTime < 50000000, "Average sort time should be under 50ms");
        assertTrue(avgSearchTime < 100000, "Average search time should be under 100 microseconds");
    }
}