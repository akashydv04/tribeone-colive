package com.tribe.onecolive.controller.banking;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.tribe.onecolive.model.banking.AddBankRequest;
import com.tribe.onecolive.model.banking.BankDetailsResponse;

@RestController
@RequestMapping("/api/bank")
public class BankingController {

    @Autowired
    private BankingService bankingService;

    @PostMapping("/add")
    public ResponseEntity<BankDetailsResponse> addBankDetails(@RequestBody AddBankRequest bankDetails) {
        BankDetailsResponse bDetails = bankingService.addBankDetails(bankDetails);
        return ResponseEntity.ok(bDetails);
    }

    @GetMapping("/details")
    public ResponseEntity<BankDetailsResponse> getBankDetailsForCurrentUser() {
        BankDetailsResponse bDetails = bankingService.getBankDetailsForCurrentUser();
        return ResponseEntity.status(bDetails.getStatusCode()).body(bDetails);
    }

    @PutMapping("/edit")
    public ResponseEntity<BankDetailsResponse> editBankDetails(@RequestBody AddBankRequest bankDetails) {
        BankDetailsResponse bDetails = bankingService.editBankDetails(bankDetails);
        return ResponseEntity.status(bDetails.getStatusCode()).body(bDetails);
    }
}
