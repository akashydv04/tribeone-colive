package com.tribe.onecolive.model.banking;

public class BankDetailsResponse {

    private int statusCode;
    private String status;
    private String responseMessage;
    private BankDetails bankDetails;

    public BankDetailsResponse(int statusCode, String status, String responseMessage, BankDetails bankDetails) {
        this.statusCode = statusCode;
        this.status = status;
        this.responseMessage = responseMessage;
        this.bankDetails = bankDetails;
    }

    // Getters and Setters
    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }

    public BankDetails getBankDetails() {
        return bankDetails;
    }

    public void setBankDetails(BankDetails bankDetails) {
        this.bankDetails = bankDetails;
    }

    public static class BankDetails {
        private String bankName;
        private String accountNumber;
        private String ifscCode;

        public BankDetails(String bankName, String accountNumber, String ifscCode) {
            this.bankName = bankName;
            this.accountNumber = accountNumber;
            this.ifscCode = ifscCode;
        }

        // Getters and Setters
        public String getBankName() {
            return bankName;
        }

        public void setBankName(String bankName) {
            this.bankName = bankName;
        }

        public String getAccountNumber() {
            return accountNumber;
        }

        public void setAccountNumber(String accountNumber) {
            this.accountNumber = accountNumber;
        }

        public String getIfscCode() {
            return ifscCode;
        }

        public void setIfscCode(String ifscCode) {
            this.ifscCode = ifscCode;
        }
    }
}