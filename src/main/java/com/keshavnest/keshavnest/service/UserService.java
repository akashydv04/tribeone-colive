package com.keshavnest.keshavnest.service;

import com.keshavnest.keshavnest.exception.InvalidCredentialsException;
import com.keshavnest.keshavnest.exception.UserAlreadyExistsException;
import com.keshavnest.keshavnest.model.UpdateUserProfileDto;
import com.keshavnest.keshavnest.model.User;
import com.keshavnest.keshavnest.model.UserProfileDto;
import com.keshavnest.keshavnest.model.userinfo.UserInfo;
import com.keshavnest.keshavnest.repository.UserRepository;
import com.keshavnest.keshavnest.util.Utils;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  @Autowired private UserRepository userRepository;

  private final PasswordEncoder passwordEncoder;

  public UserService(PasswordEncoder passwordEncoder) {
    this.passwordEncoder = passwordEncoder;
  }

  public User saveUser(User user) {
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    return userRepository.save(user);
  }

  public List<User> getAllUsers() {
    return userRepository.findAll();
  }

  public Optional<User> getUserById(Long id) {
    return userRepository.findById(id);
  }

  public UserProfileDto updateProfile(Long userId, UpdateUserProfileDto updateProfileDto) {
    User user = userRepository.findById(userId)
        .orElseThrow(() -> new com.tribe.onecolive.exception.UserNotFoundException(
            "User not found with id " + userId));

    if (updateProfileDto.getFullName() != null) {
      user.setName(updateProfileDto.getFullName());
    }
    if (updateProfileDto.getNickname() != null) {
      user.setNickname(updateProfileDto.getNickname());
    }
    if (updateProfileDto.getDateOfBirth() != null) {
      user.setDateOfBirth(updateProfileDto.getDateOfBirth());
    }
    if (updateProfileDto.getEmail() != null && !updateProfileDto.getEmail().equals(user.getEmail())) {
      userRepository.findByEmail(updateProfileDto.getEmail()).ifPresent(existing -> {
        throw new IllegalArgumentException("Email already exists");
      });
      user.setEmail(updateProfileDto.getEmail());
    }
    if (updateProfileDto.getMobileNumber() != null
        && !updateProfileDto.getMobileNumber().equals(user.getMobileNumber())) {
      userRepository.findByMobileNumber(updateProfileDto.getMobileNumber()).ifPresent(existing -> {
        throw new IllegalArgumentException("Mobile number already exists");
      });
      user.setMobileNumber(updateProfileDto.getMobileNumber());
    }
    if (updateProfileDto.getGender() != null) {
      user.setGender(updateProfileDto.getGender());
    }
    if (updateProfileDto.getRole() != null) {
      user.setRoles(updateProfileDto.getRole());
    }
    if (updateProfileDto.getProfileImage() != null) {
      user.setProfileImage(updateProfileDto.getProfileImage());
    }
    user.setNewUser(false);
    User savedUser = userRepository.save(user);
    return new UserProfileDto(
        savedUser.getId(), savedUser.getName(), savedUser.getNickname(),
        savedUser.getDateOfBirth(), savedUser.getEmail(), savedUser.getMobileNumber(),
        savedUser.getGender(), savedUser.getLoggedInRole(), savedUser.getProfileImage());
  }

  public void deleteUser(Long id) {
    userRepository.deleteById(id);
  }

  public boolean isEmailOrMobileTaken(String email, String mobileNumber) {
    if (email != null) {
      if (userRepository.findByEmail(email).isPresent()) {
        return true;
      }
    }
    if (mobileNumber != null) {
      if (userRepository.findByMobileNumber(mobileNumber).isPresent()) {
        return true;
      }
    }
    return false;
  }

  public Optional<User> authenticate(String emailOrMobile, String password) {
    Optional<User> user = userRepository.findByEmail(emailOrMobile);
    if (user.isEmpty()) {
      user = userRepository.findByMobileNumber(emailOrMobile);
    }
    // if (user.isPresent() && passwordEncoder.matches(password, user.get().getPassword())) {
    if (user.isPresent() && password.equalsIgnoreCase(user.get().getPassword())) {

      return user;
    }
    return Optional.empty();
  }

  public void checkIfUserAlreadyExists(String email, String mobileNumber) {
    if (isEmailOrMobileTaken(email, mobileNumber)) {
      throw new UserAlreadyExistsException("Email or mobile number already registered");
    }
  }

  public User authenticateUser(String emailOrMobile, String password) {
    Optional<User> user = authenticate(emailOrMobile, password);
    if (user.isPresent()) {
      return user.get();
    } else {
      throw new InvalidCredentialsException("Invalid credentials");
    }
  }

  public User updateUserProfile(UpdateUserProfileDto updateUserProfileDto) {
    // Get the currently authenticated user
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String username = authentication.getName(); // Assuming email is used for username

    User user =
        userRepository
            .findByEmail(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

    // Update the user's profile fields
    if (updateUserProfileDto.getFullName() != null) {
      user.setName(updateUserProfileDto.getFullName());
    }
    if (updateUserProfileDto.getNickname() != null) {
      user.setNickname(updateUserProfileDto.getNickname());
    }
    if (updateUserProfileDto.getDateOfBirth() != null) {
      user.setDateOfBirth(updateUserProfileDto.getDateOfBirth());
    }
    if (updateUserProfileDto.getEmail() != null
        && !updateUserProfileDto.getEmail().equals(user.getEmail())) {
      if (userRepository.findByEmail(updateUserProfileDto.getEmail()).isPresent()) {
        throw new RuntimeException("Email already exists");
      }
      user.setEmail(updateUserProfileDto.getEmail());
    }
    if (updateUserProfileDto.getMobileNumber() != null
        && !updateUserProfileDto.getMobileNumber().equals(user.getMobileNumber())) {
      if (userRepository.findByMobileNumber(updateUserProfileDto.getMobileNumber()).isPresent()) {
        throw new RuntimeException("Mobile number already exists");
      }
      user.setMobileNumber(updateUserProfileDto.getMobileNumber());
    }
    if (updateUserProfileDto.getGender() != null) {
      user.setGender(updateUserProfileDto.getGender());
    }
    if (updateUserProfileDto.getRole() != null) {
      user.setRoles(
          updateUserProfileDto.getRole()); // Assuming you store the selected role in a single field
    }
    if (updateUserProfileDto.getProfileImage() != null) {
      user.setProfileImage(updateUserProfileDto.getProfileImage());
    }
    user.setNewUser(false);

    // Save updated user
    return userRepository.save(user);
  }

  public UserProfileDto getUserProfile() {
    // Try to find user by email first, then by mobile number
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String username = authentication.getName();
    User user =
        userRepository
            .findByEmail(username)
            .or(() -> userRepository.findByMobileNumber(username))
            .orElseThrow(() -> new RuntimeException("User not found"));

    // Map the User entity to UserProfileDto
    return new UserProfileDto(
        user.getId(),
        user.getName(), // Assuming user.getName() returns the full name
        user.getNickname(), // Assuming there's a field for nickname in the User entity
        user.getDateOfBirth(), // Assuming user.getDateOfBirth() returns a Date object
        user.getEmail(),
        user.getMobileNumber(),
        user.getGender(), // Assuming user.getGender() returns gender
        user.getLoggedInRole(), // Assuming user.getLoggedInRole() returns the role
        user.getProfileImage() // Assuming user.getProfileImage() returns the profile image URL
        );
  }

  public UserInfo uploadImage(String image) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);
    user.setProfileImage(image);
    userRepository.save(user);
    UserInfo userInfo = new UserInfo(user);
    return userInfo;
  }
}
