package com.tribe.onecolive.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owner")
public class OwnerController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('PROPERTY_OWNER')")
    public String getOwnerDashboard() {
        return "Owner Dashboard";
    }
}