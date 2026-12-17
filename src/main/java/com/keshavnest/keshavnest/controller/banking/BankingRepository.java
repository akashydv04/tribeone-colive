package com.keshavnest.keshavnest.controller.banking;

import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.model.banking.BankDetailsDB;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BankingRepository extends JpaRepository<BankDetailsDB, Long> {
  BankDetailsDB findByAccountNumber(String accountNumber);

  BankDetailsDB findByOwnerUser(User ownerUser);
}
