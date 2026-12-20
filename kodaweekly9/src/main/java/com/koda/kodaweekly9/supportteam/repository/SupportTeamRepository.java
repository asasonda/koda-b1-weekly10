package com.koda.kodaweekly9.supportteam.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.koda.kodaweekly9.supportteam.models.SupportTeam;

public interface  SupportTeamRepository extends JpaRepository<SupportTeam, Long>{
    
    @Query("""
        select st
        from SupportTeam st
        where st.code = :code
        """)
    Optional<SupportTeam> findByCode(@Param("code") String code);

    boolean existsByCode(String code);

    List<SupportTeam> findAllByOrderByIdAsc();
}
