package com.koda.kodaweekly9.auth.dto.auth;

import java.time.OffsetDateTime;
import java.util.List;

import com.koda.kodaweekly9.auth.models.AppUser;

public record UserResponse(
    long id,
    String userName,
    String employeeNumber,
    String fullName,
    String email,
    String phone,
    Boolean isActive,
    List<String> roles,
    OffsetDateTime createdAt
) {
    public static UserResponse from(AppUser user){
        return new UserResponse(
            user.getId(), 
            user.getUserName(), 
            user.getEmployeeNumber(), 
            user.getFullName(), 
            user.getEmail(), 
            user.getPhone(), 
            user.getIsActive(), 
            user.roleName(), 
            user.getCreatedAt()
        );
    }
}
