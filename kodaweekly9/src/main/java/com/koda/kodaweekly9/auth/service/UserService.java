package com.koda.kodaweekly9.auth.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaweekly9.auth.dto.CreateUserRequest;
import com.koda.kodaweekly9.auth.dto.UpdateUserRequest;
import com.koda.kodaweekly9.auth.dto.auth.UserResponse;
import com.koda.kodaweekly9.auth.exception.RoleNotFoundException;
import com.koda.kodaweekly9.auth.exception.UserNotFoundException;
import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.auth.models.UserRole;
import com.koda.kodaweekly9.auth.repository.AppUserRepository;
import com.koda.kodaweekly9.auth.repository.RoleRepository;
import com.koda.kodaweekly9.auth.repository.UserRoleRespository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    private final AppUserRepository repoUser;
    private final RoleRepository roleRepository;
    private final UserRoleRespository userRoleRespository;
    private final PasswordEncoder passwordEncoder;

    private String normalize(String email){
        return email.strip().toLowerCase(Locale.ROOT);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAll(){
        return repoUser.findAllWithRoles()
            .stream()
            .map(UserResponse::from)
            .sorted(Comparator.comparing(UserResponse::id))
            .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(long id){
        if(id <= 0){
            throw new IllegalArgumentException("Id harus positive");
        }

        var getId = repoUser.findById(id).orElseThrow(() -> new UserNotFoundException("User tidak ditemukan"));
        return UserResponse.from(getId);
    }

    @Transactional
    public UserResponse create(CreateUserRequest request){
        var email = normalize(request.email());
        if (repoUser.existsByEmail(email)) {
            throw new IllegalArgumentException("Email sudah digunakan");
        }

        if (repoUser.existsByUserName(request.userName())) {
            throw new IllegalArgumentException("Username sudah digunakan");
        }

        var requester = roleRepository.findByName("REQUESTER")
                .orElseThrow(() -> new RoleNotFoundException("Role REQUESTER tidak ditemukan"));

        var employeeNumber = "EMP-" + System.currentTimeMillis();
        var user = new AppUser(
                request.userName(),
                employeeNumber,
                request.fullName(),
                email,
                request.phone(),
                passwordEncoder.encode(request.password())
        );

        var saved = repoUser.saveAndFlush(user);

        var userRole = new UserRole(saved, requester);
        userRoleRespository.save(userRole);

        saved.getUserRoles().add(userRole);
        return UserResponse.from(saved);
    }

    @Transactional
    public UserResponse update(long id, UpdateUserRequest request){
        var user = repoUser.findWithRolesById(id)
                    .orElseThrow(() -> new UserNotFoundException("User tidak ditemukan"));
        
        var email = normalize(request.email());
        if(repoUser.existsByEmailAndIdNot(email, id)){
            throw new IllegalArgumentException("Email sudah digunakan");
        }

        if(repoUser.existsByUserNameAndIdNot(request.userName(), id)){
            throw new IllegalArgumentException("username sudah digunakan");
        }

        user.update(
            request.userName(), 
            request.fullName(), 
            email, 
            request.phone()
        );

        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse changeActive(long id, boolean active){
        var user = repoUser.findWithRolesById(id)
                .orElseThrow(() -> new UserNotFoundException("User tidak ditemukan"));
        
        user.changeActive(active);
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse addRole(long userId, String roleName) {
        var user = repoUser.findWithRolesById(userId)
                .orElseThrow(() -> new UserNotFoundException("User tidak ditemukan"));

        var role = roleRepository.findByName(roleName.strip().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new RoleNotFoundException( "Role tidak ditemukan"));

        boolean alreadyAssigned = user.getUserRoles()
                .stream()
                .anyMatch(ur -> ur.getRole().getId() == role.getId());

        if (alreadyAssigned) {
            throw new IllegalArgumentException("User sudah memiliki role tersebut");
        }

        var userRole = new UserRole(user, role);

        userRoleRespository.save(userRole);
        user.getUserRoles().add(userRole);

        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse replaceRoles(long userId, List<String> roleNames) {
        var user = repoUser.findWithRolesById(userId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User tidak ditemukan"
                ));

        if (roleNames == null || roleNames.isEmpty()) {
            throw new IllegalArgumentException(
                    "User harus memiliki minimal satu role"
            );
        }

        var newRoles = roleNames.stream()
                .map(name -> roleRepository.findByName(name.strip().toUpperCase(Locale.ROOT)
                ).orElseThrow(() -> new RoleNotFoundException(
                        "Role " + name + " tidak ditemukan"
                )))
                .distinct()
                .toList();

        var currentUserRoles = user.getUserRoles();

        userRoleRespository.deleteAll(currentUserRoles);
        currentUserRoles.clear();

        var newUserRoles = newRoles.stream()
                .map(role -> new UserRole(user, role))
                .toList();

        userRoleRespository.saveAll(newUserRoles);
        currentUserRoles.addAll(newUserRoles);

        return UserResponse.from(user);
    }
}
