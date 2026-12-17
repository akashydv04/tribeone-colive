package com.keshavnest.keshavnest.controller.banking;

import com.keshavnest.keshavnest.model.banking.AddBankRequest;
import com.keshavnest.keshavnest.model.banking.BankDetailsResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Banking", description = "Bank account management endpoints")
@RestController
@RequestMapping("/api/bank")
public class BankingController {

  @Autowired private BankingService bankingService;

  @Operation(
      summary = "Add bank details",
      description = "Add bank account details for the current user")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Bank details added successfully",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = BankDetailsResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid bank details")
      })
  @PostMapping("/add")
  public ResponseEntity<BankDetailsResponse> addBankDetails(
      @RequestBody AddBankRequest bankDetails) {
    BankDetailsResponse bDetails = bankingService.addBankDetails(bankDetails);
    return ResponseEntity.ok(bDetails);
  }

  @Operation(
      summary = "Get bank details",
      description = "Retrieve bank account details for the current user")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Bank details retrieved successfully",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = BankDetailsResponse.class))),
        @ApiResponse(responseCode = "404", description = "Bank details not found")
      })
  @GetMapping("/details")
  public ResponseEntity<BankDetailsResponse> getBankDetailsForCurrentUser() {
    BankDetailsResponse bDetails = bankingService.getBankDetailsForCurrentUser();
    return ResponseEntity.status(bDetails.getStatusCode()).body(bDetails);
  }

  @Operation(
      summary = "Edit bank details",
      description = "Update bank account details for the current user")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Bank details updated successfully",
            content =
                @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = BankDetailsResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid bank details"),
        @ApiResponse(responseCode = "404", description = "Bank details not found")
      })
  @PutMapping("/edit")
  public ResponseEntity<BankDetailsResponse> editBankDetails(
      @RequestBody AddBankRequest bankDetails) {
    BankDetailsResponse bDetails = bankingService.editBankDetails(bankDetails);
    return ResponseEntity.status(bDetails.getStatusCode()).body(bDetails);
  }
}
