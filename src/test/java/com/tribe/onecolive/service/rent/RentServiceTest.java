package com.tribe.onecolive.service.rent;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;
import java.time.YearMonth;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import com.tribe.onecolive.controller.property_owner.PropertyOwnerTransactionRepository;
import com.tribe.onecolive.controller.rent.Rent;
import com.tribe.onecolive.controller.rent.RentRepository;
import com.tribe.onecolive.controller.rent.RentRequestDTO;
import com.tribe.onecolive.exception.ResourceNotFoundException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.util.Utils;

@ExtendWith(MockitoExtension.class)
class RentServiceTest {

    @Mock
    private RentRepository rentRepository;

    @Mock
    private TenantRepository tenantRepository;

    @Mock
    private PropertyOwnerTransactionRepository transactionRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RentService rentService;

    private RentRequestDTO testRentRequest;
    private TenantDetails testTenant;
    private Rent testRent;
    private User testUser;

    @BeforeEach
    void setUp() {
        testTenant = new TenantDetails();
        testTenant.setId(1L);
        testTenant.setTenantName("John Doe");
        testTenant.setEmail("john@example.com");
        testTenant.setRoomRentAmount(1000.0);
        testTenant.setTotalPendingAmount(2000.0);
        testTenant.setIsRentPaid(false);

        testRentRequest = new RentRequestDTO();
        testRentRequest.setTenantId(1L);
        testRentRequest.setAmount(1000.0);
        testRentRequest.setDueDate("2024-01-05");
        testRentRequest.setPaymentDate("2024-01-03");
        testRentRequest.setIsPaid(true);
        testRentRequest.setNotes("January 2024 rent");
        testRentRequest.setPaymentId("PAY123");
        testRentRequest.setOrderId("ORD123");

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

        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("owner@example.com");
        testUser.setLoggedInRole("property_owner");
    }

    @Test
    void addRent_Success() {
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(rentRepository.findByTenantId(1L)).thenReturn(new ArrayList<>());
        when(rentRepository.save(any(Rent.class))).thenReturn(testRent);
        when(tenantRepository.save(any(TenantDetails.class))).thenReturn(testTenant);

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);

            Rent result = rentService.addRent(testRentRequest);

            assertNotNull(result);
            assertEquals(testRent.getId(), result.getId());
            assertEquals(testRent.getAmount(), result.getAmount());
            verify(tenantRepository).findById(1L);
            verify(rentRepository).save(any(Rent.class));
            verify(tenantRepository).save(any(TenantDetails.class));
        }
    }

    @Test
    void addRent_TenantNotFound() {
        when(tenantRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            rentService.addRent(testRentRequest);
        });

        verify(tenantRepository).findById(1L);
        verify(rentRepository, never()).save(any(Rent.class));
    }

    @Test
    void addRent_ExistingRentUpdate() {
        Rent existingRent = new Rent();
        existingRent.setId(2L);
        existingRent.setNotes("January 2024 rent");
        existingRent.setIsPaid(false);

        List<Rent> existingRents = Arrays.asList(existingRent);

        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(rentRepository.findByTenantId(1L)).thenReturn(existingRents);
        when(rentRepository.save(any(Rent.class))).thenReturn(testRent);
        when(tenantRepository.save(any(TenantDetails.class))).thenReturn(testTenant);

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);

            Rent result = rentService.addRent(testRentRequest);

            assertNotNull(result);
            verify(tenantRepository).findById(1L);
            verify(rentRepository).findByTenantId(1L);
            verify(rentRepository).save(any(Rent.class));
        }
    }

    @Test
    void updateRent_Success() {
        Rent updatedRent = new Rent();
        updatedRent.setAmount(1200.0);
        updatedRent.setDueDate("2024-02-05");
        updatedRent.setPaymentDate("2024-02-03");
        updatedRent.setIsPaid(true);
        updatedRent.setNotes("February 2024 rent");
        updatedRent.setPaymentId("PAY456");
        updatedRent.setOrderId("ORD456");

        when(rentRepository.findById(1L)).thenReturn(Optional.of(testRent));
        when(rentRepository.save(any(Rent.class))).thenReturn(testRent);

        Rent result = rentService.updateRent(1L, updatedRent);

        assertNotNull(result);
        verify(rentRepository).findById(1L);
        verify(rentRepository).save(any(Rent.class));
    }

    @Test
    void updateRent_RentNotFound() {
        when(rentRepository.findById(1L)).thenReturn(Optional.empty());

        Rent updatedRent = new Rent();
        updatedRent.setAmount(1200.0);

        assertThrows(IllegalArgumentException.class, () -> {
            rentService.updateRent(1L, updatedRent);
        });

        verify(rentRepository).findById(1L);
        verify(rentRepository, never()).save(any(Rent.class));
    }

    @Test
    void deleteRent_Success() {
        doNothing().when(rentRepository).deleteById(1L);

        rentService.deleteRent(1L);

        verify(rentRepository).deleteById(1L);
    }

    @Test
    void getRentByTenant_Success() {
        testUser.setLoggedInRole("tenant");
        
        List<Rent> existingRents = Arrays.asList(testRent);
        
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(rentRepository.findByTenantId(1L)).thenReturn(existingRents);
        when(userRepository.findByEmail(testTenant.getEmail())).thenReturn(Optional.of(testUser));
        when(rentRepository.save(any(Rent.class))).thenReturn(testRent);

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);

            // Mock the dateOfOnboarding method
            testUser = spy(testUser);
            when(testUser.dateOfOnboarding()).thenReturn("2024-01-01");
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);

            List<Rent> result = rentService.getRentByTenant(1L);

            assertNotNull(result);
            assertFalse(result.isEmpty());
            verify(tenantRepository).findById(1L);
            verify(rentRepository).findByTenantId(1L);
        }
    }

    @Test
    void getRentByTenant_UserNotAuthenticated() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(null);

            List<Rent> result = rentService.getRentByTenant(1L);

            assertNull(result);
            verify(tenantRepository, never()).findById(anyLong());
        }
    }

    @Test
    void getRentByTenant_TenantNotFound() {
        when(tenantRepository.findById(1L)).thenReturn(Optional.empty());
        when(rentRepository.findByTenantId(1L)).thenReturn(new ArrayList<>());

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);

            assertThrows(ResourceNotFoundException.class, () -> {
                rentService.getRentByTenant(1L);
            });

            verify(tenantRepository).findById(1L);
        }
    }

    @Test
    void getRentByTenant_PropertyOwnerRole() {
        testUser.setLoggedInRole("property_owner");
        User tenantUser = new User();
        tenantUser.setId(2L);
        tenantUser.setEmail(testTenant.getEmail());
        
        when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));
        when(rentRepository.findByTenantId(1L)).thenReturn(new ArrayList<>());
        when(userRepository.findByEmail(testTenant.getEmail())).thenReturn(Optional.of(tenantUser));
        when(rentRepository.save(any(Rent.class))).thenReturn(testRent);

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
                    .thenReturn(testUser);

            // Mock the dateOfOnboarding method for tenant user
            tenantUser = spy(tenantUser);
            when(tenantUser.dateOfOnboarding()).thenReturn("2024-01-01");
            when(userRepository.findByEmail(testTenant.getEmail())).thenReturn(Optional.of(tenantUser));

            List<Rent> result = rentService.getRentByTenant(1L);

            assertNotNull(result);
            verify(tenantRepository).findById(1L);
            verify(userRepository).findByEmail(testTenant.getEmail());
        }
    }
}