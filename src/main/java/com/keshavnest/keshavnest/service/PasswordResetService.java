package com.keshavnest.keshavnest.service;

import com.keshavnest.keshavnest.exception.UserNotFoundException;
import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.repository.PasswordResetTokenRepository;
import com.keshavnest.keshavnest.repository.UserRepository;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetService {

  private final UserRepository userRepository;
  private final PasswordResetTokenRepository tokenRepository;
  private final PasswordEncoder passwordEncoder;
  private final EmailService emailService;

  private final Map<String, String> otpStorage = new HashMap<>();

  public PasswordResetService(
      UserRepository userRepository,
      PasswordResetTokenRepository tokenRepository,
      PasswordEncoder passwordEncoder,
      EmailService emailService) {
    this.userRepository = userRepository;
    this.tokenRepository = tokenRepository;
    this.passwordEncoder = passwordEncoder;
    this.emailService = emailService;
  }

  public void requestPasswordReset(String email) {
    User user =
        userRepository
            .findByEmail(email)
            .orElseThrow(() -> new UserNotFoundException("User not found"));

    String otp = generateOtp();
    otpStorage.put(email, otp);

    emailService.sendPasswordResetOtp(user.getEmail(), otp);
  }

  public void resetPassword(String email, String otp, String newPassword) {
    String storedOtp = otpStorage.get(email);

    if (storedOtp == null || !storedOtp.equals(otp)) {
      throw new RuntimeException("Invalid OTP");
    }

    User user =
        userRepository
            .findByEmail(email)
            .orElseThrow(() -> new UserNotFoundException("User not found"));

    user.setPassword(passwordEncoder.encode(newPassword));
    userRepository.save(user);

    otpStorage.remove(email);
  }

  private String generateOtp() {
    Random random = new Random();
    return "%06d".formatted(random.nextInt(1000000));
  }
}
