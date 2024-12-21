package com.tribe.onecolive.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.tenant.response.TenantDetails;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.repository.tenant.TenantRepository;

public class Utils {
    public static User getCurrentAuthenticatedUser(UserRepository userRepository) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName(); // Assuming username is used for identifying the user

        return userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public static TenantDetails getTenantDetails(TenantRepository tenantDetailsRepository, String email,
        String mobileNumber) {
            return tenantDetailsRepository.findByEmail(email).orElseGet(() -> {
                return tenantDetailsRepository.findByMobileNumber(mobileNumber).orElseThrow(() -> new RuntimeException("Tenant not found"));
            });
    }
}
