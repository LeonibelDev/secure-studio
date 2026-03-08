package com.example.demo.repository;

import com.example.demo.entity.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);

    @Override
    Optional<User> findById(UUID id);
}
