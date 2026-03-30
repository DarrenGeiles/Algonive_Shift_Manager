package com.shiftmanager.app.service;

import com.shiftmanager.app.model.User;
import com.shiftmanager.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public void saveUser(User user) {
        userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public void updateUserDetails(String username, User updatedData) {
        User user = userRepository.findByUsername(username).orElseThrow();
        user.setAddress(updatedData.getAddress());
        user.setEmail(updatedData.getEmail());
        user.setDesignation(updatedData.getDesignation());
        user.setPhoneNumber(updatedData.getPhoneNumber());
        userRepository.save(user);
    }

    public void updatePassword(String username, String newPassword) {
        User user = userRepository.findByUsername(username).orElseThrow();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}