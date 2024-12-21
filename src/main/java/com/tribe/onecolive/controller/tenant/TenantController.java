package com.tribe.onecolive.controller.tenant;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tribe.onecolive.model.tenant.request.AddTenantRequest;
import com.tribe.onecolive.model.tenant.request.TenantDetailRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.service.tenant.TenantService;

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

    @GetMapping
    public ResponseEntity<List<TenantDetails>> getAllTenants() {
        List<TenantDetails> tenants = tenantService.getAllTenantDetails();
        return new ResponseEntity<>(tenants, HttpStatus.OK);
    }

    @GetMapping("/self")
    public ResponseEntity<TenantDetails> getTenantDetails(@RequestBody TenantDetailRequest request) {
        TenantDetails tenants = tenantService.getTenantByEmail(request.getTenantId());
        return new ResponseEntity<>(tenants, HttpStatus.OK);
    }

}
