package com.tribe.onecolive.controller.home;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tribe.onecolive.controller.rent.Rent;
import com.tribe.onecolive.controller.rent.RentRepository;
import com.tribe.onecolive.controller.serviceRequest.ServiceRequestRepository;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.tenant.TenantComplaintRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private TenantComplaintRepository tenantComplaintRepository;

    @Mock
    private ServiceRequestRepository serviceRequestRepository;

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private RentRepository rentRepository;

    @InjectMocks
    private DashboardService dashboardService;

    private TenantDetails testTenant;
    private Rent testRent;

    @BeforeEach
    void setUp() {
        testTenant = new TenantDetails();
        testTenant.setId(1L);
        testTenant.setTenantName("John Doe");
        testTenant.setEmail("john@example.com");
        testTenant.setRoomRentAmount(1000.0);
        testTenant.setTotalPendingAmount(2000.0);
        testTenant.setIsRentPaid(false);

        testRent = new Rent();
        testRent.setId(1L);
        testRent.setTenant(testTenant);
        testRent.setAmount(1000.0);
        testRent.setRentAmount(1000.0);
        testRent.setDueDate("2024-01-05");
        testRent.setPaymentDate("2024-01-03");
        testRent.setIsPaid(true);
        testRent.setNotes("January 2024 rent");
        testRent.setPaymentId("PAY123");
        testRent.setOrderId("ORD123");
    }

    @Test
    void getTenantDashboardResponse_RentPaid() {
        when(tenantComplaintRepository.countByTenantIdAndComplaintStatus(1L, "Pending")).thenReturn(2L);
        when(serviceRequestRepository.countByTenantIdAndStatus(1L, "Pending")).thenReturn(1L);
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(rentRepository.findByTenantId(1L)).thenReturn(Arrays.asList(testRent));

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(Utils::getCurrentMonthAndYear).thenReturn("January 2024");

            TenantDashboardResponse result = dashboardService.getTenantDashboardResponse(1L);

            assertNotNull(result);
            assertEquals(2L, result.getPendingComplaintCount());
            assertEquals(1L, result.getPendingRequestCount());
            assertEquals(2000.0, result.getPendingRentAmount());
            assertTrue(result.getRentPaid());
            assertEquals("", result.getPaymentDueDate());

            verify(tenantComplaintRepository).countByTenantIdAndComplaintStatus(1L, "Pending");
            verify(serviceRequestRepository).countByTenantIdAndStatus(1L, "Pending");
            verify(tenantRepository).findById(1L);
            verify(rentRepository).findByTenantId(1L);
        }
    }

    @Test
    void getTenantDashboardResponse_RentNotPaid() {
        testRent.setIsPaid(false);
        testRent.setNotes("December 2023 rent"); // Different month

        when(tenantComplaintRepository.countByTenantIdAndComplaintStatus(1L, "Pending")).thenReturn(0L);
        when(serviceRequestRepository.countByTenantIdAndStatus(1L, "Pending")).thenReturn(0L);
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(rentRepository.findByTenantId(1L)).thenReturn(Arrays.asList(testRent));
        when(rentRepository.save(any(Rent.class))).thenReturn(testRent);
        when(tenantRepository.save(any(TenantDetails.class))).thenReturn(testTenant);

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(Utils::getCurrentMonthAndYear).thenReturn("January 2024");
            mockedUtils.when(Utils::getPaymentDueDate).thenReturn("2024-01-05");

            TenantDashboardResponse result = dashboardService.getTenantDashboardResponse(1L);

            assertNotNull(result);
            assertEquals(0L, result.getPendingComplaintCount());
            assertEquals(0L, result.getPendingRequestCount());
            assertEquals(3000.0, result.getPendingRentAmount()); // 2000 + 1000
            assertFalse(result.getRentPaid());
            assertNotNull(result.getPaymentDueDate());

            verify(rentRepository).save(any(Rent.class));
            verify(tenantRepository).save(any(TenantDetails.class));
        }
    }

    @Test
    void getTenantDashboardResponse_NoExistingRents() {
        when(tenantComplaintRepository.countByTenantIdAndComplaintStatus(1L, "Pending")).thenReturn(1L);
        when(serviceRequestRepository.countByTenantIdAndStatus(1L, "Pending")).thenReturn(2L);
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(rentRepository.findByTenantId(1L)).thenReturn(new ArrayList<>());
        when(rentRepository.save(any(Rent.class))).thenReturn(testRent);
        when(tenantRepository.save(any(TenantDetails.class))).thenReturn(testTenant);

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(Utils::getCurrentMonthAndYear).thenReturn("January 2024");
            mockedUtils.when(Utils::getPaymentDueDate).thenReturn("2024-01-05");

            TenantDashboardResponse result = dashboardService.getTenantDashboardResponse(1L);

            assertNotNull(result);
            assertEquals(1L, result.getPendingComplaintCount());
            assertEquals(2L, result.getPendingRequestCount());
            assertEquals(3000.0, result.getPendingRentAmount()); // 2000 + 1000
            assertFalse(result.getRentPaid());
            assertNotNull(result.getPaymentDueDate());

            verify(rentRepository).save(any(Rent.class));
            verify(tenantRepository).save(any(TenantDetails.class));
        }
    }

    @Test
    void getTenantDashboardResponse_EmptyRentList() {
        when(tenantComplaintRepository.countByTenantIdAndComplaintStatus(1L, "Pending")).thenReturn(0L);
        when(serviceRequestRepository.countByTenantIdAndStatus(1L, "Pending")).thenReturn(0L);
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(rentRepository.findByTenantId(1L)).thenReturn(null);
        when(rentRepository.save(any(Rent.class))).thenReturn(testRent);
        when(tenantRepository.save(any(TenantDetails.class))).thenReturn(testTenant);

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(Utils::getCurrentMonthAndYear).thenReturn("January 2024");
            mockedUtils.when(Utils::getPaymentDueDate).thenReturn("2024-01-05");

            TenantDashboardResponse result = dashboardService.getTenantDashboardResponse(1L);

            assertNotNull(result);
            assertEquals(0L, result.getPendingComplaintCount());
            assertEquals(0L, result.getPendingRequestCount());
            assertEquals(3000.0, result.getPendingRentAmount());
            assertFalse(result.getRentPaid());
            assertNotNull(result.getPaymentDueDate());

            verify(rentRepository).save(any(Rent.class));
            verify(tenantRepository).save(any(TenantDetails.class));
        }
    }

    @Test
    void getTenantDashboardResponse_CurrentMonthRentFound() {
        testRent.setNotes("January 2024 rent");
        testRent.setIsPaid(true);

        when(tenantComplaintRepository.countByTenantIdAndComplaintStatus(1L, "Pending")).thenReturn(3L);
        when(serviceRequestRepository.countByTenantIdAndStatus(1L, "Pending")).thenReturn(2L);
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(rentRepository.findByTenantId(1L)).thenReturn(Arrays.asList(testRent));

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(Utils::getCurrentMonthAndYear).thenReturn("January 2024");

            TenantDashboardResponse result = dashboardService.getTenantDashboardResponse(1L);

            assertNotNull(result);
            assertEquals(3L, result.getPendingComplaintCount());
            assertEquals(2L, result.getPendingRequestCount());
            assertEquals(2000.0, result.getPendingRentAmount());
            assertTrue(result.getRentPaid());
            assertEquals("", result.getPaymentDueDate());

            verify(tenantRepository).findById(1L);
            verify(rentRepository).findByTenantId(1L);
            verify(rentRepository, never()).save(any(Rent.class));
        }
    }

    @Test
    void getTenantDashboardResponse_MultipleRentsWithCurrentMonth() {
        Rent rent1 = new Rent();
        rent1.setId(1L);
        rent1.setNotes("December 2023 rent");
        rent1.setIsPaid(true);

        Rent rent2 = new Rent();
        rent2.setId(2L);
        rent2.setNotes("January 2024 rent");
        rent2.setIsPaid(false);

        when(tenantComplaintRepository.countByTenantIdAndComplaintStatus(1L, "Pending")).thenReturn(1L);
        when(serviceRequestRepository.countByTenantIdAndStatus(1L, "Pending")).thenReturn(1L);
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(rentRepository.findByTenantId(1L)).thenReturn(Arrays.asList(rent1, rent2));

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(Utils::getCurrentMonthAndYear).thenReturn("January 2024");

            TenantDashboardResponse result = dashboardService.getTenantDashboardResponse(1L);

            assertNotNull(result);
            assertEquals(1L, result.getPendingComplaintCount());
            assertEquals(1L, result.getPendingRequestCount());
            assertEquals(2000.0, result.getPendingRentAmount());
            assertFalse(result.getRentPaid());
            assertNotNull(result.getPaymentDueDate());

            verify(tenantRepository).findById(1L);
            verify(rentRepository).findByTenantId(1L);
            verify(rentRepository, never()).save(any(Rent.class));
        }
    }
}