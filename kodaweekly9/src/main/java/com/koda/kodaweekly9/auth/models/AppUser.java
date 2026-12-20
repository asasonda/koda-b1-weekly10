package com.koda.kodaweekly9.auth.models;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AppUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private long id;

    @Column(name = "username", nullable = false, length = 120, unique = true)
    private String userName;

    @Column(name = "employee_number", nullable = false, length = 120, unique = true)
    private String employeeNumber;

    @Column(name = "fullname", nullable = false, length = 120)
    private String fullName;

    @Column(name = "email", nullable = false, length = 120, unique = true)
    private String email;

    @Column(name = "phone", nullable = true, length = 20)
    private String phone;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String password;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = true)
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "user", fetch = FetchType.LAZY)
    private List<UserRole> userRoles = new ArrayList<>();

    public AppUser(String userName, String employeeNumber, String fullName, String email, String phone, String password) {
        this.userName = userName;
        this.employeeNumber = employeeNumber;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
    }

    public List<String> roleName(){
        return userRoles.stream()
            .map(userRole -> userRole.getRole().getName())
            .toList();
    }

    public void update(
        String userName,
        String fullName,
        String email,
        String phone
    ) {
        this.userName = userName;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.updatedAt = OffsetDateTime.now();
    }

    public void changeActive(Boolean active) {
        this.isActive = active;
        this.updatedAt = OffsetDateTime.now();
    }
}
