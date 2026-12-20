package com.koda.kodaweekly9.supportteammember.models;

import java.time.OffsetDateTime;

import com.koda.kodaweekly9.auth.models.AppUser;
import com.koda.kodaweekly9.supportteam.models.SupportTeam;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Table(name = "support_team_members")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SupportTeamMember {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "support_team_id", nullable = false)
    private SupportTeam supportTeam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    @Column(name = "member_role", nullable = false, length = 120)
    private String memberRole;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "joined_at", nullable = false)
    private OffsetDateTime joinedAt = OffsetDateTime.now();

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;


    public SupportTeamMember(SupportTeam supportTeam, AppUser user, String memberRole){
        this.supportTeam = supportTeam;
        this.user = user;
        this.memberRole = memberRole;
        this.joinedAt = OffsetDateTime.now().plusHours(7);
    }

    public void updated(SupportTeam supportTeam, AppUser user, String memberRole){
        this.supportTeam = supportTeam;
        this.user = user;
        this.memberRole = memberRole;
        this.updatedAt = OffsetDateTime.now().plusHours(7);
    }

    public void changeActiveMember(boolean active){
        this.isActive = active;
    }
}
