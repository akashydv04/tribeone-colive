package com.tribe.onecolive.controller;

import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.controller.rent.Rent;
import com.tribe.onecolive.controller.rent.RentRequestDTO;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.controller.rent.RentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class RentControllerIntegrationTest extends BaseTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RentRepository rentRepository;
    
    @Autowired
    private TenantRepository tenantRepository;
    


    @Test
    public void testAddRent_Success() throws Exception {
        // Create test tenant
        TenantDetails tenant = new TenantDetails();
        tenant.setTenantName("Test Tenant");
        tenant.setEmail("tenant@test.com");
        tenant.setMobileNumber("1234567890");
        tenant.setUserId(1L);
        tenant.setTotalPendingAmount(0.0); // Initialize to avoid null pointer
        tenant.setRoomRentAmount(1500.0); // Set room rent amount
        tenant = tenantRepository.save(tenant);

        RentRequestDTO request = new RentRequestDTO();
        request.setTenantId(tenant.getId());
        request.setAmount(1500.0);
        request.setDueDate("2024-02-01");
        request.setPaymentDate("2024-01-30");
        request.setIsPaid(false);
        request.setNotes("Monthly rent for February");

        try {
            mockMvc.perform(post("/api/rent")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", getAdminAuthHeader())
                    .content(toJson(request)))
                    .andDo(print())
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.amount").value(1500.0))
                    .andExpect(jsonPath("$.dueDate").value("2024-02-01"))
                    .andExpect(jsonPath("$.isPaid").value(false));
        } catch (AssertionError e) {
            System.out.println("Test failed with assertion error: " + e.getMessage());
            throw e;
        }
    }

    @Test
    public void testAddRent_TenantNotFound() throws Exception {
        RentRequestDTO request = new RentRequestDTO();
        request.setTenantId(999L); // Non-existent tenant
        request.setAmount(1500.0);
        request.setDueDate("2024-02-01");
        request.setIsPaid(false);
        request.setNotes("Monthly rent for February");

        mockMvc.perform(post("/api/rent")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", getAdminAuthHeader())
                .content(toJson(request)))
                .andDo(print())
                .andExpect(status().isNotFound());
    }


    @Test
    public void testUpdateRent_Success() throws Exception {
        // Create test tenant
        TenantDetails tenant = new TenantDetails();
        tenant.setTenantName("Test Tenant");
        tenant.setEmail("tenant@test.com");
        tenant.setMobileNumber("1234567890");
        tenant.setUserId(1L);
        tenant = tenantRepository.save(tenant);

        // Create test rent record
        Rent rent = new Rent();
        rent.setTenant(tenant);
        rent.setAmount(1200.0);
        rent.setDueDate("2024-01-01");
        rent.setIsPaid(false);
        rent.setNotes("Original notes");
        rent = rentRepository.save(rent);

        // Update rent record
        Rent updateRequest = new Rent();
        updateRequest.setTenant(tenant);
        updateRequest.setAmount(1300.0);
        updateRequest.setDueDate("2024-01-01");
        updateRequest.setIsPaid(true);
        updateRequest.setPaymentDate("2024-01-01");
        updateRequest.setNotes("Updated notes - payment received");

        mockMvc.perform(put("/api/rent/" + rent.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", getAdminAuthHeader())
                .content(toJson(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(1300.0))
                .andExpect(jsonPath("$.isPaid").value(true))
                .andExpect(jsonPath("$.notes").value("Updated notes - payment received"));
    }

    @Test
    public void testUpdateRent_RentNotFound() throws Exception {
        Rent updateRequest = new Rent();
        updateRequest.setAmount(1300.0);
        updateRequest.setIsPaid(true);

        mockMvc.perform(put("/api/rent/999")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", getAdminAuthHeader())
                .content(toJson(updateRequest)))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testDeleteRent_Success() throws Exception {
        // Create test tenant
        TenantDetails tenant = new TenantDetails();
        tenant.setTenantName("Test Tenant");
        tenant.setEmail("tenant@test.com");
        tenant.setMobileNumber("1234567890");
        tenant.setUserId(1L);
        tenant = tenantRepository.save(tenant);

        // Create test rent record
        Rent rent = new Rent();
        rent.setTenant(tenant);
        rent.setAmount(1200.0);
        rent.setDueDate("2024-01-01");
        rent.setIsPaid(false);
        rent = rentRepository.save(rent);

        mockMvc.perform(delete("/api/rent/" + rent.getId())
                .header("Authorization", getAdminAuthHeader()))
                .andExpect(status().isNoContent());
    }

    @Test
    public void testDeleteRent_RentNotFound() throws Exception {
        mockMvc.perform(delete("/api/rent/999")
                .header("Authorization", getAdminAuthHeader()))
                .andExpect(status().isNotFound());
    }

    @Test
    public void testAddRent_InvalidData() throws Exception {
        RentRequestDTO request = new RentRequestDTO();
        // Missing required fields
        request.setTenantId(null);
        request.setAmount(null);

        try {
            mockMvc.perform(post("/api/rent")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", getAdminAuthHeader())
                    .content(toJson(request)))
                    .andDo(print())
                    .andExpect(status().isBadRequest());
        } catch (AssertionError e) {
            System.out.println("Test failed with assertion error: " + e.getMessage());
            throw e;
        }
    }

    @Test
    public void testAddRent_NegativeAmount() throws Exception {
        // Create test tenant
        TenantDetails tenant = new TenantDetails();
        tenant.setTenantName("Test Tenant");
        tenant.setEmail("tenant@test.com");
        tenant.setMobileNumber("1234567890");
        tenant.setUserId(1L);
        tenant = tenantRepository.save(tenant);

        RentRequestDTO request = new RentRequestDTO();
        request.setTenantId(tenant.getId());
        request.setAmount(-100.0); // Negative amount
        request.setDueDate("2024-02-01");
        request.setIsPaid(false);

        mockMvc.perform(post("/api/rent")
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", getAdminAuthHeader())
                .content(toJson(request)))
                .andExpect(status().isBadRequest());
    }
}