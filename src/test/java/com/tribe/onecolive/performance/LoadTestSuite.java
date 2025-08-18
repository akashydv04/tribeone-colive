package com.tribe.onecolive.performance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.config.TestConfig;
import com.tribe.onecolive.model.LoginUserDto;
import com.tribe.onecolive.model.RegisterUserDto;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.util.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Load testing suite for critical API endpoints
 * Tests concurrent user scenarios and performance under load
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestConfig.class)
@Transactional
public class LoadTestSuite extends BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;
    private String authToken;

    @BeforeEach
    @Override
    protected void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        objectMapper = new ObjectMapper();
        
        // Get admin token from BaseTest
        authToken = getAdminAuthHeader().replace("Bearer ", "");
    }

    @Test
    void testConcurrentPropertyRetrieval() throws InterruptedException {
        int numberOfThreads = 20;
        int requestsPerThread = 15;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads * requestsPerThread);
        List<Future<Long>> futures = new ArrayList<>();

        long startTime = System.currentTimeMillis();

        for (int i = 0; i < numberOfThreads; i++) {
            for (int j = 0; j < requestsPerThread; j++) {
                Future<Long> future = executor.submit(() -> {
                    try {
                        long requestStart = System.currentTimeMillis();
                        
                        mockMvc.perform(get("/api/properties")
                                .header("Authorization", "Bearer " + authToken)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk());
                        
                        long requestEnd = System.currentTimeMillis();
                        return requestEnd - requestStart;
                    } catch (Exception e) {
                        return -1L;
                    } finally {
                        latch.countDown();
                    }
                });
                
                futures.add(future);
            }
        }

        latch.await(45, TimeUnit.SECONDS);
        executor.shutdown();
        
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        
        // Analyze results
        List<Long> responseTimes = new ArrayList<>();
        int successCount = 0;
        
        for (Future<Long> future : futures) {
            try {
                Long responseTime = future.get(1, TimeUnit.SECONDS);
                if (responseTime > 0) {
                    responseTimes.add(responseTime);
                    successCount++;
                }
            } catch (Exception e) {
                // Request failed or timed out
            }
        }
        
        if (!responseTimes.isEmpty()) {
            double avgResponseTime = responseTimes.stream().mapToLong(Long::longValue).average().orElse(0.0);
            long maxResponseTime = responseTimes.stream().mapToLong(Long::longValue).max().orElse(0L);
            
            System.out.println("Concurrent Property Retrieval Test Results:");
            System.out.println("Total requests: " + (numberOfThreads * requestsPerThread));
            System.out.println("Successful requests: " + successCount);
            System.out.println("Success rate: " + (successCount * 100.0 / (numberOfThreads * requestsPerThread)) + "%");
            System.out.println("Average response time: " + avgResponseTime + "ms");
            System.out.println("Max response time: " + maxResponseTime + "ms");
            System.out.println("Throughput: " + (successCount * 1000.0 / totalTime) + " requests/second");
            
            // Performance assertions
            assertTrue(successCount >= (numberOfThreads * requestsPerThread * 0.95), 
                    "Less than 95% of property retrieval requests succeeded");
            assertTrue(avgResponseTime < 500, "Average response time exceeded 500ms for read operations");
        }
    }

    @Test
    void testMemoryUsageUnderLoad() throws InterruptedException {
        Runtime runtime = Runtime.getRuntime();
        long initialMemory = runtime.totalMemory() - runtime.freeMemory();
        
        int numberOfThreads = 10;
        int requestsPerThread = 20;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch latch = new CountDownLatch(numberOfThreads * requestsPerThread);

        for (int i = 0; i < numberOfThreads; i++) {
            for (int j = 0; j < requestsPerThread; j++) {
                executor.submit(() -> {
                    try {
                        // Simulate various API calls
                        mockMvc.perform(get("/api/properties")
                                .header("Authorization", "Bearer " + authToken));
                        
                        mockMvc.perform(get("/api/users")
                                .header("Authorization", "Bearer " + authToken));
                        
                        mockMvc.perform(get("/api/roles")
                                .header("Authorization", "Bearer " + authToken));
                        
                    } catch (Exception e) {
                        // Ignore individual failures for memory test
                    } finally {
                        latch.countDown();
                    }
                });
            }
        }

        latch.await(60, TimeUnit.SECONDS);
        executor.shutdown();
        
        // Force garbage collection and measure memory
        System.gc();
        Thread.sleep(1000); // Allow GC to complete
        
        long finalMemory = runtime.totalMemory() - runtime.freeMemory();
        long memoryIncrease = finalMemory - initialMemory;
        
        System.out.println("Memory Usage Test Results:");
        System.out.println("Initial memory: " + (initialMemory / 1024 / 1024) + " MB");
        System.out.println("Final memory: " + (finalMemory / 1024 / 1024) + " MB");
        System.out.println("Memory increase: " + (memoryIncrease / 1024 / 1024) + " MB");
        
        // Assert memory increase is reasonable (less than 100MB for this load)
        assertTrue(memoryIncrease < 100 * 1024 * 1024, 
                "Memory usage increased by more than 100MB during load test");
    }
}