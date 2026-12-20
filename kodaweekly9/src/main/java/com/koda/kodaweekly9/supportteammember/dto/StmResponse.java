package com.koda.kodaweekly9.supportteammember.dto;

import java.time.OffsetDateTime;

import com.koda.kodaweekly9.supportteammember.models.SupportTeamMember;

public class StmResponse {
    
    public record SupportTeamMemberResponse(
        long id,
        long supportTeam,
        String supportTeamName,
        long user,
        String userName,
        String fullName,
        String memberRole,
        Boolean isActive,
        OffsetDateTime joinedAt,
        OffsetDateTime updatedAt
    ) {
        public static SupportTeamMemberResponse from(SupportTeamMember member){
            return new SupportTeamMemberResponse(
                member.getId(),
                member.getSupportTeam().getId(),
                member.getSupportTeam().getName(),
                member.getUser().getId(),
                member.getUser().getUserName(),
                member.getUser().getFullName(),
                member.getMemberRole(),
                member.getIsActive(),
                member.getJoinedAt(),
                member.getUpdatedAt()
            );
        }
    }

    // public record SupportTeamMemberPageResponse(
    //     List<SupportTeamMemberResponse> items,
    //     int page,
    //     int size,
    //     long totalElements,
    //     int totalPages,
    //     boolean hasNext,
    //     boolean hasPrevious
    // ) {
    //     public static SupportTeamMemberPageResponse from(Page<SupportTeamMemberResponse> result){
    //         return new SupportTeamMemberPageResponse(
    //             result.getContent(), 
    //             result.getNumber(), 
    //             result.getSize(), 
    //             result.getTotalElements(), 
    //             result.getTotalPages(), 
    //             result.hasNext(), 
    //             result.hasPrevious()
    //         );
    //     }
    // }
}
