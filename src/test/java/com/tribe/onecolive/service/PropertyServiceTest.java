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
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.controller.property.PropertyRepository;
import com.tribe.onecolive.controller.property.PropertyService;
import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.util.Utils;

@ExtendWith(MockitoExtension.class)
@SpringBootTest
@ActiveProfiles("test")
class PropertyServiceTest extends BaseTest {

    @Mock
    private PropertyRepository propertyRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private PropertyService propertyService;

    private PropertyDetailsDTO testProperty;
    private PropertyDetailsRequest testPropertyRequest;
    private User testUser;

    @BeforeEach
    @Override
    protected void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("owner@example.com");
        testUser.setName("Property Owner");
        testUser.setMobileNumber("9876543210");

        testProperty = new PropertyDetailsDTO();
        testProperty.setId(1L);
        testProperty.setPropertyName("Test Property");
        testProperty.setPropertyAddress("123 Test Street");
        testProperty.setPropertyDescription("A beautiful test property");
        testProperty.setNoOfRooms("3");
        testProperty.setPropertyType("Apartment");
        testProperty.setPropertyStatus("Available");
        testProperty.setPropertyPrice("50000");
        testProperty.setPropertyOwner("1");
        testProperty.setPropertyLocation("Test City");
        testProperty.setPropertyOwnerEmail("owner@example.com");
        testProperty.setPropertyOwnerMobile("9876543210");
        testProperty.setPricePerRooms("16667");

        testPropertyRequest = new PropertyDetailsRequest();
        testPropertyRequest.setPropertyName("Test Property");
        testPropertyRequest.setPropertyAddress("123 Test Street");
        testPropertyRequest.setPropertyDescription("A beautiful test property");
        testPropertyRequest.setNoOfRooms("3");
        testPropertyRequest.setPropertyType("Apartment");
        testPropertyRequest.setPropertyStatus("Available");
        testPropertyRequest.setPropertyPrice("50000");
        testPropertyRequest.setPropertyLocation("Test City");
        testPropertyRequest.setPricePerRooms("16667");
        testPropertyRequest.setPropertyImage(Arrays.asList("image1.jpg", "image2.jpg"));
    }

    @Test
    void addProperty_Success() {
        // Mock Utils.getCurrentAuthenticatedUser
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(propertyRepository.save(any(PropertyDetailsDTO.class))).thenReturn(testProperty);

            APIResponse<Object> result = propertyService.addProperty(testPropertyRequest);

            assertNotNull(result);
            assertTrue(result.isSuccess());
            assertEquals("Property added successfully", result.getMessage());
            assertNotNull(result.getData());
            verify(propertyRepository).save(any(PropertyDetailsDTO.class));
        }
    }

    @Test
    void addProperty_UserNotFound() {
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(null);

            APIResponse<Object> result = propertyService.addProperty(testPropertyRequest);

            assertNotNull(result);
            assertFalse(result.isSuccess());
            assertEquals("User not found", result.getMessage());
            assertNull(result.getData());
            verify(propertyRepository, never()).save(any(PropertyDetailsDTO.class));
        }
    }

    @Test
    void addProperty_Exception() {
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(propertyRepository.save(any(PropertyDetailsDTO.class))).thenThrow(new RuntimeException("Database error"));

            APIResponse<Object> result = propertyService.addProperty(testPropertyRequest);

            assertNotNull(result);
            assertFalse(result.isSuccess());
            assertEquals("Database error", result.getMessage());
            assertNull(result.getData());
        }
    }

    @Test
    void updateProperty_Success() {
        testPropertyRequest.setPropertyId(1L);
        testPropertyRequest.setPropertyName("Updated Property");
        
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(propertyRepository.save(any(PropertyDetailsDTO.class))).thenReturn(testProperty);

            APIResponse<Object> result = propertyService.updateProperty(testPropertyRequest);

            assertNotNull(result);
            assertTrue(result.isSuccess());
            assertEquals("Property updated successfully", result.getMessage());
            assertNotNull(result.getData());
            verify(propertyRepository).findById(1L);
            verify(propertyRepository).save(any(PropertyDetailsDTO.class));
        }
    }

    @Test
    void updateProperty_UserNotFound() {
        testPropertyRequest.setPropertyId(1L);
        
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(null);

            APIResponse<Object> result = propertyService.updateProperty(testPropertyRequest);

            assertNotNull(result);
            assertFalse(result.isSuccess());
            assertEquals("User not found", result.getMessage());
            assertNull(result.getData());
            verify(propertyRepository, never()).findById(anyLong());
        }
    }

    @Test
    void updateProperty_PropertyNotFound() {
        testPropertyRequest.setPropertyId(999L);
        
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(propertyRepository.findById(999L)).thenReturn(Optional.empty());

            APIResponse<Object> result = propertyService.updateProperty(testPropertyRequest);

            assertNotNull(result);
            assertFalse(result.isSuccess());
            assertEquals("Property not found", result.getMessage());
            assertNull(result.getData());
            verify(propertyRepository).findById(999L);
            verify(propertyRepository, never()).save(any(PropertyDetailsDTO.class));
        }
    }

    @Test
    void updateProperty_Exception() {
        testPropertyRequest.setPropertyId(1L);
        
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
            when(propertyRepository.save(any(PropertyDetailsDTO.class))).thenThrow(new RuntimeException("Update failed"));

            APIResponse<Object> result = propertyService.updateProperty(testPropertyRequest);

            assertNotNull(result);
            assertFalse(result.isSuccess());
            assertEquals("Update failed", result.getMessage());
            assertNull(result.getData());
        }
    }

    @Test
    void getPropertiesByUserId_Success() {
        List<PropertyDetailsDTO> properties = Arrays.asList(testProperty);
        
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(propertyRepository.findByPropertyOwner("1")).thenReturn(properties);

            APIResponse<Object> result = propertyService.getPropertiesByUserId();

            assertNotNull(result);
            assertTrue(result.isSuccess());
            assertEquals("Properties fetched successfully", result.getMessage());
            assertNotNull(result.getData());
            assertEquals(properties, result.getData());
            verify(propertyRepository).findByPropertyOwner("1");
        }
    }

    @Test
    void getPropertiesByUserId_UserNotFound() {
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(null);

            APIResponse<Object> result = propertyService.getPropertiesByUserId();

            assertNotNull(result);
            assertFalse(result.isSuccess());
            assertEquals("User not found", result.getMessage());
            assertNull(result.getData());
            verify(propertyRepository, never()).findByPropertyOwner(anyString());
        }
    }

    @Test
    void getPropertiesByUserId_Exception() {
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(propertyRepository.findByPropertyOwner("1")).thenThrow(new RuntimeException("Database error"));

            APIResponse<Object> result = propertyService.getPropertiesByUserId();

            assertNotNull(result);
            assertFalse(result.isSuccess());
            assertEquals("Database error", result.getMessage());
            assertNull(result.getData());
        }
    }

    @Test
    void getTotalRoomsCount_SingleProperty() {
        List<PropertyDetailsDTO> properties = Arrays.asList(testProperty);
        
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(propertyRepository.findByPropertyOwner("1")).thenReturn(properties);

            int result = propertyService.getTotalRoomsCount("1");

            assertEquals(3, result);
            verify(propertyRepository).findByPropertyOwner("1");
        }
    }

    @Test
    void getTotalRoomsCount_MultipleProperties() {
        PropertyDetailsDTO property2 = new PropertyDetailsDTO();
        property2.setId(2L);
        property2.setNoOfRooms("2");
        
        List<PropertyDetailsDTO> properties = Arrays.asList(testProperty, property2);
        
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(propertyRepository.findByPropertyOwner("1")).thenReturn(properties);

            int result = propertyService.getTotalRoomsCount("1");

            assertEquals(3, result); // Only property with ID "1" should be counted
            verify(propertyRepository).findByPropertyOwner("1");
        }
    }

    @Test
    void getTotalRoomsCount_UserNotFound() {
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(null);

            int result = propertyService.getTotalRoomsCount("1");

            assertEquals(0, result);
            verify(propertyRepository, never()).findByPropertyOwner(anyString());
        }
    }

    @Test
    void getTotalRoomsCount_NullRooms() {
        testProperty.setNoOfRooms(null);
        List<PropertyDetailsDTO> properties = Arrays.asList(testProperty);
        
        try (var mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testUser);
            when(propertyRepository.findByPropertyOwner("1")).thenReturn(properties);

            int result = propertyService.getTotalRoomsCount("1");

            assertEquals(0, result);
            verify(propertyRepository).findByPropertyOwner("1");
        }
    }
}