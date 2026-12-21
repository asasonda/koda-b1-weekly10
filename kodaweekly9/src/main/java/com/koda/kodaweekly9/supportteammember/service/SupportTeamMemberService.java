package com.koda.kodaweekly9.supportteammember.service;

import java.util.Set;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.koda.kodaweekly9.auth.dto.ChangeActiveRequest;
import com.koda.kodaweekly9.auth.repository.AppUserRepository;
import com.koda.kodaweekly9.common.dto.PageResponse;
import com.koda.kodaweekly9.supportteam.repository.SupportTeamRepository;
import com.koda.kodaweekly9.supportteammember.dto.STMRequest.CreateStmRequest;
import com.koda.kodaweekly9.supportteammember.dto.STMRequest.UpdateMemberRoleRequest;
import com.koda.kodaweekly9.supportteammember.dto.STMRequest.UpdateStmRequest;
import com.koda.kodaweekly9.supportteammember.dto.StmResponse.SupportTeamMemberResponse;
import com.koda.kodaweekly9.supportteammember.exception.StmNotFoundException;
import com.koda.kodaweekly9.supportteammember.models.SupportTeamMember;
import com.koda.kodaweekly9.supportteammember.repository.SupportTeamMemberRepository;
import com.koda.kodaweekly9.ticket.exception.DuplicateException;
import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupportTeamMemberService {
    private final SupportTeamMemberRepository repo;
    private final AppUserRepository userRepo;
    private final SupportTeamRepository supportTeamRepo;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
        "id",
        "memberRole",
        "isActive",
        "joinedAt",
        "updatedAt"
    );
    
    @Transactional(readOnly = true)
    public PageResponse<SupportTeamMemberResponse> findAll(
        long supportTeamId,
        String memberRole,
        Boolean isActive,
        Long userId,
        int page,
        int size,
        String sortBy,
        String direction
    ){
        if(page < 0){
            throw new InvalidRequestException("Page tidak boleh negative");
        }

        if(size < 1 || size > 100){
            throw new InvalidRequestException("Size harus di antara 1 - 100");
        }

        if(!ALLOWED_SORT_FIELDS.contains(sortBy)){
            throw new InvalidRequestException("Field sorting tidak valid");
        }

        Sort.Direction sortDirection;
        try {
            sortDirection = Sort.Direction.fromString(direction);
        } catch (Exception e) {
            throw new InvalidRequestException("Direction harus ASC dan Desc");
        }

        var sort = Sort.by(sortDirection, sortBy)
            .and(Sort.by(Sort.Direction.ASC, "id"));

        var pageable = PageRequest.of(page, size, sort);
        var result = repo.findByFiltered(
            supportTeamId, 
            memberRole, 
            isActive, 
            userId, 
            pageable
        ).map(SupportTeamMemberResponse::from);

        return PageResponse.from(result);
    }

    @Transactional(readOnly = true)
    public SupportTeamMemberResponse findById(long id) {
        var member = repo.findById(id)
            .orElseThrow(() -> new StmNotFoundException("Support team member tidak ditemukan"
            ));
        return SupportTeamMemberResponse.from(member);
    }

    @Transactional
    public SupportTeamMemberResponse create(CreateStmRequest request){
        var supportTeam = supportTeamRepo.findById(request.supportTeamId())
            .orElseThrow(() -> new StmNotFoundException("Support Team tidak ditemukan"));

        var user = userRepo.findById(request.userId())
            .orElseThrow(() -> new StmNotFoundException("User tidak ditemukan"));

        var roles = user.roleName();
        if (!roles.contains("AGENT") && !roles.contains("SUPERVISOR")) {
            throw new InvalidRequestException(
                "Hanya AGENT dan SUPERVISOR yang boleh menjadi anggota Support Team"
            );
        }

        if (!Boolean.TRUE.equals(user.getIsActive())) {
            throw new InvalidRequestException("User tidak aktif");
        }
        
        if (!Boolean.TRUE.equals(supportTeam.getIsActive())) {
            throw new InvalidRequestException("Support Team tidak aktif");
        }
        
        if(repo.existsBySupportTeam_IdAndUser_Id(request.supportTeamId(), request.userId())){
            throw new DuplicateException("Conflic!, Data sudah tersedia");
        }

        var member = new SupportTeamMember(
            supportTeam, 
            user, 
            request.memberRole()
        );

        repo.save(member);
        return SupportTeamMemberResponse.from(member);
    }

    @Transactional
    public SupportTeamMemberResponse update(long id, UpdateStmRequest request) {

        var member = repo.findById(id)
                .orElseThrow(() -> new StmNotFoundException("Support team member tidak ditemukan"));

        var supportTeam = supportTeamRepo.findById(
                request.supportTeamId())
                .orElseThrow(() -> new StmNotFoundException("Support team tidak ditemukan"));

        var user = userRepo.findById(request.userId())
                .orElseThrow(() -> new StmNotFoundException("User tidak ditemukan"));

        boolean existingMember = repo.existsBySupportTeam_IdAndUser_Id(request.supportTeamId(),request.userId());
        if (existingMember) {
            throw new DuplicateException("User sudah terdaftar pada support team ini");
        }

        member.updated(
                supportTeam,
                user,
                request.memberRole()
        );
        
        return SupportTeamMemberResponse.from(member);
    }

    @Transactional
    public SupportTeamMemberResponse changeActive(long id, ChangeActiveRequest request) {

        var member = repo.findById(id)
                .orElseThrow(() -> new StmNotFoundException("Support team member tidak ditemukan"));

        member.changeActiveMember(request.active());
        return SupportTeamMemberResponse.from(member);
    }

    @Transactional
    public SupportTeamMemberResponse updateMemberRole(long id, UpdateMemberRoleRequest request
    ) {
        var member = repo.findById(id)
            .orElseThrow(() -> new StmNotFoundException("Support team member tidak ditemukan"));

        member.updated(
            member.getSupportTeam(),
            member.getUser(),
            request.memberRole()
        );

        return SupportTeamMemberResponse.from(member);
    }

    @Transactional
    public void delete(long id) {
        var member = repo.findById(id)
                .orElseThrow(() -> new StmNotFoundException("Support team member tidak ditemukan"));

        repo.delete(member);
    }



}
