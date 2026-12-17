package com.keshavnest.keshavnest.service;

import com.keshavnest.keshavnest.model.Role;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RoleService {

  public List<Role> getAllRoles() {
    // Return all roles from the enum
    return Arrays.asList(Role.values());
  }
}
