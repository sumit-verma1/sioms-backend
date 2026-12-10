package com.sioms.catalog.service;

import com.sioms.catalog.dto.request.CategoryCreateRequest;
import com.sioms.catalog.dto.request.CategoryStatusRequest;
import com.sioms.catalog.dto.request.CategoryUpdateRequest;
import com.sioms.catalog.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {

    CategoryResponse createCategory(CategoryCreateRequest request , Long actorId);

    CategoryResponse getCategoryById(Long id);

    List<CategoryResponse> getAllCategories();

    List<CategoryResponse> getActiveCategories();

    CategoryResponse updateCategory(Long id, CategoryUpdateRequest request , Long actorId);

    CategoryResponse updateCategoryStatus(Long id, CategoryStatusRequest request , Long actorId);
}
