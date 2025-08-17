package com.tribe.onecolive.model.banking;

import com.tribe.onecolive.model.User;

import jakarta.persistence.*;

@Entity
@Table(name = "bank_details", indexes = {
    @Index(name = "idx_bank_owner_user", columnList = "owner_user_id"),
    @Index(name = "idx_bank_account_number", columnList = "account_number"),
    @Index(name = "idx_bank_ifsc_code", columnList = "ifsc_code")
})
public class BankDetailsDB {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bank_name", nullable = false)
    private String bankName;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    @Column(name = "ifsc_code", nullable = false)
    private String ifscCode;

    @ManyToOne
    @JoinColumn(name = "owner_user_id", nullable = false)
    private User ownerUser;

    // Default constructor
    public BankDetailsDB() {
    }

    // Constructor
    public BankDetailsDB(String bankName, String accountNumber, String ifscCode, User ownerUser) {
        this.bankName = bankName;
        this.accountNumber = accountNumber;
        this.ifscCode = ifscCode;
        this.ownerUser = ownerUser;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public User getOwnerUser() {
        return ownerUser;
    }

    public void setOwnerUser(User ownerUser) {
        this.ownerUser = ownerUser;
    }
}
