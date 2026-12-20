package com.koda.kodaweekly9.supportteam.dto;

import com.koda.kodaweekly9.supportteam.models.SupportTeam;

public record SupportTeamResponse(
    long id,
    String code,
    String name,
    String description,
    boolean isActive
) {
    public static SupportTeamResponse from(SupportTeam team){
        return new SupportTeamResponse(
            team.getId(),
            team.getCode(), 
            team.getName(), 
            team.getDescription(), 
            team.getIsActive()
        );
    }
}
