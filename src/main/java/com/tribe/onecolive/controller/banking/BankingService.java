package com.tribe.onecolive.controller.banking;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.banking.AddBankRequest;
import com.tribe.onecolive.model.banking.BankDetailsDB;
import com.tribe.onecolive.model.banking.BankDetailsResponse;
import com.tribe.onecolive.model.banking.BankDetailsResponse.BankDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.util.Utils;

@Service
public class BankingService {

    @Autowired
    private BankingRepository bankingRepository;

    @Autowired
    private UserRepository userRepository;

    public BankDetailsResponse addBankDetails(AddBankRequest bankDetailsRequest) {
        try {
            // Validate input
            if (bankDetailsRequest.getBankName() == null || bankDetailsRequest.getBankName().isEmpty() ||
                bankDetailsRequest.getAccountNumber() == null || bankDetailsRequest.getAccountNumber().isEmpty()) {
                return new BankDetailsResponse(400, "Bad Request", "Bank name and account number must not be empty", null);
            }

            // Check if bank details already exist
            BankDetailsDB existingBankDetails = bankingRepository.findByAccountNumber(bankDetailsRequest.getAccountNumber());
            if (existingBankDetails != null) {
                return new BankDetailsResponse(409, "Conflict", "Bank details already exist", null);
            }

            User user = Utils.getCurrentAuthenticatedUser(userRepository);
            // Add new bank details
            BankDetailsDB newBankDetails = new BankDetailsDB(
                bankDetailsRequest.getBankName(),
                bankDetailsRequest.getAccountNumber(),
                bankDetailsRequest.getIfscCode(),
                user
            );
            
            bankingRepository.save(newBankDetails);

            BankDetails bankDetails = new BankDetails(
                newBankDetails.getBankName(),
                newBankDetails.getAccountNumber(),
                newBankDetails.getIfscCode()
            );

            return new BankDetailsResponse(201, "Created", "Bank details added successfully", bankDetails);
        } catch (Exception e) {
            return new BankDetailsResponse(500, "Internal Server Error", "An error occurred while processing the request", null);
        }
    }

    public BankDetailsResponse getBankDetailsForCurrentUser() {
        try {
            User user = Utils.getCurrentAuthenticatedUser(userRepository);
            BankDetailsDB bankDetailsDB = bankingRepository.findByOwnerUser(user);
            if (bankDetailsDB == null) {
                return new BankDetailsResponse(404, "Not Found", "No bank details found for the current user", null);
            }

            BankDetails bankDetails = new BankDetails(
                bankDetailsDB.getBankName(),
                bankDetailsDB.getAccountNumber(),
                bankDetailsDB.getIfscCode()
            );

            return new BankDetailsResponse(200, "OK", "Bank details retrieved successfully", bankDetails);
        } catch (Exception e) {
            return new BankDetailsResponse(500, "Internal Server Error", "An error occurred while processing the request", null);
        }
    }

    public BankDetailsResponse editBankDetails(AddBankRequest bankDetailsRequest) {
        try {
            // Validate input
            if (bankDetailsRequest.getBankName() == null || bankDetailsRequest.getBankName().isEmpty() ||
                bankDetailsRequest.getAccountNumber() == null || bankDetailsRequest.getAccountNumber().isEmpty()) {
                return new BankDetailsResponse(400, "Bad Request", "Bank name and account number must not be empty", null);
            }

            User user = Utils.getCurrentAuthenticatedUser(userRepository);
            BankDetailsDB existingBankDetails = bankingRepository.findByOwnerUser(user);
            if (existingBankDetails == null) {
                return new BankDetailsResponse(404, "Not Found", "No bank details found for the current user", null);
            }

            existingBankDetails.setBankName(bankDetailsRequest.getBankName());
            existingBankDetails.setAccountNumber(bankDetailsRequest.getAccountNumber());
            existingBankDetails.setIfscCode(bankDetailsRequest.getIfscCode());
            bankingRepository.save(existingBankDetails);

            BankDetails bankDetails = new BankDetails(
                existingBankDetails.getBankName(),
                existingBankDetails.getAccountNumber(),
                existingBankDetails.getIfscCode()
            );

            return new BankDetailsResponse(200, "OK", "Bank details updated successfully", bankDetails);
        } catch (Exception e) {
            return new BankDetailsResponse(500, "Internal Server Error", "An error occurred while processing the request", null);
        }
    }
}
