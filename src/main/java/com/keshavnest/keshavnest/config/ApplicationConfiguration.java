package com.keshavnest.keshavnest.config;

import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.repository.UserRepository;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class ApplicationConfiguration {
  private final UserRepository userRepository;

  public ApplicationConfiguration(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @Bean
  UserDetailsService userDetailsService() {
    return username -> {
      // Try to find user by email first, then by mobile number
      Optional<User> user = userRepository.findByEmail(username);
      if (user.isEmpty()) {
        user = userRepository.findByMobileNumber(username);
      }
      if (user.isEmpty()) {
        throw new UsernameNotFoundException(
            "User not found with email or mobile number: " + username);
      }
      return user.get();
    };
  }

  @Bean
  BCryptPasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
    return config.getAuthenticationManager();
  }

  @Bean
    public AuthenticationProvider authenticationProvider() {
        // Using the modern constructor that takes UserDetailsService to avoid deprecated methods
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService());
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
}
