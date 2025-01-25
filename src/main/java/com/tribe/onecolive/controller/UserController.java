// UserController.java
package com.tribe.onecolive.controller;

import com.tribe.onecolive.controller.banking.BankingService;
import com.tribe.onecolive.exception.UserNotFoundException;
import com.tribe.onecolive.model.ImageUrlRequest;
import com.tribe.onecolive.model.UpdateUserProfileDto;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.model.UserProfileDto;
import com.tribe.onecolive.model.banking.BankDetailsResponse;
import com.tribe.onecolive.model.userinfo.UserInfo;
import com.tribe.onecolive.repository.UserRepository;
import com.tribe.onecolive.service.UserService;
import com.tribe.onecolive.util.Utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BankingService bankingService;

    @PostMapping("/register")
    public ResponseEntity<String> registerUser(@RequestBody User user) {
        if(user.getName() == null || user.getName().isEmpty()){
            return new ResponseEntity<>("Username should not be null or empty.", HttpStatus.BAD_REQUEST);
        }
        if((user.getEmail() == null || user.getEmail().isEmpty()) && (user.getMobileNumber() == null || user.getMobileNumber().isEmpty())){
            return new ResponseEntity<>("Email or Mobile number should not be both null or empty.", HttpStatus.BAD_REQUEST);
        }
        if (user.getEmail() != null && !user.getEmail().isEmpty() && userService.isEmailOrMobileTaken(user.getEmail(), null)) {
            return new ResponseEntity<>(user.getEmail() + " is already registered", HttpStatus.BAD_REQUEST);
        }
        else{
            if(user.getEmail() != null && user.getEmail().isEmpty()){
                user.setEmail(null);
            }
        }
        if (user.getMobileNumber() != null && !user.getMobileNumber().isEmpty() && userService.isEmailOrMobileTaken(null, user.getMobileNumber())) {
            return new ResponseEntity<>(user.getMobileNumber() + " is already registered", HttpStatus.BAD_REQUEST);
        }
        else{
            if(user.getMobileNumber() != null && user.getMobileNumber().isEmpty()){
                user.setMobileNumber(null);
            }
        }
        user.setNewUser(true);
        User savedUser = userService.saveUser(user);
        return new ResponseEntity<>(savedUser.getName() + " registered successfully", HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
    @GetMapping("/userInfo")
    public ResponseEntity<UserInfo> getUserInfo() {
        User user = Utils.getCurrentAuthenticatedUser(userRepository);
        BankDetailsResponse bankDetailsResponse = bankingService.getBankDetailsForCurrentUser();
        UserInfo userInfo = new UserInfo(user);
        if (bankDetailsResponse.getBankDetails() != null) {
            userInfo.setBankDetails(bankDetailsResponse.getBankDetails());
        }
        return ResponseEntity.ok(userInfo);
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        userService.getUserById(id).orElseThrow(() -> new UserNotFoundException("User not found with id " + id));
        user.setId(id);
        User updatedUser = userService.saveUser(user);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.getUserById(id).orElseThrow(() -> new UserNotFoundException("User not found with id " + id));
        userService.deleteUser(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/profile")
    public ResponseEntity<User> updateUserProfile(@RequestBody UpdateUserProfileDto updateUserProfileDto) {
        User updatedUser = userService.updateUserProfile(updateUserProfileDto);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    @GetMapping("/user_profile")
    public ResponseEntity<UserProfileDto> getProfile() {

        // Load the user profile
        UserProfileDto userProfile = userService.getUserProfile();

        return ResponseEntity.ok(userProfile);
    }
    
    //upload api for user profile picture update
    @PutMapping("/upload")
public ResponseEntity<UserInfo> uploadProfileImage(@RequestBody ImageUrlRequest imageUrlRequest) {
    UserInfo userInfo = userService.uploadImage(imageUrlRequest.getImageUrl());
    return ResponseEntity.ok(userInfo);
}
}
