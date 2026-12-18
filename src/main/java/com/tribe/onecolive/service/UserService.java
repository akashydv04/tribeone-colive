package com.tribe.onecolive.service;

import com.tribe.onecolive.controller.property.PropertyImageRepository;
import com.tribe.onecolive.exception.InvalidCredentialsException;
import com.tribe.onecolive.exception.UserAlreadyExistsException;
import com.tribe.onecolive.model.UpdateUserProfileDto;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.UserProfileDto;
import com.tribe.onecolive.model.property.PropertyImage;
import com.tribe.onecolive.model.userinfo.UserInfo;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.util.Utils;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class UserService {

  @Autowired private UserRepository userRepository;

  @Autowired(required = false)
  private PropertyImageRepository propertyImageRepository;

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
      String profileImgInput = updateUserProfileDto.getProfileImage().trim();
      byte[] resolvedBytes = null;

      // If client uploaded via /api/media-upload and passed /api/files/properties/image/{id}
      int idx = profileImgInput.indexOf("/api/files/properties/image/");
      if (idx != -1 && propertyImageRepository != null) {
        String idPart = profileImgInput.substring(idx + "/api/files/properties/image/".length());
        int qIdx = idPart.indexOf('?');
        if (qIdx != -1) {
          idPart = idPart.substring(0, qIdx);
        }
        try {
          Long imageId = Long.parseLong(idPart);
          Optional<PropertyImage> imgOpt = propertyImageRepository.findById(imageId);
          if (imgOpt.isPresent()
              && (imgOpt.get().getUserId() == null
                  || imgOpt.get().getUserId().equals(user.getId()))) {
            resolvedBytes = imgOpt.get().getImageData();
          }
        } catch (NumberFormatException ignored) {
          // Fall through to default handling
        }
      } else if (profileImgInput.startsWith("data:") && profileImgInput.contains(";base64,")) {
        try {
          String base64Part =
              profileImgInput.substring(profileImgInput.indexOf(";base64,") + ";base64,".length());
          resolvedBytes = Base64.getDecoder().decode(base64Part.replaceAll("\\s+", ""));
        } catch (IllegalArgumentException ignored) {
          // Fall through to default handling
        }
      }

      if (resolvedBytes != null && resolvedBytes.length > 0) {
        user.setProfileImage(resolvedBytes);
      } else if (!profileImgInput.endsWith("/api/files/profiles/user/" + user.getId())
          || user.getProfileImage() == null) {
        // Convert profile image string to bytes and store as BLOB in MySQL
        user.setProfileImage(
            updateUserProfileDto.getProfileImage().getBytes(StandardCharsets.UTF_8));
      }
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
    // profileImage is stored as BLOB (byte[]) in DB, return URL to fetch it
    String profileImageUrl =
        user.getProfileImage() != null
            ? "/api/files/profiles/user/" + user.getId()
            : null;

    return new UserProfileDto(
        user.getId(), // Assuming user.getName() returns the full name
        user.getName(),
        user.getNickname(), // Assuming there's a field for nickname in the User entity
        user.getDateOfBirth(), // Assuming user.getDateOfBirth() returns a Date object
        user.getEmail(),
        user.getMobileNumber(),
        user.getGender(), // Assuming user.getGender() returns gender
        user.getLoggedInRole(), // Assuming user.getLoggedInRole() returns the role
        profileImageUrl
        );
  }

  public UserInfo uploadImage(String image) {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);

    // Convert image URL string to bytes and store as BLOB in MySQL
    user.setProfileImage(image.getBytes(StandardCharsets.UTF_8));

    userRepository.save(user);
    UserInfo userInfo = new UserInfo(user);
    return userInfo;
  }

  /**
   * Upload profile image as BLOB to MySQL database for the current authenticated user
   */
  public User uploadProfileImageBlob(MultipartFile file) throws IOException {
    User user = Utils.getCurrentAuthenticatedUser(userRepository);

    // Convert MultipartFile to byte[] and store as BLOB
    byte[] imageBytes = file.getBytes();
    user.setProfileImage(imageBytes);

    return userRepository.save(user);
  }
}
