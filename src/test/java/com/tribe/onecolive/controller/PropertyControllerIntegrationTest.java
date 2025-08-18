package com.tribe.onecolive.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.property.PropertyDetailsRequest;
import com.tribe.onecolive.controller.property.PropertyRepository;
import com.tribe.onecolive.model.property.PropertyDetailsDTO;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.util.Utils;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;
import org.junit.jupiter.api.BeforeEach;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.jdbc.Sql;

import java.util.Arrays;
import java.util.Set;

import static org.mockito.Mockito.mockStatic;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class PropertyControllerIntegrationTest extends BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;
    
    private MockMvc mockMvc;

    @Autowired
    private PropertyRepository propertyRepository;
    
    @BeforeEach
    public void setUpMockMvc() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .apply(springSecurity())
                .build();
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

        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testOwner);
            
            mockMvc.perform(post("/api/property/addProperty")
                    .header("Authorization", getOwnerAuthHeader())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.propertyName").value("Test Property"));
        }
    }



    @Test
    public void testGetPropertiesByUserId_Success() throws Exception {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testOwner);
            
            // Create test property with all required fields
            PropertyDetailsDTO property = new PropertyDetailsDTO();
            property.setPropertyName("Test Property");
            property.setPropertyAddress("123 Test Street");
            property.setNoOfRooms("3");
            property.setPropertyType("Apartment");
            property.setPropertyPrice("50000.0");
            property.setPropertyOwner(testOwner.getId().toString());
            property.setPropertyOwnerEmail(testOwner.getEmail());
            property.setPropertyOwnerMobile(testOwner.getMobileNumber());
            property.setPropertyStatus("AVAILABLE");
            property.setPropertyLocation("Test Location");
            propertyRepository.save(property);

            mockMvc.perform(get("/api/property/getPropertiesByUserId")
                    .header("Authorization", getOwnerAuthHeader())
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }

    @Test
    public void testGetPropertiesByUserId_NoProperties() throws Exception {
        try (MockedStatic<Utils> mockedUtils = mockStatic(Utils.class)) {
            mockedUtils.when(() -> Utils.getCurrentAuthenticatedUser(userRepository)).thenReturn(testOwner);
            
            mockMvc.perform(get("/api/property/getPropertiesByUserId")
                    .header("Authorization", getOwnerAuthHeader()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data").isArray());
        }
    }



    @Test
    public void testForbiddenAccess() throws Exception {
        PropertyDetailsRequest request = new PropertyDetailsRequest();
        request.setPropertyName("Test Property");

        mockMvc.perform(post("/api/property/addProperty")
                .header("Authorization", getTenantAuthHeader())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
}