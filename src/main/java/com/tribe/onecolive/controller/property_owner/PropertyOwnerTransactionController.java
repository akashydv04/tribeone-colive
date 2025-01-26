package com.tribe.onecolive.controller.property_owner;

/*************  ✨ Codeium Command 🌟  *************/
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tribe.onecolive.model.property_owner.PropertyOwnerTransactionDetails;


@RestController
public class PropertyOwnerTransactionController {
    
    @Autowired
    private PropertyOwnerTransactionService service;
    
    @GetMapping("/property-owner/transaction")
    public ResponseEntity<PropertyOwnerTransactionDetails> getTransaction() {
        return ResponseEntity.ok(service.getTransactionById());
    }

    
}
