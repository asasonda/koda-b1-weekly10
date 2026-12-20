package com.koda.kodaweekly9.auth.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaweekly9.auth.models.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    // Optional<Role> findByCode(String code);
    Optional<Role> findByName(String name);
    boolean existsByCode(String code);
}
