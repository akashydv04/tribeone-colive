package com.tribe.onecolive.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;
import com.tribe.onecolive.controller.property.PropertyRepository;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.junit.jupiter.api.BeforeEach;

import java.util.Arrays;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@Transactional
public class PropertyControllerIntegrationTest extends BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    
    private MockMvc mockMvc;

    @Autowired
    private PropertyRepository propertyRepository;
    
    @BeforeEach
    public void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    public void testAddProperty_Success() throws Exception {
        PropertyDetailsRequest request = new PropertyDetailsRequest();
        request.setPropertyName("Test Property");
        request.setPropertyAddress("123 Test Street");
        request.setNoOfRooms("3");
        request.setPropertyType("Apartment");
        request.setPropertyPrice("50000.0");
        request.setPropertyImage(Arrays.asList("image1.jpg", "image2.jpg"));
        request.setPropertyLocation("Test City");
        request.setPropertyOwnerEmail("owner@test.com");
        request.setPropertyOwnerMobile("1234567890");
        request.setPricePerRooms("16666.67");

        mockMvc.perform(post("/api/property/add")
                .header("Authorization", getOwnerAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.propertyName").value("Test Property"))
                .andExpect(jsonPath("$.propertyAddress").value("123 Test Street"))
                .andExpect(jsonPath("$.noOfRooms").value(3));
    }

    @Test
    public void testAddProperty_InvalidData() throws Exception {
        PropertyDetailsRequest request = new PropertyDetailsRequest();
        // Missing required fields
        request.setPropertyName("");
        request.setPropertyAddress("");

        mockMvc.perform(post("/api/property/add")
                .header("Authorization", getOwnerAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testGetPropertiesByUserId_Success() throws Exception {
        // Create test property
        PropertyDetailsDTO property = new PropertyDetailsDTO();
        property.setPropertyName("Test Property");
        property.setPropertyAddress("123 Test Street");
        property.setNoOfRooms("3");
        property.setPropertyType("Apartment");
        property.setPropertyPrice("50000.0");
        property.setPropertyOwner("1"); // Assuming owner user ID is 1
        propertyRepository.save(property);

        mockMvc.perform(get("/api/property/getPropertiesByUserId")
                .header("Authorization", getOwnerAuthHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    public void testGetPropertiesByUserId_NoProperties() throws Exception {
        mockMvc.perform(get("/api/property/getPropertiesByUserId")
                .header("Authorization", getOwnerAuthHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    public void testUnauthorizedAccess() throws Exception {
        PropertyDetailsRequest request = new PropertyDetailsRequest();
        request.setPropertyName("Test Property");

        mockMvc.perform(post("/api/property/add")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void testForbiddenAccess() throws Exception {
        PropertyDetailsRequest request = new PropertyDetailsRequest();
        request.setPropertyName("Test Property");

        mockMvc.perform(post("/api/property/add")
                .header("Authorization", getTenantAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}