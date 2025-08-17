package com.tribe.onecolive.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.controller.tenant.TenantController;
import com.tribe.onecolive.model.CommonRequest;
import com.tribe.onecolive.model.tenant.request.AddTenantRequest;
import com.tribe.onecolive.model.RegisterUserDto;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class TenantControllerIntegrationTest extends BaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TenantRepository tenantRepository;

    @Test
    public void testAddTenant_Success() throws Exception {
        // Setup test data
        AddTenantRequest request = new AddTenantRequest();
        request.setTenantName("John Doe");
        request.setEmail("john.doe@example.com");
        request.setMobileNumber("1234567890");
        request.setRoomId("Room-101");
        request.setRoomOccupancy("Single");
        request.setDateOfBirth("1990-01-01");
        request.setAddress("123 Main St");
        request.setJobAddress("456 Work St");
        request.setOccupation("Software Engineer");
        request.setGender("Male");
        request.setAddressProofType("Aadhar");

        mockMvc.perform(post("/api/tenant/add")
                .header("Authorization", getOwnerAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantName").value("John Doe"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));
    }

    @Test
    public void testAddTenant_DuplicateEmail() throws Exception {
        // Create existing tenant
        TenantDetails existingTenant = new TenantDetails();
        existingTenant.setTenantName("Existing Tenant");
        existingTenant.setEmail("existing@example.com");
        existingTenant.setMobileNumber("9876543210");
        tenantRepository.save(existingTenant);

        // Try to add tenant with same email
        AddTenantRequest request = new AddTenantRequest();
        request.setTenantName("New Tenant");
        request.setEmail("existing@example.com");
        request.setMobileNumber("1234567890");
        request.setRoomId("Room-102");
        request.setRoomOccupancy("Single");
        request.setDateOfBirth("1990-01-01");
        request.setAddress("123 Main St");
        request.setJobAddress("456 Work St");
        request.setOccupation("Software Engineer");
        request.setGender("Male");
        request.setAddressProofType("Aadhar");

        mockMvc.perform(post("/api/tenant/add")
                .header("Authorization", getOwnerAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetAvailableRooms_Success() throws Exception {
        CommonRequest request = new CommonRequest();
        request.setPropertyId("1");

        mockMvc.perform(post("/api/tenant/available-rooms")
                .header("Authorization", getOwnerAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    public void testGetPropertyList_Success() throws Exception {
        mockMvc.perform(get("/api/tenant/property-list")
                .header("Authorization", getOwnerAuthHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    public void testGetAllTenants_Success() throws Exception {
        mockMvc.perform(get("/api/tenant/all")
                .header("Authorization", getOwnerAuthHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    public void testGetTenantDetails_Success() throws Exception {
        // Create test tenant
        TenantDetails tenant = new TenantDetails();
        tenant.setTenantName("Test Tenant");
        tenant.setEmail("test@example.com");
        tenant.setMobileNumber("1234567890");
        TenantDetails savedTenant = tenantRepository.save(tenant);

        mockMvc.perform(get("/api/tenant/self")
                .header("Authorization", getTenantAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"tenantId\":\"" + savedTenant.getEmail() + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tenantName").value("Test Tenant"));
    }

    @Test
    public void testUnauthorizedAccess() throws Exception {
        AddTenantRequest request = new AddTenantRequest();
        request.setTenantName("John Doe");
        request.setEmail("john.doe@example.com");

        mockMvc.perform(post("/api/tenant/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testForbiddenAccess() throws Exception {
        AddTenantRequest request = new AddTenantRequest();
        request.setTenantName("John Doe");
        request.setEmail("john.doe@example.com");

        mockMvc.perform(post("/api/tenant/add")
                .header("Authorization", getTenantAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}