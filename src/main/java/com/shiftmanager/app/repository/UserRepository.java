package com.shiftmanager.app.repository;

import com.shiftmanager.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Spring Boot automatically writes the SQL to find a user by their username!
    Optional<User> findByUsername(String username);
}