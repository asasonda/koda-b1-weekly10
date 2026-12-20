package com.koda.kodaweekly9.auth.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.koda.kodaweekly9.auth.models.UserRole;

public interface UserRoleRespository extends JpaRepository<UserRole, UserRole.UserRoleId> {
    List<UserRole> findAllByUser_Id(long userId);
    boolean existsByUser_IdAndRole_Id(long userId, long roleId);
    void deleteAllByUser_Id(long userId);
}
