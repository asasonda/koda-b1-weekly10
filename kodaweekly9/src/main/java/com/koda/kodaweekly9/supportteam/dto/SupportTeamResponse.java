package com.koda.kodaweekly9.supportteam.dto;

import com.koda.kodaweekly9.supportteam.models.SupportTeam;

public record SupportTeamResponse(
    String code,
    String name,
    String description,
    boolean isActive
) {
    public static SupportTeamResponse from(SupportTeam team){
        return new SupportTeamResponse(
            team.getCode(), 
            team.getName(), 
            team.getDescription(), 
            team.isActive()
        );
    }
}
