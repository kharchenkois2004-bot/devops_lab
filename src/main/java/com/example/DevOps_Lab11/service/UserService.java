package com.example.DevOps_Lab11.service;

import com.example.DevOps_Lab11.exception.ResourceNotFoundException;
import com.example.DevOps_Lab11.exception.ValidationException;
import com.example.DevOps_Lab11.model.User;
import com.example.DevOps_Lab11.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));
    }

    @Transactional
    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new ValidationException("Username already exists: " + user.getUsername());
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new ValidationException("Email already exists: " + user.getEmail());
        }

        return userRepository.save(user);
    }

    @Transactional
    public User updateUser(Long id, User userDetails) {
        User user = getUserById(id);

        if (!user.getUsername().equals(userDetails.getUsername()) &&
                userRepository.existsByUsername(userDetails.getUsername())) {
            throw new ValidationException("Username already exists: " + userDetails.getUsername());
        }

        if (!user.getEmail().equals(userDetails.getEmail()) &&
                userRepository.existsByEmail(userDetails.getEmail())) {
            throw new ValidationException("Email already exists: " + userDetails.getEmail());
        }

        user.setUsername(userDetails.getUsername());
        user.setEmail(userDetails.getEmail());
        user.setFullName(userDetails.getFullName());
        user.setActive(userDetails.isActive());

        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    @Transactional
    public User patchUser(Long id, User partialUpdate) {
        User user = getUserById(id);

        if (partialUpdate.getUsername() != null) {
            if (!user.getUsername().equals(partialUpdate.getUsername()) &&
                    userRepository.existsByUsername(partialUpdate.getUsername())) {
                throw new ValidationException("Username already exists: " + partialUpdate.getUsername());
            }
            user.setUsername(partialUpdate.getUsername());
        }

        if (partialUpdate.getEmail() != null) {
            if (!user.getEmail().equals(partialUpdate.getEmail()) &&
                    userRepository.existsByEmail(partialUpdate.getEmail())) {
                throw new ValidationException("Email already exists: " + partialUpdate.getEmail());
            }
            user.setEmail(partialUpdate.getEmail());
        }

        if (partialUpdate.getFullName() != null) {
            user.setFullName(partialUpdate.getFullName());
        }

        return userRepository.save(user);
    }
}