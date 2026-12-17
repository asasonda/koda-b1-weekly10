package com.koda.kodaweekly9.category.service;

import java.util.List;
import java.util.Optional;

// import javax.naming.NameNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.koda.kodaweekly9.category.models.Category;
import com.koda.kodaweekly9.category.repository.CategoryRepository;
import com.koda.kodaweekly9.common.aspect.TrackExecutionTime;
import com.koda.kodaweekly9.ticket.exception.InvalidRequestException;
import com.koda.kodaweekly9.ticket.exception.NotFoundException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository repository;

    public Optional<Category> findByIdViaSelfInvocation(long id){
        return this.findById(id);
    }
    
    @TrackExecutionTime
    @Transactional(readOnly = true)
    public List<Category> getAll() {
        return repository.findAll();
    }
    
    @TrackExecutionTime
    @Transactional(readOnly = true)
    public Optional<Category> findById(long id) {
        if (id <= 0) {
            throw new InvalidRequestException("Category ID harus lebih dari 0");
        }
        return repository.findById(id).or(() -> {
            throw new NotFoundException(id);
        });
    }

    // @TrackExecutionTime
    // public Category create(CategoryRequest request) {
    //     if (request == null) {
    //         throw new InvalidRequestException("Category request is required");
    //     }

    //     boolean duplicate = repository.findAll()
    //             .stream()
    //             .anyMatch(category -> category.categoryName().equalsIgnoreCase(request.categoryName()));

    //     if (duplicate) {
    //         throw new DuplicateException("Category name already exists");
    //     }
    //     return repository.create(request.categoryName());
    // }

    // @TrackExecutionTime
    // public Optional<Category> update(long id, CategoryRequest request) {
    //     if (id <= 0) {
    //         throw new InvalidRequestException("Category ID harus lebih dari 0");
    //     }

    //     if (request == null) {
    //         throw new InvalidRequestException("Category request is required");
    //     }

    //     Optional<Category> existing = repository.findById(id);

    //     if (existing.isEmpty()) {
    //         return Optional.empty();
    //     }

    //     boolean duplicate = repository.getAll()
    //             .stream()
    //             .anyMatch(category ->
    //                     category.id() != id &&
    //                     category.categoryName().equalsIgnoreCase(request.categoryName()));

    //     if (duplicate) {
    //         throw new DuplicateException("Category name already exists");
    //     }

    //     Category replacement = new Category(
    //             id,
    //             request.categoryName()
    //     );

    //     return repository.update(replacement);
    // }

    // @TrackExecutionTime
    // public boolean deleteById(long id) {
    //     if (id <= 0) {
    //         throw new InvalidRequestException("Category ID must be greater than 0");
    //     }
    //     return repository.deleteById(id);
    // }
}
