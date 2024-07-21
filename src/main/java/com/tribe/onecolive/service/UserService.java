package com.tribe.onecolive.service;

import com.tribe.onecolive.exception.InvalidCredentialsException;
import com.tribe.onecolive.exception.UserAlreadyExistsException;
import com.tribe.onecolive.model.User;
import com.tribe.onecolive.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User saveUser(User user) {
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
        return userRepository.findByEmail(email).isPresent()
                || userRepository.findByMobileNumber(mobileNumber).isPresent();
    }

    public Optional<User> authenticate(String emailOrMobile, String password) {
        Optional<User> user = userRepository.findByEmail(emailOrMobile);
        if (!user.isPresent()) {
            user = userRepository.findByMobileNumber(emailOrMobile);
        }
        return user.filter(u -> u.getPassword().equals(password));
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

}
