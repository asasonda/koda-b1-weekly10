package com.koda.kodaweekly9.auth.security;

import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import com.koda.kodaweekly9.auth.models.AppUser;

import lombok.Getter;

@Getter
public class AppUserPrincipal extends User {
    private final Long userId;
    private final List<String> roleName;

    public AppUserPrincipal(AppUser user){
        super(
            user.getEmail(), 
            user.getPassword(), 
            Boolean.TRUE.equals(user.getIsActive()), 
            true, 
            true, 
            true, 
            user.roleName().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_"+ role))
                .toList()
        );

        this.userId = user.getId();
        this.roleName = user.roleName();
    }
}
