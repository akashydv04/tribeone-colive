package com.tribe.onecolive.service;

import com.tribe.onecolive.model.Role;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class RoleService {

    public List<Role> getAllRoles() {
        // Return all roles from the enum
        return Arrays.asList(Role.values());
    }
}
