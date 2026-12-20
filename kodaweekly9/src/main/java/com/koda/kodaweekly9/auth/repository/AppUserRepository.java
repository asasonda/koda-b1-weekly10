package com.koda.kodaweekly9.auth.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodaweekly9.auth.dto.auth.UserResponse;
import com.koda.kodaweekly9.auth.models.AppUser;


public interface AppUserRepository extends JpaRepository<AppUser, Long> { 
    @EntityGraph(attributePaths = {"userRoles", "userRoles.role"})
    Optional<AppUser> findByEmail(String email);   

    @Query("""
        select distinct u
        from AppUser u
        left join fetch u.userRoles ur
        left join fetch ur.role
        """)
    List<AppUser> findAllWithRoles();

    @Query("""
        SELECT DISTINCT u
        FROM AppUser u
        LEFT JOIN FETCH u.userRoles ur
        LEFT JOIN FETCH ur.role
        WHERE u.id = :id
        """)
    Optional<AppUser> findWithRolesById(@Param("id") long id);
    
    Optional<AppUser> findByIdAndIsActiveTrue(long id);
    boolean existsByEmail(String email);
    boolean existsByUserName(String userName);
    // boolean findByName(String name);
    boolean existsByEmailAndIdNot(String email, long id);
    boolean existsByUserNameAndIdNot(String userName, long id);

    List<UserResponse> findAllByOrderByIdAsc();
    
}
