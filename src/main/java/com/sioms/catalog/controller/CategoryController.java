package com.sioms.catalog.controller;


import com.sioms.catalog.dto.request.CategoryCreateRequest;
import com.sioms.catalog.dto.request.CategoryStatusRequest;
import com.sioms.catalog.dto.request.CategoryUpdateRequest;
import com.sioms.catalog.dto.response.CategoryResponse;
import com.sioms.catalog.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@Profile("dev")
public class CategoryController {

    private final CategoryService categoryService;
    private final Long actorId;

    public CategoryController(
            CategoryService categoryService,
            @Value("${sioms.audit.actor-id}") Long actorId) {

        this.categoryService = categoryService;
        this.actorId = actorId;
    }

    @GetMapping()
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {

        // Call service and return response
        List<CategoryResponse> res =categoryService.getAllCategories();
        return ResponseEntity.ok(res);

    }
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long id) {

        // Extract ID from URL
        // Call service and return response
        CategoryResponse res = categoryService.getCategoryById(id);
        return ResponseEntity.ok(res);

    }
    @GetMapping("/active")
    public ResponseEntity<List<CategoryResponse>> getActiveCategories() {

        // Call service and return response
        List<CategoryResponse>res = categoryService.getActiveCategories();
        return  ResponseEntity.ok(res);

    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CategoryCreateRequest request) {

        // Call service with request and actorId
        CategoryResponse response = categoryService.createCategory(request , actorId);

        // Return HTTP 201 with response
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryUpdateRequest request) {

        // Implement independently
        CategoryResponse response = categoryService.updateCategory(id , request , actorId);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CategoryResponse> updateCategoryStatus(
            @PathVariable Long id,
            @Valid @RequestBody CategoryStatusRequest request) {

        // Implement independently
        CategoryResponse response = categoryService.updateCategoryStatus(id , request , actorId);
        return ResponseEntity.ok(response);

    }


}
