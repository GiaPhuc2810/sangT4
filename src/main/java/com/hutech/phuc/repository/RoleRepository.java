package com.hutech.phuc.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hutech.phuc.model.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
}
