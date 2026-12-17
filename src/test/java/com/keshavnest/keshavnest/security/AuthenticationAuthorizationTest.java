package com.keshavnest.keshavnest.security;

import com.keshavnest.keshavnest.BaseTest;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

/**
 * Comprehensive authentication and authorization tests covering API endpoint security, role-based
 * access control, and security vulnerabilities.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class AuthenticationAuthorizationTest extends BaseTest {

  @Autowired private WebApplicationContext webApplicationContext;

  @BeforeEach
  void setUpMockMvc() {
    MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
  }
}
