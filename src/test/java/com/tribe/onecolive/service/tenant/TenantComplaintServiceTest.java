package com.tribe.onecolive.service.tenant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tribe.onecolive.exception.MaxLimitException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.request.TenantRaiseComplaintFrontRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.tenant.response.TenantRaiseComplaintDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantComplaintRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;

@ExtendWith(MockitoExtension.class)
class TenantComplaintServiceTest {

    @Mock
    private TenantComplaintRepository tenantComplaintRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TenantRepository tenantRepository;

    @InjectMocks
    private TenantComplaintService tenantComplaintService;

    private User testUser;
    private TenantDetails testTenant;
    private TenantRaiseComplaintFrontRequest complaintRequest;
    private TenantRaiseComplaintDetails complaintDetails;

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

        complaintRequest = new TenantRaiseComplaintFrontRequest();
        complaintRequest.setComplaintTitle("Water Issue");
        complaintRequest.setComplaintDescription("No water supply in room");
        complaintRequest.setPropertyOwnerId(1L);

        complaintDetails = new TenantRaiseComplaintDetails();
        complaintDetails.setId(1L);
        complaintDetails.setComplaintTitle("Water Issue");
        complaintDetails.setComplaintDescription("No water supply in room");
        complaintDetails.setPropertyOwnerId(1L);
        complaintDetails.setTenantId(1L);
        complaintDetails.setComplaintStatus("Pending");
    }

    @Test
    void saveTenantComplaint_Success() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);
            mockedUtils.when(() -> Utils.getTenantDetails(tenantRepository, testUser.getEmail(), testUser.getMobileNumber()))
                    .thenReturn(testTenant);

            when(tenantComplaintRepository.findByPropertyOwnerId(12L)).thenReturn(Arrays.asList());
            when(tenantComplaintRepository.save(any(TenantRaiseComplaintDetails.class))).thenReturn(complaintDetails);

            TenantRaiseComplaintDetails result = tenantComplaintService.saveTenantComplaint(complaintRequest);

            assertNotNull(result);
            assertEquals(complaintDetails.getComplaintTitle(), result.getComplaintTitle());
            assertEquals(complaintDetails.getComplaintDescription(), result.getComplaintDescription());
            assertEquals("Pending", result.getComplaintStatus());
            verify(tenantComplaintRepository).save(any(TenantRaiseComplaintDetails.class));
        }
    }

    @Test
    void saveTenantComplaint_MaxLimitReached() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);
            mockedUtils.when(() -> Utils.getTenantDetails(tenantRepository, testUser.getEmail(), testUser.getMobileNumber()))
                    .thenReturn(testTenant);

            // Mock 3 existing complaints to trigger max limit
            TenantRaiseComplaintDetails complaint1 = new TenantRaiseComplaintDetails();
            TenantRaiseComplaintDetails complaint2 = new TenantRaiseComplaintDetails();
            TenantRaiseComplaintDetails complaint3 = new TenantRaiseComplaintDetails();
            when(tenantComplaintRepository.findByPropertyOwnerId(12L))
                    .thenReturn(Arrays.asList(complaint1, complaint2, complaint3));

            assertThrows(MaxLimitException.class, () -> {
                tenantComplaintService.saveTenantComplaint(complaintRequest);
            });

            verify(tenantComplaintRepository, never()).save(any(TenantRaiseComplaintDetails.class));
        }
    }

    @Test
    void getAllTenantComplaints_Success() {
        List<TenantRaiseComplaintDetails> complaintsList = Arrays.asList(complaintDetails);
        when(tenantComplaintRepository.findAll()).thenReturn(complaintsList);

        List<TenantRaiseComplaintDetails> result = tenantComplaintService.getAllTenantComplaints();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(complaintDetails.getComplaintTitle(), result.get(0).getComplaintTitle());
        verify(tenantComplaintRepository).findAll();
    }

    @Test
    void getComplaintListByTenantId_Success() {
        List<TenantRaiseComplaintDetails> complaintsList = Arrays.asList(complaintDetails);
        when(tenantComplaintRepository.findByTenantId(1L)).thenReturn(complaintsList);

        List<TenantRaiseComplaintDetails> result = tenantComplaintService.getComplaintListByTenantId(1L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(complaintDetails.getComplaintTitle(), result.get(0).getComplaintTitle());
        verify(tenantComplaintRepository).findByTenantId(1L);
    }

    @Test
    void getComplaintListByTenant_Success() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);
            mockedUtils.when(() -> Utils.getTenantDetails(tenantRepository, testUser.getEmail(), testUser.getMobileNumber()))
                    .thenReturn(testTenant);

            List<TenantRaiseComplaintDetails> complaintsList = Arrays.asList(complaintDetails);
            when(tenantComplaintRepository.findByTenantId(1L)).thenReturn(complaintsList);

            List<TenantRaiseComplaintDetails> result = tenantComplaintService.getComplaintListByTenant();

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(complaintDetails.getComplaintTitle(), result.get(0).getComplaintTitle());
            verify(tenantComplaintRepository).findByTenantId(1L);
        }
    }

    @Test
    void getComplaintListByOwner_Success() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);

            List<TenantRaiseComplaintDetails> complaintsList = Arrays.asList(complaintDetails);
            when(tenantComplaintRepository.findByPropertyOwnerId(1L)).thenReturn(complaintsList);

            List<TenantRaiseComplaintDetails> result = tenantComplaintService.getComplaintListByOwner();

            assertNotNull(result);
            assertEquals(1, result.size());
            assertEquals(complaintDetails.getComplaintTitle(), result.get(0).getComplaintTitle());
            verify(tenantComplaintRepository).findByPropertyOwnerId(1L);
        }
    }

    @Test
    void updateComplaint_Success() {
        TenantRaiseComplaintDetails updatedComplaint = new TenantRaiseComplaintDetails();
        updatedComplaint.setId(1L);
        updatedComplaint.setComplaintStatus("Resolved");
        updatedComplaint.setComplaintTitle("Water Issue");
        updatedComplaint.setComplaintDescription("No water supply in room");

        when(tenantComplaintRepository.save(updatedComplaint)).thenReturn(updatedComplaint);

        TenantRaiseComplaintDetails result = tenantComplaintService.updateComplaint(updatedComplaint);

        assertNotNull(result);
        assertEquals("Resolved", result.getComplaintStatus());
        assertEquals(updatedComplaint.getComplaintTitle(), result.getComplaintTitle());
        verify(tenantComplaintRepository).save(updatedComplaint);
    }

    @Test
    void getComplaintListByTenant_EmptyList() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);
            mockedUtils.when(() -> Utils.getTenantDetails(tenantRepository, testUser.getEmail(), testUser.getMobileNumber()))
                    .thenReturn(testTenant);

            when(tenantComplaintRepository.findByTenantId(1L)).thenReturn(Arrays.asList());

            List<TenantRaiseComplaintDetails> result = tenantComplaintService.getComplaintListByTenant();

            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(tenantComplaintRepository).findByTenantId(1L);
        }
    }

    @Test
    void getComplaintListByOwner_EmptyList() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);

            when(tenantComplaintRepository.findByPropertyOwnerId(1L)).thenReturn(Arrays.asList());

            List<TenantRaiseComplaintDetails> result = tenantComplaintService.getComplaintListByOwner();

            assertNotNull(result);
            assertTrue(result.isEmpty());
            verify(tenantComplaintRepository).findByPropertyOwnerId(1L);
        }
    }
}