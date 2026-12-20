package com.koda.kodaweekly9.category.models;

import java.time.OffsetDateTime;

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
import lombok.Getter;

@Getter
@Entity
@Table(name = "categories")
public class Category{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "support_team_id", nullable = true)
    private SupportTeam supportTeam;

    @Column(name = "code", nullable = false, length = 120, unique = true)
    private String code;

    @Column(name = "name", nullable = false, length = 120)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = true)
    private OffsetDateTime updatedAt;

    protected Category(){}

    public Category(SupportTeam supportTeam, String code, String name, String description) {
        this.supportTeam = supportTeam;
        this.code = code;
        this.name = name;
        this.description = description;
        this.isActive = true;
        this.createdAt = OffsetDateTime.now().plusHours(7);
    }

    public void updated(SupportTeam supportTeam, String name, String description, Boolean isActive){
        this.supportTeam = supportTeam;
        this.name = name;
        this.description = description;
        this.isActive = isActive;
        this.updatedAt = OffsetDateTime.now().plusHours(7);
    }

    public void assignSupportTeam(SupportTeam supportTeam){
        this.supportTeam = supportTeam;
    }
}
