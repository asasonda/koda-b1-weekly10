package com.koda.kodaweekly9.category.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.koda.kodaweekly9.category.models.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    // List<Category> getAll();
    // Optional<Category> findById(long id);
    // List<Category> findAfter(long afterId, int limit);
    // Category create(String categoryName);
    // Optional<Category> update(Category category);
    // boolean deleteById(long id);
}
