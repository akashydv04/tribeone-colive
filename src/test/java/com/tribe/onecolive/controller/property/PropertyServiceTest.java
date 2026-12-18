package com.tribe.onecolive.controller.property;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;
import com.tribe.onecolive.model.room.RoomType;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.room.RoomService;
import com.tribe.onecolive.util.Utils;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PropertyServiceTest {

  @Mock private PropertyRepository propertyRepository;

  @Mock private UserRepository userRepository;

  @Mock private RoomService roomService;

  @InjectMocks private PropertyService propertyService;

  private User testUser;
  private PropertyDetailsRequest testPropertyRequest;
  private PropertyDetailsDTO testProperty;

  @BeforeEach
  void setUp() {
    testUser = new User();
    testUser.setId(1L);
    testUser.setEmail("owner@example.com");
    testUser.setMobileNumber("1234567890");

    testPropertyRequest = new PropertyDetailsRequest();
    testPropertyRequest.setPropertyId(1L);
    testPropertyRequest.setPropertyName("Test Property");
    testPropertyRequest.setPropertyAddress("123 Test Street");
    testPropertyRequest.setPropertyDescription("A beautiful test property");
    testPropertyRequest.setNoOfRooms("5");
    testPropertyRequest.setPropertyType("Apartment");
    testPropertyRequest.setPropertyStatus("Available");
    testPropertyRequest.setPropertyPrice("50000");
    testPropertyRequest.setPropertyLocation("Test City");
    testPropertyRequest.setPricePerRooms("10000");
    testPropertyRequest.setPropertyImage(Arrays.asList("image1.jpg", "image2.jpg"));
    testPropertyRequest.setDefaultRoomType(RoomType.DOUBLE);

    testProperty = new PropertyDetailsDTO();
    testProperty.setId(1L);
    testProperty.setPropertyName("Test Property");
    testProperty.setPropertyAddress("123 Test Street");
    testProperty.setPropertyDescription("A beautiful test property");
    testProperty.setNoOfRooms("5");
    testProperty.setPropertyType("Apartment");
    testProperty.setPropertyStatus("Available");
    testProperty.setPropertyPrice("50000");
    testProperty.setPropertyOwner("1");
    testProperty.setPropertyLocation("Test City");
    testProperty.setPropertyOwnerEmail("owner@example.com");
    testProperty.setPropertyOwnerMobile("1234567890");
    testProperty.setPricePerRooms("10000");
  }

  @Test
  void addProperty_Success() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      testPropertyRequest.setAmenities(Map.of("HIGH_SPEED_WIFI_BROADBAND", true));
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.save(any(PropertyDetailsDTO.class))).thenReturn(testProperty);
      doNothing().when(roomService).createRoomsForProperty(anyLong(), anyInt(), any(), anyDouble());

      APIResponse<Object> result = propertyService.addProperty(testPropertyRequest);
      var savedProperty = ArgumentCaptor.forClass(PropertyDetailsDTO.class);
      verify(propertyRepository).save(savedProperty.capture());

      assertNotNull(result);
      if (!result.isSuccess()) {
        System.out.println("Test failed with message: " + result.getMessage());
      }
      assertTrue(result.isSuccess());
      assertEquals("Property added successfully with rooms", result.getMessage());
      assertNotNull(result.getData());
      assertEquals(
          Map.of("HIGH_SPEED_WIFI_BROADBAND", true), savedProperty.getValue().getAmenities());

      verify(roomService).createRoomsForProperty(anyLong(), anyInt(), any(), anyDouble());
    }
  }

  @Test
  void addProperty_UserNotFound() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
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
  void addProperty_JsonProcessingException() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.save(any(PropertyDetailsDTO.class)))
          .thenThrow(new RuntimeException("Database error"));

      APIResponse<Object> result = propertyService.addProperty(testPropertyRequest);

      assertNotNull(result);
      assertFalse(result.isSuccess());
      assertEquals("Database error", result.getMessage());
      assertNull(result.getData());
    }
  }

  @Test
  void updateProperty_Success() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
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
  void updatePropertyWithoutAmenitiesPreservesStoredAmenities() {
    testProperty.setAmenities(Map.of("PET_FRIENDLY", true));

    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
      when(propertyRepository.save(any(PropertyDetailsDTO.class))).thenReturn(testProperty);

      APIResponse<Object> result = propertyService.updateProperty(testPropertyRequest);
      var savedProperty = ArgumentCaptor.forClass(PropertyDetailsDTO.class);
      verify(propertyRepository).save(savedProperty.capture());

      assertTrue(result.isSuccess());
      assertEquals(Map.of("PET_FRIENDLY", true), savedProperty.getValue().getAmenities());
    }
  }

  @Test
  void updatePropertyWithEmptyAmenitiesClearsStoredAmenities() {
    testProperty.setAmenities(Map.of("PET_FRIENDLY", true));
    testPropertyRequest.setAmenities(Map.of());

    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
      when(propertyRepository.save(any(PropertyDetailsDTO.class))).thenReturn(testProperty);

      APIResponse<Object> result = propertyService.updateProperty(testPropertyRequest);
      var savedProperty = ArgumentCaptor.forClass(PropertyDetailsDTO.class);
      verify(propertyRepository).save(savedProperty.capture());

      assertTrue(result.isSuccess());
      assertEquals(Map.of(), savedProperty.getValue().getAmenities());
    }
  }

  @Test
  void updateProperty_UserNotFound() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(null);

      APIResponse<Object> result = propertyService.updateProperty(testPropertyRequest);

      assertNotNull(result);
      assertFalse(result.isSuccess());
      assertEquals("User not found", result.getMessage());
      assertNull(result.getData());

      verify(propertyRepository, never()).findById(anyLong());
      verify(propertyRepository, never()).save(any(PropertyDetailsDTO.class));
    }
  }

  @Test
  void updateProperty_PropertyNotFound() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findById(1L)).thenReturn(Optional.empty());

      APIResponse<Object> result = propertyService.updateProperty(testPropertyRequest);

      assertNotNull(result);
      assertFalse(result.isSuccess());
      assertEquals("Property not found", result.getMessage());
      assertNull(result.getData());

      verify(propertyRepository).findById(1L);
      verify(propertyRepository, never()).save(any(PropertyDetailsDTO.class));
    }
  }

  @Test
  void updateProperty_Exception() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findById(1L)).thenReturn(Optional.of(testProperty));
      when(propertyRepository.save(any(PropertyDetailsDTO.class)))
          .thenThrow(new RuntimeException("Update failed"));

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

    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findByPropertyOwner("1")).thenReturn(properties);

      APIResponse<Object> result = propertyService.getPropertiesByUserId();

      assertNotNull(result);
      assertTrue(result.isSuccess());
      assertEquals("Properties fetched successfully", result.getMessage());
      assertEquals(properties, result.getData());

      verify(propertyRepository).findByPropertyOwner("1");
    }
  }

  @Test
  void getPropertiesByUserId_UserNotFound() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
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
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findByPropertyOwner("1"))
          .thenThrow(new RuntimeException("Database error"));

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

    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findByPropertyOwner("1")).thenReturn(properties);

      int result = propertyService.getTotalRoomsCount("1");

      assertEquals(5, result);
      verify(propertyRepository).findByPropertyOwner("1");
    }
  }

  @Test
  void getTotalRoomsCount_MultipleProperties() {
    PropertyDetailsDTO property2 = new PropertyDetailsDTO();
    property2.setId(2L);
    property2.setNoOfRooms("3");

    List<PropertyDetailsDTO> properties = Arrays.asList(testProperty, property2);

    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findByPropertyOwner("1")).thenReturn(properties);

      int result = propertyService.getTotalRoomsCount("1");

      assertEquals(5, result); // Only property with ID "1" should be counted
      verify(propertyRepository).findByPropertyOwner("1");
    }
  }

  @Test
  void getTotalRoomsCount_UserNotFound() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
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

    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findByPropertyOwner("1")).thenReturn(properties);

      int result = propertyService.getTotalRoomsCount("1");

      assertEquals(0, result);
      verify(propertyRepository).findByPropertyOwner("1");
    }
  }

  @Test
  void getTotalRoomsCount_EmptyPropertyList() {
    List<PropertyDetailsDTO> properties = new ArrayList<>();

    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findByPropertyOwner("1")).thenReturn(properties);

      int result = propertyService.getTotalRoomsCount("1");

      assertEquals(0, result);
      verify(propertyRepository).findByPropertyOwner("1");
    }
  }

  @Test
  void getTotalRoomsCount_MultiplePropertiesWithSpecificId() {
    PropertyDetailsDTO property2 = new PropertyDetailsDTO();
    property2.setId(2L);
    property2.setNoOfRooms("3");

    PropertyDetailsDTO property3 = new PropertyDetailsDTO();
    property3.setId(3L);
    property3.setNoOfRooms("4");

    List<PropertyDetailsDTO> properties = Arrays.asList(testProperty, property2, property3);

    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);
      when(propertyRepository.findByPropertyOwner("1")).thenReturn(properties);

      int result = propertyService.getTotalRoomsCount("2");

      assertEquals(3, result); // Only property with ID "2" should be counted
      verify(propertyRepository).findByPropertyOwner("1");
    }
  }
}
