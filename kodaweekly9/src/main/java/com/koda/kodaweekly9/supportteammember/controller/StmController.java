package com.koda.kodaweekly9.supportteammember.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.koda.kodaweekly9.auth.dto.ChangeActiveRequest;
import com.koda.kodaweekly9.common.dto.PageResponse;
import com.koda.kodaweekly9.supportteammember.dto.STMRequest.CreateStmRequest;
import com.koda.kodaweekly9.supportteammember.dto.STMRequest.UpdateMemberRoleRequest;
import com.koda.kodaweekly9.supportteammember.dto.STMRequest.UpdateStmRequest;
import com.koda.kodaweekly9.supportteammember.dto.StmResponse.SupportTeamMemberResponse;
import com.koda.kodaweekly9.supportteammember.service.SupportTeamMemberService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/api/v1/support-team-member")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class StmController {
    private final SupportTeamMemberService service;

    @GetMapping
    public ResponseEntity<PageResponse<SupportTeamMemberResponse>> findAll(
        @RequestParam long supportTeamId,
        @RequestParam(required = false) String memberRole,
        @RequestParam(required = false) Boolean isActive,
        @RequestParam(required = false) Long userId,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "joinedAt") String sortBy,
        @RequestParam(defaultValue = "DESC") String direction
    ) {
        return ResponseEntity.ok(service.findAll(
            supportTeamId, 
            memberRole, 
            isActive, 
            userId, 
            page, 
            size, 
            sortBy, 
            direction)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupportTeamMemberResponse> findById(
            @PathVariable long id
    ) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<SupportTeamMemberResponse> create(@Valid @RequestBody CreateStmRequest request) {
        var create = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(create);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupportTeamMemberResponse> update(
            @PathVariable long id,
            @Valid @RequestBody UpdateStmRequest request
    ) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/active")
    public ResponseEntity<SupportTeamMemberResponse> changeActive(
            @PathVariable Long id,
            @Valid @RequestBody ChangeActiveRequest request
    ){
        return ResponseEntity.ok(service.changeActive(id, request));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<SupportTeamMemberResponse> updateMemberRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateMemberRoleRequest request
    ) {
        return ResponseEntity.ok(service.updateMemberRole(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
