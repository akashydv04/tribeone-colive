package com.tribe.onecolive.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.controller.home.TenantDashboardResponse;
import com.tribe.onecolive.controller.home.DashboardService;
import com.tribe.onecolive.controller.home.DashboardController;
import com.tribe.onecolive.controller.rent.RentRepository;
import com.tribe.onecolive.controller.serviceRequest.ServiceRequestRepository;
import com.tribe.onecolive.repository.PostRepository;
import com.tribe.onecolive.controller.banking.BankingRepository;
import com.tribe.onecolive.repository.PasswordResetTokenRepository;
import com.tribe.onecolive.controller.property.PropertyRepository;
import com.tribe.onecolive.controller.property_owner.PropertyOwnerTransactionRepository;
import com.tribe.onecolive.repository.tenant.TenantComplaintRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DashboardController.class)
class DashboardControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DashboardService dashboardService;

    @MockBean
    private TenantComplaintRepository tenantComplaintRepository;

    @MockBean
    private ServiceRequestRepository serviceRequestRepository;

    @MockBean
    private TenantRepository tenantRepository;

    @MockBean
    private RentRepository rentRepository;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private PostRepository postRepository;
    
    @MockBean
    private BankingRepository bankingRepository;

    @MockBean
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @MockBean
    private JavaMailSender javaMailSender;

    @MockBean
    private PropertyRepository propertyRepository;

    @MockBean
    private PropertyOwnerTransactionRepository propertyOwnerTransactionRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGetTenantDashboard_Success() throws Exception {
        // Arrange
        Long tenantId = 1L;
        TenantDashboardResponse dashboardResponse = new TenantDashboardResponse();
        dashboardResponse.setRentPaid(true);
        dashboardResponse.setPendingRentAmount(0.0);
        dashboardResponse.setPaymentDueDate("2024-01-31");
        dashboardResponse.setPendingComplaintCount(2);
        dashboardResponse.setPendingRequestCount(3);

        when(dashboardService.getTenantDashboardResponse(tenantId)).thenReturn(dashboardResponse);

        // Act & Assert
        mockMvc.perform(get("/api/home/tenant/dashboard/{tenantId}", tenantId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.rentPaid").value(true))
                .andExpect(jsonPath("$.pendingRentAmount").value(0.0))
                .andExpect(jsonPath("$.paymentDueDate").value("2024-01-31"))
                .andExpect(jsonPath("$.pendingComplaintCount").value(2))
                .andExpect(jsonPath("$.pendingRequestCount").value(3));
    }

    @Test
    void testGetTenantDashboard_RentNotPaid() throws Exception {
        // Arrange
        Long tenantId = 2L;
        TenantDashboardResponse dashboardResponse = new TenantDashboardResponse();
        dashboardResponse.setRentPaid(false);
        dashboardResponse.setPendingRentAmount(15000.0);
        dashboardResponse.setPaymentDueDate("2024-02-05");
        dashboardResponse.setPendingComplaintCount(0);
        dashboardResponse.setPendingRequestCount(1);

        when(dashboardService.getTenantDashboardResponse(tenantId)).thenReturn(dashboardResponse);

        // Act & Assert
        mockMvc.perform(get("/api/home/tenant/dashboard/{tenantId}", tenantId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.rentPaid").value(false))
                .andExpect(jsonPath("$.pendingRentAmount").value(15000.0))
                .andExpect(jsonPath("$.paymentDueDate").value("2024-02-05"))
                .andExpect(jsonPath("$.pendingComplaintCount").value(0))
                .andExpect(jsonPath("$.pendingRequestCount").value(1));
    }

    @Test
    void testGetTenantDashboard_ServiceException() throws Exception {
        // Arrange
        Long tenantId = 3L;
        when(dashboardService.getTenantDashboardResponse(tenantId))
                .thenThrow(new RuntimeException("Service error"));

        // Act & Assert
        mockMvc.perform(get("/api/home/tenant/dashboard/{tenantId}", tenantId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGetTenantDashboard_InvalidTenantId() throws Exception {
        // Arrange
        Long invalidTenantId = -1L;
        when(dashboardService.getTenantDashboardResponse(invalidTenantId))
                .thenThrow(new IllegalArgumentException("Invalid tenant ID"));

        // Act & Assert
        mockMvc.perform(get("/api/home/tenant/dashboard/{tenantId}", invalidTenantId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetTenantDashboard_NullResponse() throws Exception {
        // Arrange
        Long tenantId = 4L;
        when(dashboardService.getTenantDashboardResponse(tenantId)).thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/api/home/tenant/dashboard/{tenantId}", tenantId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }
}