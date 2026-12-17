package com.keshavnest.keshavnest.controller.property_owner;

import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.model.property_owner.PropertyOwnerTransactionDetails;
import com.keshavnest.keshavnest.repository.UserRepository;
import com.keshavnest.keshavnest.util.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PropertyOwnerTransactionService {

  @Autowired private PropertyOwnerTransactionRepository transactionRepository;

  @Autowired UserRepository userRepository;

  public PropertyOwnerTransactionDetails getTransactionById() {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    Long id = user.getId();
    return transactionRepository.findById(id).orElse(null);
  }
}
