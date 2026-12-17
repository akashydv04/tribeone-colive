package com.keshavnest.keshavnest.service.tenant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.keshavnest.keshavnest.controller.property.PropertyService;
import com.keshavnest.keshavnest.exception.PostNotFoundException;
import com.keshavnest.keshavnest.model.APIResponse;
import com.keshavnest.keshavnest.model.CommonRequest;
import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.model.room.Room;
import com.keshavnest.keshavnest.model.tenant.request.AddTenantRequest;
import com.keshavnest.keshavnest.model.tenant.response.TenantDetails;
import com.keshavnest.keshavnest.repository.UserRepository;
import com.keshavnest.keshavnest.repository.tenant.TenantRepository;
import com.keshavnest.keshavnest.util.Utils;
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

@ExtendWith(MockitoExtension.class)
class TenantServiceTest {

  @Mock private TenantRepository tenantRepository;

  @Mock private UserRepository userRepository;

  @Mock private PropertyService propertyService;

  @Mock private com.tribe.onecolive.service.room.RoomService roomService;

  @InjectMocks private TenantService tenantService;

  private User testUser;
  private TenantDetails testTenant;
  private AddTenantRequest addTenantRequest;

  @BeforeEach
  void setUp() {
    testUser = new User();
    testUser.setId(1L);
    testUser.setEmail("test@example.com");
    testUser.setMobileNumber("1234567890");

    testTenant = new TenantDetails();
    testTenant.setId(1L);
    testTenant.setTenantName("John Doe");
    testTenant.setEmail("john@example.com");
    testTenant.setMobileNumber("9876543210");
    testTenant.setUserId(1L);
    testTenant.setRoomId("1");
    testTenant.setRoomOccupancy("Single");

    addTenantRequest = new AddTenantRequest();
    addTenantRequest.setTenantName("John Doe");
    addTenantRequest.setEmail("john@example.com");
    addTenantRequest.setMobileNumber("9876543210");
    addTenantRequest.setRoomId("TribeOne 1");
    addTenantRequest.setRoomOccupancy("Single");
    addTenantRequest.setDateOfBirth("1990-01-01");
    addTenantRequest.setAddress("123 Main St");
    addTenantRequest.setJobAddress("456 Work St");
    addTenantRequest.setOccupation("Engineer");
    addTenantRequest.setGender("Male");
    addTenantRequest.setAddressProofType("Aadhar");
  }

  @Test
  void saveTenantDetails_Success() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);

      when(tenantRepository.findAll()).thenReturn(Arrays.asList());
      when(tenantRepository.save(any(TenantDetails.class))).thenReturn(testTenant);

      TenantDetails result = tenantService.saveTenantDetails(addTenantRequest);

      assertNotNull(result);
      assertEquals(testTenant.getTenantName(), result.getTenantName());
      assertEquals(testTenant.getEmail(), result.getEmail());
      verify(tenantRepository).save(any(TenantDetails.class));
    }
  }

  @Test
  void saveTenantDetails_ExistingTenant() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);

      TenantDetails existingTenant = new TenantDetails();
      existingTenant.setId(2L);
      existingTenant.setEmail("john@example.com");
      existingTenant.setMobileNumber("9876543210");

      when(tenantRepository.findAll()).thenReturn(Arrays.asList(existingTenant));
      when(tenantRepository.save(any(TenantDetails.class))).thenReturn(testTenant);

      TenantDetails result = tenantService.saveTenantDetails(addTenantRequest);

      assertNotNull(result);
      verify(tenantRepository).save(any(TenantDetails.class));
    }
  }

  @Test
  void getAllTenantDetails_Success() {
    List<TenantDetails> tenantList = Arrays.asList(testTenant);
    when(tenantRepository.findAll()).thenReturn(tenantList);

    List<TenantDetails> result = tenantService.getAllTenantDetails();

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(testTenant.getTenantName(), result.get(0).getTenantName());
    verify(tenantRepository).findAll();
  }

  @Test
  void getTenantDetailsById_Success() {
    when(tenantRepository.findById(1L)).thenReturn(Optional.of(testTenant));

    Optional<TenantDetails> result = tenantService.getTenantDetailsById(1L);

    assertTrue(result.isPresent());
    assertEquals(testTenant.getTenantName(), result.get().getTenantName());
    verify(tenantRepository).findById(1L);
  }

  @Test
  void getTenantDetailsById_NotFound() {
    when(tenantRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(
        PostNotFoundException.class,
        () -> {
          tenantService.getTenantDetailsById(1L);
        });

    verify(tenantRepository).findById(1L);
  }

  @Test
  void getTenantDetailsByCurrentUser_Success() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);

      List<TenantDetails> tenantList = Arrays.asList(testTenant);
      when(tenantRepository.findByUserId(1L)).thenReturn(tenantList);

      List<TenantDetails> result = tenantService.getTenantDetailsByCurrentUser();

      assertNotNull(result);
      assertEquals(1, result.size());
      assertEquals(testTenant.getTenantName(), result.get(0).getTenantName());
      verify(tenantRepository).findByUserId(1L);
    }
  }

  @Test
  void getAvailableRooms_Success() {
    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);

      CommonRequest request = new CommonRequest();
      request.setPropertyId("1");

      Room room2 = new Room();
      room2.setId(2L);
      Room room3 = new Room();
      room3.setId(3L);
      when(roomService.getAvailableRoomsByProperty(1L)).thenReturn(Arrays.asList(room2, room3));

      List<String> result = tenantService.getAvailableRooms(request);

      assertNotNull(result);
      assertEquals(Arrays.asList("2", "3"), result);
    }
  }

  @Test
  void getPropertyList_Success() {
    APIResponse<Object> mockResponse = new APIResponse<>();
    mockResponse.setSuccess(true);
    mockResponse.setMessage("Properties retrieved successfully");

    when(propertyService.getPropertiesByUserId()).thenReturn(mockResponse);

    APIResponse<Object> result = tenantService.getPropertyList();

    assertNotNull(result);
    assertTrue(result.isSuccess());
    assertEquals("Properties retrieved successfully", result.getMessage());
    verify(propertyService).getPropertiesByUserId();
  }
}
