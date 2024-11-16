package com.tribe.onecolive.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tribe.onecolive.model.AddTenantRequest;
import com.tribe.onecolive.model.TenantDetails;
import com.tribe.onecolive.service.TenantService;

@RestController
@RequestMapping("/api/tenant")
public class TenantController {

    @Autowired
    private TenantService tenantService;

    @PostMapping
    public ResponseEntity<TenantDetails> createPost(@RequestBody AddTenantRequest tenantRequest) {
        TenantDetails saveTenant = tenantService.saveTenantDetails(tenantRequest);
        return new ResponseEntity<>(saveTenant, HttpStatus.CREATED);
    }
    
}
