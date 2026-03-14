package com.hutech.phuc.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hutech.phuc.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
