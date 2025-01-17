package com.tribe.onecolive.controller.banking;

import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.banking.BankDetailsDB;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankingRepository extends JpaRepository<BankDetailsDB, Long> {
    BankDetailsDB findByAccountNumber(String accountNumber);
    BankDetailsDB findByOwnerUser(User ownerUser);
}
