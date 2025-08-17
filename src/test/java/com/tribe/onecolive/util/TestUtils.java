package com.tribe.onecolive.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.model.*;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.model.tenant.response.TenantRaiseComplaintDetails;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;
import com.tribe.onecolive.controller.rent.Rent;
import com.tribe.onecolive.controller.rent.RentRequestDTO;
import com.tribe.onecolive.controller.serviceRequest.ServiceRequest;
import com.tribe.onecolive.controller.serviceRequest.ServiceRequestDTO;
import com.tribe.onecolive.controller.home.TenantDashboardResponse;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * Utility class for testing with common test data builders and helper methods
 */
public class TestUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    // Test User Data Builders
    public static User createTestUser(String email, String name, String mobile, String role) {
        User user = new User();
        user.setEmail(email);
        user.setName(name);
        user.setMobileNumber(mobile);
        user.setLoggedInRole(role);
        user.setPassword("encodedPassword");
        user.setNewUser(false);
        return user;
    }

    public static User createTestAdmin() {
        return createTestUser("admin@test.com", "Admin User", "1234567890", "ADMIN");
    }

    public static User createTestTenant() {
        return createTestUser("tenant@test.com", "Tenant User", "1234567893", "TENANT");
    }

    public static User createTestPropertyOwner() {
        return createTestUser("owner@test.com", "Property Owner", "1234567892", "PROPERTY_OWNER");
    }

    // Test Entity Builders
    public static TenantDetails createTestTenantDetails(User user) {
        TenantDetails tenantDetails = new TenantDetails();
        tenantDetails.setUserId(user.getId());
        tenantDetails.setTenantName(user.getName());
        tenantDetails.setEmail(user.getEmail());
        tenantDetails.setMobileNumber(user.getMobileNumber());
        tenantDetails.setRoomId("A101");
        tenantDetails.setDateOfBirth("1990-01-01");
        tenantDetails.setAddress("123 Test Street");
        tenantDetails.setJobAddress("456 Work Avenue");
        tenantDetails.setOccupation("Software Engineer");
        tenantDetails.setGender("Male");
        tenantDetails.setAddressProofType("Aadhar Card");
        tenantDetails.setRoomOccupancy("Single");
        tenantDetails.setRoomRentAmount(15000.0);
        tenantDetails.setTotalPendingAmount(5000.0);
        tenantDetails.setIsRentPaid(false);
        return tenantDetails;
    }

    public static PropertyDetailsDTO createTestPropertyDetails(User owner) {
        PropertyDetailsDTO propertyDetails = new PropertyDetailsDTO();
        propertyDetails.setPropertyName("Test Property");
        propertyDetails.setPropertyAddress("123 Test Street");
        propertyDetails.setPropertyType("APARTMENT");
        propertyDetails.setNoOfRooms("20");
        propertyDetails.setPropertyStatus("AVAILABLE");
        propertyDetails.setPropertyPrice("15000");
        propertyDetails.setPropertyOwner(owner.getId().toString());
        propertyDetails.setPropertyOwnerEmail(owner.getEmail());
        propertyDetails.setPropertyOwnerMobile(owner.getMobileNumber());
        return propertyDetails;
    }

    public static Post createTestPost(User user) {
        Post post = new Post();
        post.setPropertyName("Test Property");
        post.setPropertyDescription("A beautiful test property");
        post.setPropertyAddress("123 Test Address");
        post.setPropertyPrice(20000.0);
        post.setUser(user);
        return post;
    }

    public static Rent createTestRent(TenantDetails tenant, boolean isPaid) {
        Rent rent = new Rent();
        rent.setTenant(tenant);
        rent.setRentAmount(15000.0);
        rent.setAmount(15000.0);
        rent.setDueDate(LocalDate.now().plusDays(5).toString());
        rent.setIsPaid(isPaid);
        rent.setNotes("Test rent");
        if (isPaid) {
            rent.setPaymentDate(LocalDate.now().minusDays(1).toString());
        }
        rent.setPaymentId(null);
        rent.setOrderId(null);
        return rent;
    }

    public static ServiceRequest createTestServiceRequest(TenantDetails tenant) {
        ServiceRequest serviceRequest = new ServiceRequest();
        serviceRequest.setTenant(tenant);
        serviceRequest.setRequestType("PLUMBING");
        serviceRequest.setDescription("Test service request");
        serviceRequest.setStatus("PENDING");
        serviceRequest.setCreatedDate(LocalDateTime.now().toString());
        serviceRequest.setUpdatedDate(LocalDateTime.now().toString());
        serviceRequest.setPropertyOwnerId(1L);
        return serviceRequest;
    }

    public static TenantRaiseComplaintDetails createTestComplaint(TenantDetails tenant) {
        TenantRaiseComplaintDetails complaint = new TenantRaiseComplaintDetails();
        complaint.setTenantId(tenant.getId());
        complaint.setPropertyOwnerId(1L);
        complaint.setComplaintTitle("NOISE");
        complaint.setComplaintDescription("Test complaint");
        complaint.setComplaintStatus("PENDING");
        return complaint;
    }

    // DTO Builders
    public static PostPropertyRequest createTestPostPropertyRequest() {
        PostPropertyRequest request = new PostPropertyRequest();
        request.setPropertyName("Test Property");
        request.setPropertyDescription("A beautiful test property");
        request.setPropertyAddress("123 Test Address");
        request.setPropertyPrice(20000.0);
        return request;
    }

    public static PropertyDetailsRequest createTestPropertyDetailsRequest() {
        PropertyDetailsRequest request = new PropertyDetailsRequest();
        request.setPropertyName("Test Property");
        request.setPropertyAddress("123 Test Street");
        request.setPropertyType("APARTMENT");
        request.setNoOfRooms("20");
        request.setPropertyStatus("AVAILABLE");
        request.setPropertyPrice("15000");
        return request;
    }

    public static ServiceRequestDTO createTestServiceRequestDTO() {
        ServiceRequestDTO dto = new ServiceRequestDTO();
        dto.setTenantId(1L);
        dto.setRequestType("PLUMBING");
        dto.setDescription("Test service request");
        return dto;
    }

    public static RentRequestDTO createTestRentRequestDTO() {
        RentRequestDTO dto = new RentRequestDTO();
        dto.setTenantId(1L);
        dto.setAmount(15000.0);
        dto.setDueDate(LocalDate.now().plusDays(5).toString());
        dto.setNotes("Test rent");
        dto.setIsPaid(false);
        return dto;
    }

    public static TenantDashboardResponse createTestTenantDashboardResponse() {
        TenantDashboardResponse response = new TenantDashboardResponse();
        response.setRentPaid(false);
        response.setPendingRentAmount(15000.0);
        response.setPaymentDueDate(LocalDate.now().plusDays(5).toString());
        response.setPendingComplaintCount(2);
        response.setPendingRequestCount(3);
        return response;
    }

    // HTTP Request Helpers
    public static ResultActions performGetRequest(MockMvc mockMvc, String url, String token) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.get(url)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON));
    }

    public static ResultActions performPostRequest(MockMvc mockMvc, String url, Object requestBody, String token) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(url)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestBody)));
    }

    public static ResultActions performPutRequest(MockMvc mockMvc, String url, Object requestBody, String token) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.put(url)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(requestBody)));
    }

    public static ResultActions performDeleteRequest(MockMvc mockMvc, String url, String token) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.delete(url)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON));
    }

    // JSON Conversion Helpers
    public static String asJsonString(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert object to JSON", e);
        }
    }

    public static <T> T fromJsonString(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert JSON to object", e);
        }
    }

    // Validation Helpers
    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public static boolean isValidMobileNumber(String mobile) {
        return mobile != null && mobile.matches("^[0-9]{10}$");
    }

    // Test Constants
    public static final String TEST_JWT_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0QGV4YW1wbGUuY29tIiwiaWF0IjoxNjAwMDAwMDAwLCJleHAiOjE2MDAwMDM2MDB9.test";
    public static final String INVALID_JWT_TOKEN = "invalid.jwt.token";
    public static final String EXPIRED_JWT_TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ0ZXN0QGV4YW1wbGUuY29tIiwiaWF0IjoxNTAwMDAwMDAwLCJleHAiOjE1MDAwMDM2MDB9.expired";

    public static final Long TEST_USER_ID = 1L;
    public static final Long TEST_TENANT_ID = 1L;
    public static final Long TEST_PROPERTY_ID = 1L;
    public static final Long TEST_POST_ID = 1L;
    public static final Long INVALID_ID = 999L;

    public static final String TEST_EMAIL = "test@example.com";
    public static final String TEST_PASSWORD = "testPassword123";
    public static final String TEST_MOBILE = "1234567890";
    public static final String TEST_NAME = "Test User";
}