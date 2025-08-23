package com.tribe.onecolive.controller;

import com.tribe.onecolive.BaseTest;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.service.RoleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class RoleControllerIntegrationTest extends BaseTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @MockitoBean
    private RoleService roleService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void testGetRoles_Success() throws Exception {
        List<Role> roles = Arrays.asList(
            Role.TENANT,
            Role.PROPERTY_OWNER,
            Role.APP_ADMIN,
            Role.APP_MANAGER
        );

        when(roleService.getAllRoles()).thenReturn(roles);

        mockMvc.perform(get("/api/roles")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[0]").value("TENANT"))
                .andExpect(jsonPath("$[1]").value("PROPERTY_OWNER"))
                .andExpect(jsonPath("$[2]").value("APP_ADMIN"))
                .andExpect(jsonPath("$[3]").value("APP_MANAGER"));
    }

    @Test
    void testGetRoles_EmptyList() throws Exception {
        List<Role> emptyRoles = Arrays.asList();

        when(roleService.getAllRoles()).thenReturn(emptyRoles);

        mockMvc.perform(get("/api/roles")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testGetRoles_ServiceException() throws Exception {
        when(roleService.getAllRoles()).thenThrow(new RuntimeException("Service error"));

        mockMvc.perform(get("/api/roles")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().is5xxServerError());
    }
}