package com.koda.kodaweekly9.category.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaweekly9.category.models.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByCode(String code);
    boolean existsByCode(String code);

    boolean existsBySupportTeamId(long supportTeamId);
    List<Category> findAllByOrderByIdAsc();
}
