package com.tribe.onecolive.controller.tenant;

import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.CommonRequest;
import com.tribe.onecolive.model.RegisterUserDto;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.model.tenant.request.AddTenantRequest;
import com.tribe.onecolive.model.tenant.request.TenantDetailRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashSet;
import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests for TenantController.
 * Tests the complete flow from HTTP request to database operations.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TenantControllerIntegrationTest extends BaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TenantRepository tenantRepository;

    @Test
    void testAddTenant_Success() throws Exception {
        // Prepare test data
        RegisterUserDto userDto = new RegisterUserDto();
        userDto.setEmail("newtenant@test.com");
        userDto.setPassword("password123");
        userDto.setFullName("New Tenant");
        userDto.setMobileNumber("9876543210");
        Set<Role> roles = new HashSet<>();
        roles.add(Role.TENANT);
        userDto.setRoles(roles);

        AddTenantRequest request = new AddTenantRequest();
        request.setUser(userDto);
        request.setOccupation("Software Engineer");
        request.setIncome(75000.0);
        request.setEmergencyContactName("Emergency Contact");
        request.setEmergencyContactNumber("9876543211");
        request.setPropertyId(1L);
        request.setRoomNumber("101");
        request.setRentAmount(15000.0);

        // Execute request
        MvcResult result = mockMvc.perform(post("/api/tenant/addTenant")
                .header("Authorization", getAdminAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Verify response
        String responseContent = result.getResponse().getContentAsString();
        APIResponse<?> response = fromJson(responseContent, APIResponse.class);
        assertTrue(response.isSuccess());
        assertEquals("Tenant added successfully", response.getMessage());

        // Verify database state
        assertTrue(userRepository.findByEmail("newtenant@test.com").isPresent());
    }

    @Test
    void testAddTenant_DuplicateEmail_ShouldReturnBadRequest() throws Exception {
        // Prepare test data with existing email
        RegisterUserDto userDto = new RegisterUserDto();
        userDto.setEmail(TEST_TENANT_EMAIL); // Using existing email
        userDto.setPassword("password123");
        userDto.setFullName("Duplicate Tenant");
        userDto.setMobileNumber("9876543210");
        Set<Role> roles = new HashSet<>();
        roles.add(Role.TENANT);
        userDto.setRoles(roles);

        AddTenantRequest request = new AddTenantRequest();
        request.setUser(userDto);
        request.setOccupation("Software Engineer");
        request.setIncome(75000.0);
        request.setEmergencyContactName("Emergency Contact");
        request.setEmergencyContactNumber("9876543211");
        request.setPropertyId(1L);
        request.setRoomNumber("101");
        request.setRentAmount(15000.0);

        // Execute request
        MvcResult result = mockMvc.perform(post("/api/tenant/addTenant")
                .header("Authorization", getAdminAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
                .andExpect(status().isBadRequest())
                .andReturn();

        // Verify response
        String responseContent = result.getResponse().getContentAsString();
        APIResponse<?> response = fromJson(responseContent, APIResponse.class);
        assertFalse(response.isSuccess());
        assertTrue(response.getMessage().contains("already exists"));
    }

    @Test
    void testGetAvailableRooms_Success() throws Exception {
        // Prepare test data
        CommonRequest request = new CommonRequest();
        request.setPropertyId("1");

        // Execute request
        MvcResult result = mockMvc.perform(get("/api/tenant/getAvailableRooms")
                .header("Authorization", getTenantAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Verify response
        String responseContent = result.getResponse().getContentAsString();
        APIResponse<?> response = fromJson(responseContent, APIResponse.class);
        assertTrue(response.isSuccess());
        assertEquals("Available rooms fetched successfully", response.getMessage());
        assertNotNull(response.getData());
    }

    @Test
    void testGetPropertyList_Success() throws Exception {
        // Execute request
        MvcResult result = mockMvc.perform(get("/api/tenant/getPropertyList")
                .header("Authorization", getTenantAuthHeader())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Verify response
        String responseContent = result.getResponse().getContentAsString();
        APIResponse<?> response = fromJson(responseContent, APIResponse.class);
        assertTrue(response.isSuccess());
        assertNotNull(response.getData());
    }

    @Test
    void testGetAllTenants_Success() throws Exception {
        // Execute request
        MvcResult result = mockMvc.perform(get("/api/tenant")
                .header("Authorization", getAdminAuthHeader())
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Verify response structure
        String responseContent = result.getResponse().getContentAsString();
        assertNotNull(responseContent);
        assertTrue(responseContent.startsWith("["));
    }

    @Test
    void testGetTenantDetails_Success() throws Exception {
        // Prepare test data
        TenantDetailRequest request = new TenantDetailRequest();
        request.setTenantId(TEST_TENANT_EMAIL);

        // Execute request
        MvcResult result = mockMvc.perform(get("/api/tenant/self")
                .header("Authorization", getTenantAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andReturn();

        // Verify response
        String responseContent = result.getResponse().getContentAsString();
        TenantDetails tenantDetails = fromJson(responseContent, TenantDetails.class);
        assertNotNull(tenantDetails);
        assertEquals(TEST_TENANT_EMAIL, tenantDetails.getEmail());
    }

    @Test
    void testUnauthorizedAccess_ShouldReturnUnauthorized() throws Exception {
        // Execute request without authorization header
        mockMvc.perform(get("/api/tenant")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testInvalidToken_ShouldReturnUnauthorized() throws Exception {
        // Execute request with invalid token
        mockMvc.perform(get("/api/tenant")
                .header("Authorization", "Bearer invalid_token")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testInsufficientPermissions_ShouldReturnForbidden() throws Exception {
        // Try to access admin endpoint with tenant token
        RegisterUserDto userDto = new RegisterUserDto();
        userDto.setEmail("unauthorized@test.com");
        userDto.setPassword("password123");
        userDto.setFullName("Unauthorized User");
        userDto.setMobileNumber("9876543210");
        Set<Role> roles = new HashSet<>();
        roles.add(Role.TENANT);
        userDto.setRoles(roles);

        AddTenantRequest request = new AddTenantRequest();
        request.setUser(userDto);
        request.setOccupation("Software Engineer");
        request.setIncome(75000.0);
        request.setEmergencyContactName("Emergency Contact");
        request.setEmergencyContactNumber("9876543211");
        request.setPropertyId(1L);
        request.setRoomNumber("101");
        request.setRentAmount(15000.0);

        // Execute request with tenant token (should require admin)
        mockMvc.perform(post("/api/tenant/addTenant")
                .header("Authorization", getTenantAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
                .andExpect(status().isForbidden());
    }
}