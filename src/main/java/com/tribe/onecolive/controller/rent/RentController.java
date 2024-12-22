package com.tribe.onecolive.controller.rent;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tribe.onecolive.model.rent.Rent;
import com.tribe.onecolive.model.rent.RentRequestDTO;
import com.tribe.onecolive.service.rent.RentService;

import java.util.List;

@RestController
@RequestMapping("/api/rent")
public class RentController {
    @Autowired
    private RentService rentService;

    @PostMapping
    public ResponseEntity<Rent> addRent(@RequestBody RentRequestDTO request) {
        Rent rent = rentService.addRent(request);
        return new ResponseEntity<>(rent, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Rent> updateRent(@PathVariable Long id, @RequestBody Rent rent) {
        return ResponseEntity.ok(rentService.updateRent(id, rent));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRent(@PathVariable Long id) {
        rentService.deleteRent(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tenant/{tenantId}")
    public ResponseEntity<List<Rent>> getRentByTenant(@PathVariable Long tenantId) {
        return ResponseEntity.ok(rentService.getRentByTenant(tenantId));
    }
}

