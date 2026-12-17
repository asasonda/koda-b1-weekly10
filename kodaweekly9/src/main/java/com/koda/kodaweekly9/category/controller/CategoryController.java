package com.koda.kodaweekly9.category.controller;

import java.util.List;

// import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
// import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.PostMapping;
// import org.springframework.web.bind.annotation.PutMapping;
// import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// import com.koda.kodaweekly9.category.dto.CategoryRequest;
import com.koda.kodaweekly9.category.dto.CategoryResponse;
// import com.koda.kodaweekly9.category.models.Category;
import com.koda.kodaweekly9.category.service.CategoryService;

// import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService service;

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAll() {
        List<CategoryResponse> responses = service.getAll()
                .stream()
                .map(CategoryResponse::from)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> findById(@PathVariable long id) {
        return ResponseEntity.of(
                service.findById(id).map(CategoryResponse::from));
    }

    // @PostMapping
    // public ResponseEntity<CategoryResponse> create(
    //         @Valid @RequestBody CategoryRequest request) {

    //     Category category = service.create(request);

    //     return ResponseEntity.status(HttpStatus.CREATED)
    //             .body(CategoryResponse.from(category));
    // }

    // @PutMapping("/{id}")
    // public ResponseEntity<CategoryResponse> update(
    //         @PathVariable long id,
    //         @Valid @RequestBody CategoryRequest request) {

    //     return ResponseEntity.of(
    //             service.update(id, request).map(CategoryResponse::from));
    // }

    // @DeleteMapping("/{id}")
    // public ResponseEntity<Void> delete(@PathVariable long id) {
    //     boolean deleted = service.deleteById(id);

    //     if (!deleted) {
    //         return ResponseEntity.notFound().build();
    //     }

    //     return ResponseEntity.noContent().build();
    // }
}
