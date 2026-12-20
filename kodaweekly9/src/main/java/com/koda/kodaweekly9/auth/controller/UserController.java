package com.koda.kodaweekly9.auth.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodaweekly9.auth.dto.ChangeActiveRequest;
import com.koda.kodaweekly9.auth.dto.CreateUserRequest;
import com.koda.kodaweekly9.auth.dto.UpdateUserRequest;
import com.koda.kodaweekly9.auth.dto.AssignRoleRequest.addRoleRequest;
import com.koda.kodaweekly9.auth.dto.AssignRoleRequest.replaceRolesRequest;
import com.koda.kodaweekly9.auth.dto.auth.UserResponse;
import com.koda.kodaweekly9.auth.service.UserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    private final UserService service;

    @GetMapping
    public ResponseEntity<List<UserResponse>> findAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> findById(@PathVariable("id") long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        var response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(
            @PathVariable long id,
            @Valid @RequestBody UpdateUserRequest request) {

        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/active")
    public ResponseEntity<UserResponse> changeActive(
            @PathVariable long id,
            @Valid @RequestBody ChangeActiveRequest request) {

        return ResponseEntity.ok(service.changeActive(id, request.active()));
    }

    @PostMapping("/{id}/roles")
    public ResponseEntity<UserResponse> addRole(
        @PathVariable("id") long id,
        @Valid @RequestBody addRoleRequest request) {
        
        return ResponseEntity.ok(service.addRole(id, request.roleName()));
    }

    @PutMapping("/{id}/roles")
    public ResponseEntity<UserResponse> replaceRoles(
        @PathVariable("id") long id,
        @Valid @RequestBody replaceRolesRequest request) {
        
        return ResponseEntity.ok(service.replaceRoles(id, request.roles()));
    }
    
}
