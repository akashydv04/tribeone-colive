package com.tribe.onecolive.controller.home;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api/home")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/tenant/dashboard/{tenantId}")
    public ResponseEntity<TenantDashboardResponse> getTenantDashboardDetails(@PathVariable Long tenantId) {
        try {
            TenantDashboardResponse tenantDashboardResponse = dashboardService.getTenantDashboardResponse(tenantId);
            return ResponseEntity.ok(tenantDashboardResponse);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    
}
