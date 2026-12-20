package com.koda.kodaweekly9.supportteam.models;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

import com.koda.kodaweekly9.supportteammember.models.SupportTeamMember;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;

@Getter
@Entity
@Table(name = "support_teams")
public class SupportTeam {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @Column(name = "code", nullable = false, length = 120, unique = true)
    private String code;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "description", nullable = true)
    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = true)
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "supportTeam", fetch = FetchType.LAZY)
    private List<SupportTeamMember> members = new ArrayList<>();

    protected SupportTeam(){}

    public SupportTeam(String code, String name, String description) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.isActive = true;
        this.createdAt = OffsetDateTime.now().plusHours(7);
    }

    public void updated(String name, String description, boolean isActive){
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.updatedAt = OffsetDateTime.now().plusHours(7);
    }
}
