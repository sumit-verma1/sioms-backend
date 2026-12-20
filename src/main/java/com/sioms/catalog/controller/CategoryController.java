package com.sioms.catalog.controller;


import com.sioms.catalog.dto.request.CategoryCreateRequest;
import com.sioms.catalog.dto.request.CategoryStatusRequest;
import com.sioms.catalog.dto.request.CategoryUpdateRequest;
import com.sioms.catalog.dto.response.CategoryResponse;
import com.sioms.catalog.service.CategoryService;
import com.sioms.shared.exception.InvalidRequestException;
import com.sioms.shared.response.PageResponse;
import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/categories")
@Profile("dev")
public class CategoryController {


    private final CategoryService categoryService;
    private final Long actorId;
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "name", "createdAt", "updatedAt");

    public CategoryController(
            CategoryService categoryService,
            @Value("${sioms.audit.actor-id}") Long actorId) {

        this.categoryService = categoryService;
        this.actorId = actorId;
    }

    @GetMapping
    public ResponseEntity<PageResponse<CategoryResponse>> getAllCategories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search ,
            @RequestParam(required = false) Boolean active) {
        if (page < 0 ) {
            throw new InvalidRequestException(
                    "Page number must not be negative");
        }
        if (size < 1 || size > 100) {
            throw new InvalidRequestException(
                    "Page size must be between 1 and 100");
        }
        if(!ALLOWED_SORT_FIELDS.contains(sortBy)){
            throw new InvalidRequestException(
                    "Invalid sorting field: " + sortBy);
        }
        if (!sortDir.equalsIgnoreCase("asc")
                && !sortDir.equalsIgnoreCase("desc")) {
            throw new InvalidRequestException(
                    "Sorting direction must be asc or desc");
        }
        Sort sort = Sort.by(
                Sort.Direction.fromString(sortDir),
                sortBy
        );
        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by("id").ascending());
        }
        Pageable pageable = PageRequest.of(page, size , sort);
        // Category searching
        Page<CategoryResponse> response =
                categoryService.getCategories(search, active, pageable);
        PageResponse<CategoryResponse> pageResponse = PageResponse.from(response);
        return ResponseEntity.ok(pageResponse);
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
