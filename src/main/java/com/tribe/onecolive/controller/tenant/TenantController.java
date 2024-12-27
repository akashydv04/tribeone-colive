package com.tribe.onecolive.controller.tenant;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tribe.onecolive.model.CommonSuccessResponse;
import com.tribe.onecolive.model.RegisterUserDto;
import com.tribe.onecolive.model.Role;
import com.tribe.onecolive.model.tenant.request.AddTenantRequest;
import com.tribe.onecolive.model.tenant.request.TenantDetailRequest;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.service.AuthenticationService;
import com.tribe.onecolive.service.EmailService;
import com.tribe.onecolive.service.tenant.TenantService;


@RestController
@RequestMapping("/api/tenant")
public class TenantController {

    @Autowired
    private TenantService tenantService;

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private EmailService emailService;

    @PostMapping
    public ResponseEntity<TenantDetails> createPost(@RequestBody AddTenantRequest tenantRequest) {
        TenantDetails saveTenant = tenantService.saveTenantDetails(tenantRequest);
        RegisterUserDto registerTenant = new RegisterUserDto();
        registerTenant.setEmail(tenantRequest.getEmail());
        registerTenant.setFullName(tenantRequest.getTenantName());
        registerTenant.setMobileNumber(tenantRequest.getMobileNumber());
        registerTenant.setPassword("TribeOne");
        Set<Role> roles = new HashSet<Role>();
        roles.add(Role.TENANT);
        registerTenant.setRoles(roles);
        authenticationService.signup(registerTenant);
        emailService.sendTenantOnboardingNotification(tenantRequest.getEmail());

        return new ResponseEntity<>(saveTenant, HttpStatus.CREATED);
    }
    @GetMapping("/testMail")
    public String getMethodName() {
        emailService.sendTenantOnboardingNotification("akashydv04@gmail.com");
        return new String();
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

    @PutMapping("/updateTenantRentDetails")
    public ResponseEntity<CommonSuccessResponse> updateTenantRentDetails(
            @RequestBody UpdateTenantRent request) {
        try {
            tenantService.updateTenantRentDetails(request.getTenantId(), request.getRoomRentAmount(), request.getTotalPendingAmount(), request.getIsRentPaid());
            CommonSuccessResponse response = new CommonSuccessResponse("Tenant rent details updated successfully", HttpStatus.OK.value(),"success");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            throw new RuntimeException("Error while updating tenant rent details");
        }
    }

}
