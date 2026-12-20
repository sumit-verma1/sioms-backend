package com.sioms.catalog.mapper;

import com.sioms.catalog.dto.request.CategoryCreateRequest;
import com.sioms.catalog.dto.request.CategoryUpdateRequest;
import com.sioms.catalog.dto.response.CategoryResponse;
import com.sioms.catalog.entity.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CategoryMapperTest {

    private CategoryMapper categoryMapper;

    @BeforeEach
    void setup() {
        this.categoryMapper = new CategoryMapper();
    }

    @Test
    void toEntity_shouldMapCategoryFields() {

        // Arrange
        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Electronics");
        request.setDescription("Electronic products");

        // Act
        Category category = categoryMapper.toEntity(request);

        // Assert
        assertNotNull(category);
        assertEquals("Electronics", category.getName());
        assertEquals("Electronic products", category.getDescription());
    }

    @Test
    void toResponse_shouldMapCategoryFields() {

        // Arrange
        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");
        category.setDescription("Electronic products");
        category.setActive(true);

        // Act
        CategoryResponse response = categoryMapper.toResponse(category);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Electronics", response.getName());
        assertEquals("Electronic products", response.getDescription());
        assertEquals(true, response.getActive());
    }
    @Test
    void updateEntity_shouldUpdateOnlyEditableFields() {

        // Arrange
        Category category = new Category();

        category.setId(1L);
        category.setName("Electronics");
        category.setDescription("Electronic products");
        category.setActive(false);
        category.setCreatedBy(1L);
        category.setUpdatedBy(2L);

        CategoryUpdateRequest request =
                new CategoryUpdateRequest();

        request.setName("Mobile Phones");
        request.setDescription("Smartphone products");

        // Act
        categoryMapper.updateEntity(category, request);

        // Assert updated fields
        assertEquals("Mobile Phones", category.getName());

        assertEquals(
                "Smartphone products",
                category.getDescription()
        );

        // Assert preserved fields
        assertEquals(1L, category.getId());
        assertFalse(category.getActive());
        assertEquals(1L, category.getCreatedBy());
        assertEquals(2L, category.getUpdatedBy());
    }
}