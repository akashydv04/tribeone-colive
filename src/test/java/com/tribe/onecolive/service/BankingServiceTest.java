package com.tribe.onecolive.service;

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
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.banking.BankDetailsDB;
import com.tribe.onecolive.model.banking.AddBankRequest;
import com.tribe.onecolive.model.banking.BankDetailsResponse;
import com.tribe.onecolive.controller.banking.BankingRepository;
import com.tribe.onecolive.controller.banking.BankingService;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.util.Utils;

@SpringBootTest
@ActiveProfiles("test")
class BankingServiceTest extends BaseTest {

    @Mock
    private BankingRepository bankingRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BankingService bankingService;

    private BankDetailsDB testBankDetails;
    private AddBankRequest testAddBankRequest;
    private User testUser;

    @BeforeEach
    @Override
    protected void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@example.com");
        testUser.setName("Test User");

        testBankDetails = new BankDetailsDB();
        testBankDetails.setId(1L);
        testBankDetails.setAccountNumber("1234567890");
        testBankDetails.setIfscCode("HDFC0001234");
        testBankDetails.setBankName("HDFC Bank");
        testBankDetails.setOwnerUser(testUser);

        testAddBankRequest = new AddBankRequest();
        testAddBankRequest.setAccountNumber("1234567890");
        testAddBankRequest.setIfscCode("HDFC0001234");
        testAddBankRequest.setBankName("HDFC Bank");
    }

    @Test
    void addBankDetails_Success() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(bankingRepository.findByAccountNumber(testAddBankRequest.getAccountNumber())).thenReturn(null);
            when(bankingRepository.save(any(BankDetailsDB.class))).thenReturn(testBankDetails);

            BankDetailsResponse result = bankingService.addBankDetails(testAddBankRequest);

            assertNotNull(result);
            assertEquals(201, result.getStatusCode());
            assertEquals("Created", result.getStatus());
            assertEquals("Bank details added successfully", result.getResponseMessage());
            assertNotNull(result.getBankDetails());
            verify(bankingRepository).findByAccountNumber(testAddBankRequest.getAccountNumber());
            verify(bankingRepository).save(any(BankDetailsDB.class));
        }
    }

    @Test
    void addBankDetails_AlreadyExists() {
        when(bankingRepository.findByAccountNumber(testAddBankRequest.getAccountNumber())).thenReturn(testBankDetails);

        BankDetailsResponse result = bankingService.addBankDetails(testAddBankRequest);

        assertNotNull(result);
        assertEquals(409, result.getStatusCode());
        assertEquals("Conflict", result.getStatus());
        assertEquals("Bank details already exist", result.getResponseMessage());
        assertNull(result.getBankDetails());
        verify(bankingRepository).findByAccountNumber(testAddBankRequest.getAccountNumber());
        verify(bankingRepository, never()).save(any(BankDetailsDB.class));
    }

    @Test
    void addBankDetails_InvalidInput() {
        AddBankRequest invalidRequest = new AddBankRequest();
        invalidRequest.setBankName("");
        invalidRequest.setAccountNumber("");

        BankDetailsResponse result = bankingService.addBankDetails(invalidRequest);

        assertNotNull(result);
        assertEquals(400, result.getStatusCode());
        assertEquals("Bad Request", result.getStatus());
        assertEquals("Bank name and account number must not be empty", result.getResponseMessage());
        assertNull(result.getBankDetails());
        verify(bankingRepository, never()).save(any(BankDetailsDB.class));
    }

    @Test
    void getBankDetailsForCurrentUser_Success() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(bankingRepository.findByOwnerUser(any(User.class))).thenReturn(testBankDetails);

            BankDetailsResponse result = bankingService.getBankDetailsForCurrentUser();

            assertNotNull(result);
            assertEquals(200, result.getStatusCode());
            assertEquals("OK", result.getStatus());
            assertEquals("Bank details retrieved successfully", result.getResponseMessage());
            assertNotNull(result.getBankDetails());
            verify(bankingRepository).findByOwnerUser(any(User.class));
        }
    }

    @Test
    void getBankDetailsForCurrentUser_NotFound() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(bankingRepository.findByOwnerUser(any(User.class))).thenReturn(null);

            BankDetailsResponse result = bankingService.getBankDetailsForCurrentUser();

            assertNotNull(result);
            assertEquals(404, result.getStatusCode());
            assertEquals("Not Found", result.getStatus());
            assertEquals("No bank details found for the current user", result.getResponseMessage());
            assertNull(result.getBankDetails());
            verify(bankingRepository).findByOwnerUser(any(User.class));
        }
    }

    @Test
    void editBankDetails_Success() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(bankingRepository.findByOwnerUser(any(User.class))).thenReturn(testBankDetails);
            when(bankingRepository.save(any(BankDetailsDB.class))).thenReturn(testBankDetails);

            BankDetailsResponse result = bankingService.editBankDetails(testAddBankRequest);

            assertNotNull(result);
            assertEquals(200, result.getStatusCode());
            assertEquals("OK", result.getStatus());
            assertEquals("Bank details updated successfully", result.getResponseMessage());
            assertNotNull(result.getBankDetails());
            verify(bankingRepository).findByOwnerUser(any(User.class));
            verify(bankingRepository).save(any(BankDetailsDB.class));
        }
    }

    @Test
    void editBankDetails_NotFound() {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(bankingRepository.findByOwnerUser(any(User.class))).thenReturn(null);

            BankDetailsResponse result = bankingService.editBankDetails(testAddBankRequest);

            assertNotNull(result);
            assertEquals(404, result.getStatusCode());
            assertEquals("Not Found", result.getStatus());
            assertEquals("No bank details found for the current user", result.getResponseMessage());
            assertNull(result.getBankDetails());
            verify(bankingRepository).findByOwnerUser(any(User.class));
            verify(bankingRepository, never()).save(any(BankDetailsDB.class));
        }
    }

    @Test
    void editBankDetails_InvalidInput() {
        AddBankRequest invalidRequest = new AddBankRequest();
        invalidRequest.setBankName("");
        invalidRequest.setAccountNumber("");

        BankDetailsResponse result = bankingService.editBankDetails(invalidRequest);

        assertNotNull(result);
        assertEquals(400, result.getStatusCode());
        assertEquals("Bad Request", result.getStatus());
        assertEquals("Bank name and account number must not be empty", result.getResponseMessage());
        assertNull(result.getBankDetails());
        verify(bankingRepository, never()).save(any(BankDetailsDB.class));
    }


}