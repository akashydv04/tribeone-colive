package com.tribe.onecolive.controller.property_owner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.property_owner.PropertyOwnerTransactionResponse;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.util.Utils;


@Service
public class PropertyOwnerTransactionService {

    @Autowired
    private PropertyOwnerTransactionRepository transactionRepository;

    @Autowired
    UserRepository userRepository;

    public PropertyOwnerTransactionResponse getTransactionById() {
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        Long id = user.getId();
        return transactionRepository.findById(id).orElse(null);
    }
    
}
