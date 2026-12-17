package com.tribe.onecolive.controller.property_owner;

import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property_owner.PropertyOwnerTransactionDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.util.Utils;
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
