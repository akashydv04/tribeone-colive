package com.tribe.onecolive.service.tenant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.tribe.onecolive.controller.property.PropertyService;
import com.tribe.onecolive.controller.rent.Rent;
import com.tribe.onecolive.controller.rent.RentRepository;
import com.tribe.onecolive.exception.PostNotFoundException;
import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.CommonRequest;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.request.AddTenantRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.tenant.response.TenantListResponseDTO;
import com.tribe.onecolive.model.tenant.response.TenantRentSummaryDTO;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import com.tribe.onecolive.service.room.RoomService;
import com.tribe.onecolive.util.Utils;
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

  @Mock private RoomService roomService;

  @Mock private RentRepository rentRepository;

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
    testTenant.setRoomId("TribeOne 1");
    testTenant.setRoomOccupancy("Single");
    testTenant.setRoomRentAmount(10000.0);
    testTenant.setTotalPendingAmount(5000.0);
    testTenant.setIsRentPaid(false);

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
  void saveTenantDetails_AssignsSelectedRoomOnceAfterSavingTenant() {
    addTenantRequest.setPropertyId(7L);
    addTenantRequest.setRoomId("42");

    try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
      mockedUtils
          .when(() -> Utils.getCurrentAuthenticatedUser(userRepository))
          .thenReturn(testUser);

      when(propertyService.getRoomRentByPropertyId("7")).thenReturn(600.0);
      when(tenantRepository.findAll()).thenReturn(List.of());
      when(tenantRepository.save(any(TenantDetails.class))).thenReturn(testTenant);

      tenantService.saveTenantDetails(addTenantRequest);

      verify(roomService, times(1)).assignTenantToRoom(42L, testTenant.getId());
      verify(propertyService).markRoomAsBooked("7", "42");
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

      when(propertyService.getTotalRoomsCount("1")).thenReturn(3);
      when(tenantRepository.findByUserId(1L)).thenReturn(Arrays.asList(testTenant));

      List<String> result = tenantService.getAvailableRooms(request);

      assertNotNull(result);
      assertEquals(2, result.size()); // 3 total rooms - 1 occupied = 2 available
      assertFalse(result.contains("TribeOne 1")); // This room is occupied
      assertTrue(result.contains("TribeOne 2"));
      assertTrue(result.contains("TribeOne 3"));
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

  @Test
  void buildRentSummary_WhenRentPaid_ReturnsPaidStatus() {
    TenantDetails paidTenant = new TenantDetails();
    paidTenant.setId(1L);
    paidTenant.setRoomRentAmount(10000.0);
    paidTenant.setTotalPendingAmount(0.0);
    paidTenant.setIsRentPaid(true);

    TenantRentSummaryDTO summary = tenantService.buildRentSummary(paidTenant);

    assertNotNull(summary);
    assertEquals("PAID", summary.getRentStatus());
    assertEquals(0, summary.getDaysOverdue());
    assertEquals(true, summary.getIsRentPaid());
  }

  @Test
  void buildRentSummary_WhenPendingAmountGreaterThanZero_ReturnsPendingStatus() {
    TenantDetails pendingTenant = new TenantDetails();
    pendingTenant.setId(1L);
    pendingTenant.setRoomRentAmount(10000.0);
    pendingTenant.setTotalPendingAmount(5000.0);
    pendingTenant.setIsRentPaid(false);

    Rent rent = new Rent();
    rent.setDueDate("2027-01-15"); // future date
    rent.setIsPaid(false);
    when(rentRepository.findByTenantId(1L)).thenReturn(Arrays.asList(rent));

    TenantRentSummaryDTO summary = tenantService.buildRentSummary(pendingTenant);

    assertNotNull(summary);
    assertEquals("PENDING", summary.getRentStatus());
    assertEquals(0, summary.getDaysOverdue());
  }

  @Test
  void buildRentSummary_WhenOverdue_ReturnsOverdueStatus() {
    TenantDetails overdueTenant = new TenantDetails();
    overdueTenant.setId(1L);
    overdueTenant.setRoomRentAmount(10000.0);
    overdueTenant.setTotalPendingAmount(5000.0);
    overdueTenant.setIsRentPaid(false);

    Rent rent = new Rent();
    rent.setDueDate("2026-01-01"); // past date
    rent.setIsPaid(false);
    when(rentRepository.findByTenantId(1L)).thenReturn(Arrays.asList(rent));

    TenantRentSummaryDTO summary = tenantService.buildRentSummary(overdueTenant);

    assertNotNull(summary);
    assertEquals("OVERDUE", summary.getRentStatus());
    assertTrue(summary.getDaysOverdue() > 0);
  }

  @Test
  void buildRentSummary_WhenNoRentRecord_ReturnsPendingStatus() {
    TenantDetails tenant = new TenantDetails();
    tenant.setId(1L);
    tenant.setRoomRentAmount(10000.0);
    tenant.setTotalPendingAmount(3000.0);
    tenant.setIsRentPaid(false);

    when(rentRepository.findByTenantId(1L)).thenReturn(Arrays.asList());

    TenantRentSummaryDTO summary = tenantService.buildRentSummary(tenant);

    assertNotNull(summary);
    assertEquals("PENDING", summary.getRentStatus());
  }

  @Test
  void toListDto_MapsAllFieldsCorrectly() {
    TenantListResponseDTO dto = tenantService.toListDto(testTenant);

    assertNotNull(dto);
    assertEquals(testTenant.getId(), dto.getId());
    assertEquals(testTenant.getTenantName(), dto.getTenantName());
    assertEquals(testTenant.getEmail(), dto.getEmail());
    assertNotNull(dto.getRentSummary());
    assertEquals(testTenant.getRoomRentAmount(), dto.getRentSummary().getRoomRentAmount());
    assertEquals(testTenant.getTotalPendingAmount(), dto.getRentSummary().getTotalPendingAmount());
    assertEquals(testTenant.getIsRentPaid(), dto.getRentSummary().getIsRentPaid());
  }

  @Test
  void getAllTenantListDtos_ReturnsListOfDtos() {
    when(tenantRepository.findAll()).thenReturn(Arrays.asList(testTenant));

    List<TenantListResponseDTO> result = tenantService.getAllTenantListDtos();

    assertNotNull(result);
    assertEquals(1, result.size());
    assertEquals(testTenant.getTenantName(), result.get(0).getTenantName());
    verify(tenantRepository).findAll();
  }

  @Test
  void getTenantDetailDtoByEmail_ReturnsDtoForExistingTenant() {
    when(tenantRepository.findByEmail("john@example.com")).thenReturn(Optional.of(testTenant));

    TenantListResponseDTO result = tenantService.getTenantDetailDtoByEmail("john@example.com");

    assertNotNull(result);
    assertEquals(testTenant.getEmail(), result.getEmail());
    assertNotNull(result.getRentSummary());
  }
}
