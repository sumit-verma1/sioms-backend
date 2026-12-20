package com.sioms.catalog.service.impl;

import com.sioms.catalog.dto.request.CategoryCreateRequest;
import com.sioms.catalog.dto.request.CategoryStatusRequest;
import com.sioms.catalog.dto.request.CategoryUpdateRequest;
import com.sioms.catalog.dto.response.CategoryResponse;
import com.sioms.catalog.entity.Category;
import com.sioms.catalog.mapper.CategoryMapper;
import com.sioms.catalog.repository.CategoryRepository;
import com.sioms.catalog.service.CategoryService;
import com.sioms.shared.exception.DuplicateResourceException;
import com.sioms.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {


    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryCreateRequest request, Long actorId) {
        String name = request.getName().strip();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("Category already exists");
        }
        Category entity = categoryMapper.toEntity(request);
        entity.setActive(true);
        entity.setName(name);
        entity.setCreatedBy(actorId);
        entity.setUpdatedBy(actorId);
        Category savedCategory = categoryRepository.saveAndFlush(entity);
        return categoryMapper.toResponse(savedCategory);

    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoryResponse> getCategories(
            String search, Boolean active, Pageable pageable) {

        boolean hasSearch = search != null && !search.isBlank();
        boolean hasActive = active != null;

        Page<Category> categories;

        if (hasSearch && hasActive) {

            categories = categoryRepository
                    .findByNameContainingIgnoreCaseAndActive(
                            search.strip(), active, pageable);

        } else if (hasSearch) {
            categories = categoryRepository.findByNameContainingIgnoreCase(search.strip(), pageable);

        } else if (hasActive) {
            categories = categoryRepository.findByActive(active, pageable);

        } else {
            categories = categoryRepository.findAll(pageable);

        }

        return categories.map(categoryMapper::toResponse);
    }
    @Override
    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {

        Category category = findCategoryOrThrow(id);
        return categoryMapper.toResponse(category);

    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> getActiveCategories() {
        return categoryRepository.findByActiveTrue()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryUpdateRequest request, Long actorId) {

        Category category = findCategoryOrThrow(id);

        String name = request.getName().strip();
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
            throw new DuplicateResourceException("Category already exists");
        }
        categoryMapper.updateEntity(category, request);
        category.setName(name);
        category.setUpdatedBy(actorId);
        Category savedCategory = categoryRepository.saveAndFlush(category);
        return categoryMapper.toResponse(savedCategory);
    }

    @Override
    @Transactional
    public CategoryResponse updateCategoryStatus(Long id, CategoryStatusRequest request, Long actorId) {
        Category category = findCategoryOrThrow(id);
        category.setActive(request.getActive());
        category.setUpdatedBy(actorId);
        Category savedCategory = categoryRepository.saveAndFlush(category);
        return categoryMapper.toResponse(savedCategory);

    }

    private Category findCategoryOrThrow(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found with ID: " + id));
    }
}
