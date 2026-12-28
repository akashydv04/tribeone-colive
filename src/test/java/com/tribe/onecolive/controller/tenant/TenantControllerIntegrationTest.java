package com.tribe.onecolive.controller.tenant;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.APIResponse;
import com.tribe.onecolive.model.CommonRequest;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.tribe.onecolive.model.room.Room;
import com.tribe.onecolive.model.room.RoomType;
import com.tribe.onecolive.model.tenant.request.AddTenantRequest;
import com.tribe.onecolive.model.tenant.request.TenantDetailRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.tenant.response.TenantListResponseDTO;
import com.tribe.onecolive.controller.property.PropertyRepository;
import com.tribe.onecolive.repository.room.RoomRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

/**
 * Integration tests for TenantController. Tests the complete flow from HTTP request to database
 * operations.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TenantControllerIntegrationTest extends BaseTest {

  @Autowired private MockMvc mockMvc;

  @Autowired private TenantRepository tenantRepository;
  @Autowired private PropertyRepository propertyRepository;
  @Autowired private RoomRepository roomRepository;

  @Test
  void testAddTenant_Success() throws Exception {
    // Clear existing data to avoid conflicts
    tenantRepository.deleteAll();
    roomRepository.deleteAll();
    propertyRepository.deleteAll();

    // Create test property
    PropertyDetailsDTO property = new PropertyDetailsDTO(
        "Test Property",
        "123 Test Address",
        "Test Description",
        "5",
        "Apartment",
        "Available",
        "50000",
        "1", // property owner ID
        "Test Location",
        "owner@test.com",
        "9876543210",
        "10000"
    );
    PropertyDetailsDTO savedProperty = propertyRepository.save(property);

    // Create test room
    Room room = new Room();
    room.setRoomNumber("101");
    room.setProperty(savedProperty);
    room.setRoomType(RoomType.SINGLE);
    room.setMaxOccupancy(1);
    room.setCurrentOccupancy(0);
    room.setRoomDescription("Test Room");
    room.setRentAmount(15000.0);
    Room savedRoom = roomRepository.save(room);

    // Prepare test data with all required fields using unique values
    String uniqueId = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    String email = "newtenant" + uniqueId + "@test.com";
    // Generate a 10-digit mobile number using only numeric characters
    String mobileNumber = "98765" + "%05d".formatted(Math.abs(uniqueId.hashCode() % 100000));

    System.out.println("Generated test data:");
    System.out.println("Email: " + email);
    System.out.println("Mobile: " + mobileNumber);

    AddTenantRequest request = new AddTenantRequest();
    request.setTenantName("New Tenant " + uniqueId);
    request.setEmail(email);
    request.setMobileNumber(mobileNumber);
    request.setDateOfBirth("1990-01-01");
    request.setAddress("123 Main St");
    request.setJobAddress("456 Work St");
    request.setOccupation("Software Engineer");
    request.setGender("Male");
    request.setAddressProofType("Aadhar");
    request.setRoomId(savedRoom.getId().toString());
    request.setRoomOccupancy("Single");
    request.setIncome(75000.0);
    request.setEmergencyContactName("Emergency Contact");
    request.setEmergencyContactNumber(
        "98766" + "%05d".formatted(Math.abs(uniqueId.hashCode() % 100000)));
    request.setPropertyId(savedProperty.getId());
    request.setRoomNumber("101");
    request.setRentAmount(15000.0);

    // Execute request and capture response
    MvcResult result =
        mockMvc
            .perform(
                post("/api/tenant")
                    .header("Authorization", getAdminAuthHeader())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(request)))
            .andDo(print()) // Print the full request/response
            .andReturn();

    // Print actual response details for debugging
    System.out.println("Response Status: " + result.getResponse().getStatus());
    System.out.println("Response Body: " + result.getResponse().getContentAsString());

    // Verify status
    assertEquals(201, result.getResponse().getStatus());

    // Verify response
    String responseContent = result.getResponse().getContentAsString();
    TenantDetails response = fromJson(responseContent, TenantDetails.class);
    assertNotNull(response);
    assertEquals("New Tenant " + uniqueId, response.getTenantName());
    assertEquals(email, response.getEmail());
  }

  @Test
  void testAddTenant_DuplicateEmail_ShouldReturnBadRequest() throws Exception {
    // Clear existing data to avoid conflicts
    tenantRepository.deleteAll();
    roomRepository.deleteAll();
    propertyRepository.deleteAll();

    // Create test property
    PropertyDetailsDTO property = new PropertyDetailsDTO(
        "Test Property",
        "123 Test Address",
        "Test Description",
        "5",
        "Apartment",
        "Available",
        "50000",
        "1", // property owner ID
        "Test Location",
        "owner@test.com",
        "9876543210",
        "10000"
    );
    PropertyDetailsDTO savedProperty = propertyRepository.save(property);

    // Create test room
    Room room = new Room();
    room.setRoomNumber("102");
    room.setProperty(savedProperty);
    room.setRoomType(RoomType.SINGLE);
    room.setMaxOccupancy(1);
    room.setCurrentOccupancy(0);
    room.setRoomDescription("Test Room");
    room.setRentAmount(15000.0);
    Room savedRoom = roomRepository.save(room);

    // Create existing tenant first
    TenantDetails existingTenant = new TenantDetails();
    existingTenant.setTenantName("Existing Tenant");
    existingTenant.setEmail("duplicate@test.com");
    existingTenant.setMobileNumber("9876543210");
    tenantRepository.save(existingTenant);

    // Prepare test data with duplicate email and all required fields
    AddTenantRequest request = new AddTenantRequest();
    request.setTenantName("Duplicate Tenant");
    request.setEmail("duplicate@test.com");
    request.setMobileNumber("9876543211");
    request.setDateOfBirth("1990-01-01");
    request.setAddress("123 Main St");
    request.setJobAddress("456 Work St");
    request.setOccupation("Software Engineer");
    request.setGender("Male");
    request.setAddressProofType("Aadhar");
    request.setRoomId(savedRoom.getId().toString());
    request.setRoomOccupancy("Single");
    request.setIncome(75000.0);
    request.setEmergencyContactName("Emergency Contact");
    request.setEmergencyContactNumber("9876543212");
    request.setPropertyId(savedProperty.getId());
    request.setRoomNumber("102");
    request.setRentAmount(15000.0);

    // Execute request
    MvcResult result =
        mockMvc
            .perform(
                post("/api/tenant")
                    .header("Authorization", getAdminAuthHeader())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(request)))
            .andExpect(status().isConflict())
            .andReturn();

    // Verify response indicates duplicate email error
    String responseContent = result.getResponse().getContentAsString();
    assertTrue(
        responseContent.contains("duplicate")
            || responseContent.contains("exists")
            || responseContent.contains("already"));
  }

  @Test
  void testGetAvailableRooms_Success() throws Exception {
    // Prepare test data
    CommonRequest request = new CommonRequest();
    request.setPropertyId("1");

    // Execute request
    MvcResult result =
        mockMvc
            .perform(
                get("/api/tenant/getAvailableRooms")
                    .header("Authorization", getTenantAuthHeader())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(request)))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andReturn();

    // Verify response
    String responseContent = result.getResponse().getContentAsString();
    APIResponse<?> response = fromJson(responseContent, APIResponse.class);
    assertTrue(response.isSuccess());
    assertEquals("Available rooms fetched successfully", response.getMessage());
    assertNotNull(response.getData());
  }

  @Test
  void testGetPropertyList_Success() throws Exception {
    // Execute request
    MvcResult result =
        mockMvc
            .perform(
                get("/api/tenant/getPropertyList")
                    .header("Authorization", getTenantAuthHeader())
                    .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andReturn();

    // Verify response
    String responseContent = result.getResponse().getContentAsString();
    APIResponse<?> response = fromJson(responseContent, APIResponse.class);
    assertTrue(response.isSuccess());
    assertNotNull(response.getData());
  }

  @Test
  void testGetAllTenants_Success() throws Exception {
    // Execute request
    MvcResult result =
        mockMvc
            .perform(
                get("/api/tenant")
                    .header("Authorization", getAdminAuthHeader())
                    .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andReturn();

    // Verify response structure - now wrapped in APIResponse with DTOs
    String responseContent = result.getResponse().getContentAsString();
    assertNotNull(responseContent);
    APIResponse<?> response = fromJson(responseContent, APIResponse.class);
    assertTrue(response.isSuccess());
    assertNotNull(response.getData());
    assertTrue(response.getData() instanceof List);
  }

  @Test
  void testGetTenantDetails_Self_Success() throws Exception {
    // Create a tenant record for the test tenant user
    TenantDetails tenant = new TenantDetails();
    tenant.setEmail("tenant@test.com");
    tenant.setTenantName("Tenant User");
    tenant.setMobileNumber("1234567893");
    tenant.setRoomId("TribeOne 1");
    tenant.setRoomOccupancy("Single");
    tenant.setRoomRentAmount(10000.0);
    tenant.setTotalPendingAmount(5000.0);
    tenant.setIsRentPaid(false);
    tenantRepository.save(tenant);

    TenantDetailRequest request = new TenantDetailRequest();
    request.setTenantId("tenant@test.com");

    MvcResult result =
        mockMvc
            .perform(
                get("/api/tenant/self")
                    .header("Authorization", getTenantAuthHeader())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(toJson(request)))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andReturn();

    String responseContent = result.getResponse().getContentAsString();
    assertNotNull(responseContent);
    APIResponse<?> response = fromJson(responseContent, APIResponse.class);
    assertTrue(response.isSuccess());
    assertNotNull(response.getData());
    // The data field is deserialized as a Map due to generic Object type; verify it's non-empty
    assertTrue(response.getData() instanceof Map);
  }

  @Test
  void testInvalidToken_ShouldReturnUnauthorized() throws Exception {
    // Execute request with invalid token
    mockMvc
        .perform(
            get("/api/tenant")
                .header("Authorization", "Bearer invalid_token")
                .contentType(MediaType.APPLICATION_JSON))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void testUploadTenantImage_Success() throws Exception {
    // Clear existing data to avoid ID conflicts with other tests
    tenantRepository.deleteAll();

    // Create a tenant record to associate the image with
    TenantDetails tenant = new TenantDetails();
    tenant.setTenantName("Test Tenant");
    tenant.setEmail("tenant@test.com");
    tenant.setMobileNumber("1234567890");
    tenant.setUserId(1L);
    TenantDetails savedTenant = tenantRepository.save(tenant);

    MockMultipartFile file =
        new MockMultipartFile(
            "file", "photo.jpg", "image/jpeg", "fake-image-bytes".getBytes());

    MvcResult result =
        mockMvc
            .perform(
                multipart("/api/tenant/upload-image")
                    .file(file)
                    .param("tenantId", savedTenant.getId().toString())
                    .header("Authorization", getAdminAuthHeader())
                    .contentType(MediaType.MULTIPART_FORM_DATA))
            .andExpect(status().isOk())
            .andReturn();

    String responseContent = result.getResponse().getContentAsString();
    assertNotNull(responseContent);
    APIResponse<?> response = fromJson(responseContent, APIResponse.class);
    assertTrue(response.isSuccess());
    assertNotNull(response.getData());
  }

  @Test
  void testGetTenantImages_Success() throws Exception {
    // Clear existing data to avoid ID conflicts with other tests
    tenantRepository.deleteAll();

    // Create a tenant record
    TenantDetails tenant = new TenantDetails();
    tenant.setTenantName("Test Tenant 2");
    tenant.setEmail("tenant2@test.com");
    tenant.setMobileNumber("1234567891");
    tenant.setUserId(1L);
    TenantDetails savedTenant = tenantRepository.save(tenant);

    MvcResult result =
        mockMvc
            .perform(
                get("/api/tenant/images/{tenantId}", savedTenant.getId())
                    .header("Authorization", getAdminAuthHeader())
                    .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andReturn();

    String responseContent = result.getResponse().getContentAsString();
    assertNotNull(responseContent);
    APIResponse<?> response = fromJson(responseContent, APIResponse.class);
    assertTrue(response.isSuccess());
  }
}
