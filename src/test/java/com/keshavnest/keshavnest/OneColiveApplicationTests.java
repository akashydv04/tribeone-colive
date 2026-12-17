package com.keshavnest.keshavnest;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = OneColiveApplication.class)
@ActiveProfiles("test")
class OneColiveApplicationTests {

  @Test
  void contextLoads() {
    // Test to check if Spring context loads without errors
  }
}
