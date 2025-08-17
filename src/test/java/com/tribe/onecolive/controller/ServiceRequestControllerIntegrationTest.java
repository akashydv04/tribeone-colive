package com.tribe.onecolive.controller;

import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.controller.serviceRequest.ServiceRequest;
import com.tribe.onecolive.controller.serviceRequest.ServiceRequestDTO;
import com.tribe.onecolive.controller.serviceRequest.ServiceRequestRepository;
import com.tribe.onecolive.controller.serviceRequest.UpdateServiceRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
public class ServiceRequestControllerIntegrationTest extends BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    
    private MockMvc mockMvc;

    @Autowired
    private ServiceRequestRepository serviceRequestRepository;
    
    @Autowired
    private TenantRepository tenantRepository;
    
    @BeforeEach
    public void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    public void testRaiseServiceRequest_Success() throws Exception {
        // Create test tenant
        TenantDetails tenant = new TenantDetails();
        tenant.setTenantName("Test Tenant");
        tenant.setEmail("tenant@test.com");
        tenant.setMobileNumber("1234567890");
        tenant.setUserId(1L);
        tenant = tenantRepository.save(tenant);

        ServiceRequestDTO request = new ServiceRequestDTO();
        request.setTenantId(tenant.getId());
        request.setRequestType("Plumbing");
        request.setDescription("Leaky faucet in bathroom");

        mockMvc.perform(post("/api/serviceRequest")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.requestType").value("Plumbing"))
                .andExpect(jsonPath("$.description").value("Leaky faucet in bathroom"))
                .andExpect(jsonPath("$.status").value("Pending"));
    }

    @Test
    public void testRaiseServiceRequest_TenantNotFound() throws Exception {
        ServiceRequestDTO request = new ServiceRequestDTO();
        request.setTenantId(999L); // Non-existent tenant
        request.setRequestType("Plumbing");
        request.setDescription("Test description");

        mockMvc.perform(post("/api/serviceRequest")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(request)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void testGetServiceRequestsByTenantId_Success() throws Exception {
        // Create test tenant
        TenantDetails tenant = new TenantDetails();
        tenant.setTenantName("Test Tenant");
        tenant.setEmail("tenant@test.com");
        tenant.setMobileNumber("1234567890");
        tenant.setUserId(1L);
        tenant = tenantRepository.save(tenant);

        // Create test service request
        ServiceRequest serviceRequest = new ServiceRequest();
        serviceRequest.setTenant(tenant);
        serviceRequest.setRequestType("Electrical");
        serviceRequest.setDescription("Power outage in room");
        serviceRequest.setStatus("Pending");
        serviceRequest.setCreatedDate("2024-01-01");
        serviceRequest.setUpdatedDate("2024-01-01");
        serviceRequest.setPropertyOwnerId(1L);
        serviceRequestRepository.save(serviceRequest);

        mockMvc.perform(get("/api/serviceRequest/" + tenant.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].requestType").value("Electrical"))
                .andExpect(jsonPath("$[0].description").value("Power outage in room"));
    }

    @Test
    public void testGetServiceRequestsByTenantId_EmptyList() throws Exception {
        mockMvc.perform(get("/api/serviceRequest/999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    public void testUpdateServiceRequest_Success() throws Exception {
        // Create test tenant
        TenantDetails tenant = new TenantDetails();
        tenant.setTenantName("Test Tenant");
        tenant.setEmail("tenant@test.com");
        tenant.setMobileNumber("1234567890");
        tenant.setUserId(1L);
        tenant = tenantRepository.save(tenant);

        // Create test service request
        ServiceRequest serviceRequest = new ServiceRequest();
        serviceRequest.setTenant(tenant);
        serviceRequest.setRequestType("Plumbing");
        serviceRequest.setDescription("Original description");
        serviceRequest.setStatus("Pending");
        serviceRequest.setCreatedDate("2024-01-01");
        serviceRequest.setUpdatedDate("2024-01-01");
        serviceRequest.setPropertyOwnerId(1L);
        serviceRequest = serviceRequestRepository.save(serviceRequest);

        UpdateServiceRequest updateRequest = new UpdateServiceRequest();
        updateRequest.setId(serviceRequest.getId());
        updateRequest.setRequestType("Plumbing");
        updateRequest.setDescription("Updated description");
        updateRequest.setStatus("Completed");

        mockMvc.perform(post("/api/serviceRequest/updateServiceRequest")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value("Updated description"))
                .andExpect(jsonPath("$.status").value("Completed"));
    }

    @Test
    public void testUpdateServiceRequest_ServiceRequestNotFound() throws Exception {
        UpdateServiceRequest updateRequest = new UpdateServiceRequest();
        updateRequest.setId(999L); // Non-existent service request
        updateRequest.setRequestType("Plumbing");
        updateRequest.setDescription("Updated description");
        updateRequest.setStatus("Completed");

        mockMvc.perform(post("/api/serviceRequest/updateServiceRequest")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(updateRequest)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    public void testGetServiceRequestsByTenant_RequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/serviceRequest/getServiceRequestsByTenant"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testGetServiceRequestsByOwner_RequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/serviceRequest/getServiceRequestsByOwner"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testGetServiceRequestsByTenant_WithAuthentication() throws Exception {
        mockMvc.perform(get("/api/serviceRequest/getServiceRequestsByTenant")
                .header("Authorization", getTenantAuthHeader()))
                .andExpect(status().isOk());
    }

    @Test
    public void testGetServiceRequestsByOwner_WithAuthentication() throws Exception {
        mockMvc.perform(get("/api/serviceRequest/getServiceRequestsByOwner")
                .header("Authorization", getOwnerAuthHeader()))
                .andExpect(status().isOk());
    }
}