package com.tribe.onecolive.controller.serviceRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tribe.onecolive.exception.MaxLimitException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;

@ExtendWith(MockitoExtension.class)
class ServiceRequestServiceTest {

    @Mock
    private ServiceRequestRepository serviceRequestRepository;

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ServiceRequestService serviceRequestService;

    private User testUser;
    private TenantDetails testTenant;
    private ServiceRequest testServiceRequest;
    private UpdateServiceRequest updateServiceRequest;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setMobileNumber("1234567890");

        testTenant = new TenantDetails();
        testTenant.setId(1L);
        testTenant.setEmail("test@example.com");
        testTenant.setMobileNumber("1234567890");
        testTenant.setUserId(1L);

        testServiceRequest = new ServiceRequest();
        testServiceRequest.setId(1L);
        testServiceRequest.setTenant(testTenant);
        testServiceRequest.setRequestType("Plumbing");
        testServiceRequest.setDescription("Leaky faucet in bathroom");
        testServiceRequest.setStatus("Pending");
        testServiceRequest.setPropertyOwnerId(1L);

        updateServiceRequest = new UpdateServiceRequest();
        updateServiceRequest.setId(1L);
        updateServiceRequest.setRequestType("Plumbing");
        updateServiceRequest.setDescription("Fixed leaky faucet");
        updateServiceRequest.setStatus("Completed");
    }

    @Test
    void raiseServiceRequest_Success() {
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(serviceRequestRepository.findAllByTenantId(1L)).thenReturn(Arrays.asList());
        when(serviceRequestRepository.save(any(ServiceRequest.class))).thenReturn(testServiceRequest);

        ServiceRequest result = serviceRequestService.raiseServiceRequest(1L, "Plumbing", "Leaky faucet in bathroom");

        assertNotNull(result);
        assertEquals("Plumbing", result.getRequestType());
        assertEquals("Leaky faucet in bathroom", result.getDescription());
        assertEquals("Pending", result.getStatus());
        assertEquals(testTenant, result.getTenant());
        verify(serviceRequestRepository).save(any(ServiceRequest.class));
    }

    @Test
    void raiseServiceRequest_TenantNotFound() {
        when(tenantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            serviceRequestService.raiseServiceRequest(1L, "Plumbing", "Leaky faucet in bathroom");
        });

        verify(serviceRequestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void raiseServiceRequest_DuplicatePendingRequest() {
        ServiceRequest existingRequest = new ServiceRequest();
        existingRequest.setTenant(testTenant);
        existingRequest.setRequestType("Plumbing");
        existingRequest.setStatus("Pending");

        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(serviceRequestRepository.findAllByTenantId(1L)).thenReturn(Arrays.asList(existingRequest));

        assertThrows(MaxLimitException.class, () -> {
            serviceRequestService.raiseServiceRequest(1L, "Plumbing", "Another plumbing issue");
        });

        verify(serviceRequestRepository, never()).save(any(ServiceRequest.class));
    }

    @Test
    void raiseServiceRequest_DifferentRequestType_Success() {
        ServiceRequest existingRequest = new ServiceRequest();
        existingRequest.setTenant(testTenant);
        existingRequest.setRequestType("Electrical");
        existingRequest.setStatus("Pending");

        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(serviceRequestRepository.findAllByTenantId(1L)).thenReturn(Arrays.asList(existingRequest));
        when(serviceRequestRepository.save(any(ServiceRequest.class))).thenReturn(testServiceRequest);

        ServiceRequest result = serviceRequestService.raiseServiceRequest(1L, "Plumbing", "Leaky faucet in bathroom");

        assertNotNull(result);
        assertEquals("Plumbing", result.getRequestType());
        verify(serviceRequestRepository).save(any(ServiceRequest.class));
    }

    @Test
    void getServiceRequestsForTenant_Success() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);
            mockedUtils.when(() -> Utils.getTenantDetails(tenantRepository, testUser.getEmail(), testUser.getMobileNumber()))
                    .thenReturn(testTenant);

            List<ServiceRequest> serviceRequests = Arrays.asList(testServiceRequest);
            when(serviceRequestRepository.findAllByTenantId(1L)).thenReturn(serviceRequests);

            List<ServiceRequest> result = serviceRequestService.getServiceRequestsForTenant();

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(testServiceRequest.getRequestType(), result.get(0).getRequestType());
            verify(serviceRequestRepository).findAllByTenantId(1L);
        }
    }

    @Test
    void getServiceRequestsByTenantId_Success() {
        List<ServiceRequest> serviceRequests = Arrays.asList(testServiceRequest);
        when(serviceRequestRepository.findAllByTenantId(1L)).thenReturn(serviceRequests);

        List<ServiceRequest> result = serviceRequestService.getServiceRequestsByTenantId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(testServiceRequest.getRequestType(), result.get(0).getRequestType());
        verify(serviceRequestRepository).findAllByTenantId(1L);
    }

    @Test
    void getServiceRequestsForOwner_Success() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);

            List<ServiceRequest> serviceRequests = Arrays.asList(testServiceRequest);
            when(serviceRequestRepository.findAllByPropertyOwnerId(1L)).thenReturn(serviceRequests);

            List<ServiceRequest> result = serviceRequestService.getServiceRequestsForOwner();

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(testServiceRequest.getRequestType(), result.get(0).getRequestType());
            verify(serviceRequestRepository).findAllByPropertyOwnerId(1L);
        }
    }

    @Test
    void updaServiceRequest_Success() {
        ServiceRequest existingRequest = new ServiceRequest();
        existingRequest.setId(1L);
        existingRequest.setRequestType("Plumbing");
        existingRequest.setDescription("Leaky faucet in bathroom");
        existingRequest.setStatus("Pending");
        existingRequest.setCreatedDate("2023-01-01");

        ServiceRequest updatedRequest = new ServiceRequest();
        updatedRequest.setId(1L);
        updatedRequest.setRequestType("Plumbing");
        updatedRequest.setDescription("Fixed leaky faucet");
        updatedRequest.setStatus("Completed");
        updatedRequest.setCreatedDate("2023-01-01");

        when(serviceRequestRepository.getReferenceById(1L)).thenReturn(existingRequest);
        when(serviceRequestRepository.save(any(ServiceRequest.class))).thenReturn(updatedRequest);

        ServiceRequest result = serviceRequestService.updaServiceRequest(updateServiceRequest);

        assertNotNull(result);
        assertEquals("Completed", result.getStatus());
        assertEquals("Fixed leaky faucet", result.getDescription());
        verify(serviceRequestRepository).save(any(ServiceRequest.class));
    }

    @Test
    void getServiceRequestsForTenant_EmptyList() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);
            mockedUtils.when(() -> Utils.getTenantDetails(tenantRepository, testUser.getEmail(), testUser.getMobileNumber()))
                    .thenReturn(testTenant);

            when(serviceRequestRepository.findAllByTenantId(1L)).thenReturn(Arrays.asList());

            List<ServiceRequest> result = serviceRequestService.getServiceRequestsForTenant();

            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(serviceRequestRepository).findAllByTenantId(1L);
        }
    }

    @Test
    void getServiceRequestsForOwner_EmptyList() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);

            when(serviceRequestRepository.findAllByPropertyOwnerId(1L)).thenReturn(Arrays.asList());

            List<ServiceRequest> result = serviceRequestService.getServiceRequestsForOwner();

            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(serviceRequestRepository).findAllByPropertyOwnerId(1L);
        }
    }

    @Test
    void raiseServiceRequest_CompletedRequestExists_Success() {
        ServiceRequest completedRequest = new ServiceRequest();
        completedRequest.setTenant(testTenant);
        completedRequest.setRequestType("Plumbing");
        completedRequest.setStatus("Completed");

        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(serviceRequestRepository.findAllByTenantId(1L)).thenReturn(Arrays.asList(completedRequest));
        when(serviceRequestRepository.save(any(ServiceRequest.class))).thenReturn(testServiceRequest);

        ServiceRequest result = serviceRequestService.raiseServiceRequest(1L, "Plumbing", "New plumbing issue");

        assertNotNull(result);
        assertEquals("Plumbing", result.getRequestType());
        verify(serviceRequestRepository).save(any(ServiceRequest.class));
    }
}