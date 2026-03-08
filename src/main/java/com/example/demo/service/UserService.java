package com.example.demo.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;
import com.example.demo.repository.AuthRepository;

@Service
public class UserService {

    private final AuthRepository authRepository;

    @Autowired
    public UserService(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public User saveUser(User user) {
        try {
            return authRepository.save(user);
        } catch (Exception e) {
            return null;
        }
    }

    public Optional<User> findByEmail(String email) {
        return authRepository.findByEmail(email);
    }

    public Optional<User> findById(UUID id) {
        return authRepository.findById(id);
    }
}
