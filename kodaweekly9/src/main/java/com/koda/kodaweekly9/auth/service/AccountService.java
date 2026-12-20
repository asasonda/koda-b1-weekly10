package com.koda.kodaweekly9.auth.service;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaweekly9.auth.dto.auth.RegisterRequest;
import com.koda.kodaweekly9.auth.dto.auth.UserResponse;
import com.koda.kodaweekly9.auth.exception.RoleNotFoundException;
import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.auth.models.UserRole;
import com.koda.kodaweekly9.auth.repository.AppUserRepository;
import com.koda.kodaweekly9.auth.repository.RoleRepository;
import com.koda.kodaweekly9.auth.repository.UserRoleRespository;
import com.koda.kodaweekly9.auth.security.AppUserPrincipal;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService implements UserDetailsService {
    private final AppUserRepository repository;
    private final RoleRepository roles;
    private final UserRoleRespository userRoleRespository;

    private String normalize(String email){
        return email.strip().toLowerCase(Locale.ROOT);
    }

    @Transactional
    public UserResponse createUser(RegisterRequest request, String hash){
        var requester = roles.findByName("REQUESTER")
            .orElseThrow(() -> new RoleNotFoundException("Role Requester tidak ditemukan"));
        
        var employeeNumber = "EMP-" + System.currentTimeMillis();
        var account = new AppUser(
            request.userName(), 
            employeeNumber, 
            request.fullName(), 
            request.email(), 
            request.phone(), 
            hash);

        var saved = repository.saveAndFlush(account);
        var userRole = new UserRole(saved, requester);
        userRoleRespository.save(userRole);
        saved.getUserRoles().add(userRole);

        return UserResponse.from(saved);
    }


    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email){
        var account = repository.findByEmail(normalize(email))
                .orElseThrow(() -> new UsernameNotFoundException("Email dan password tidak valid"));

        return new AppUserPrincipal(account);
    }

    @Transactional(readOnly = true)
    public Optional<UserResponse> findActive(long id) {
        return repository.findByIdAndIsActiveTrue(id)
                .map(UserResponse::from);
    }
}
