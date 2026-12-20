package com.sioms.catalog.service.impl;

import com.sioms.catalog.dto.request.CategoryCreateRequest;
import com.sioms.catalog.dto.request.CategoryStatusRequest;
import com.sioms.catalog.dto.request.CategoryUpdateRequest;
import com.sioms.catalog.dto.response.CategoryResponse;
import com.sioms.catalog.entity.Category;
import com.sioms.catalog.mapper.CategoryMapper;
import com.sioms.catalog.repository.CategoryRepository;
import com.sioms.shared.exception.DuplicateResourceException;

import com.sioms.shared.exception.ResourceNotFoundException;
import jakarta.validation.constraints.AssertTrue;
import org.junit.Assert;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private CategoryMapper categoryMapper;
    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    public void createCategory_shouldThrowException_whenNameExists() {
        //Arrange
        CategoryCreateRequest request = new CategoryCreateRequest();
        request.setName("Electronics");
        request.setDescription("Electronic products");

        when(categoryRepository.existsByNameIgnoreCase("Electronics")).thenReturn(true);

        //Act
        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,() -> categoryService.createCategory(request, 1L)
        );
        assertEquals(
                "Category already exists",
                exception.getMessage()
        );
        verify(categoryRepository)
                .existsByNameIgnoreCase("Electronics");

        verify(categoryRepository, never())
                .saveAndFlush(any());
    }

    @Test
    void createCategory_shouldSaveCategory_whenNameIsUnique() {

        // ARRANGE
        Long actorId = 1L;

        CategoryCreateRequest categoryCreateRequest =
                new CategoryCreateRequest();

        categoryCreateRequest.setName("  Electronics  ");
        categoryCreateRequest.setDescription("Electronic products");

        Category category = new Category();
        category.setName(categoryCreateRequest.getName());
        category.setDescription(categoryCreateRequest.getDescription());
        category.setActive(false);

        Category savedCategory = new Category();
        savedCategory.setId(10L);
        savedCategory.setName("Electronics");
        savedCategory.setActive(true);
        savedCategory.setCreatedBy(actorId);
        savedCategory.setUpdatedBy(actorId);

        CategoryResponse expectedResponse = new CategoryResponse();
        expectedResponse.setId(10L);
        expectedResponse.setName("Electronics");
        expectedResponse.setActive(true);

        // MOCK BEHAVIOR

        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(false);

        when(categoryMapper.toEntity(categoryCreateRequest))
                .thenReturn(category);

        when(categoryRepository.saveAndFlush(category))
                .thenReturn(savedCategory);

        when(categoryMapper.toResponse(savedCategory))
                .thenReturn(expectedResponse);

        // ACT

        CategoryResponse actualResponse =
                categoryService.createCategory(
                        categoryCreateRequest, actorId);

        // ASSERT

        assertNotNull(actualResponse);

        assertEquals(10L, actualResponse.getId());
        assertEquals("Electronics", actualResponse.getName());

        assertEquals("Electronics", category.getName());
        assertTrue(category.getActive());

        assertEquals(actorId, category.getCreatedBy());
        assertEquals(actorId, category.getUpdatedBy());

        assertSame(expectedResponse, actualResponse);

        // VERIFY

        verify(categoryRepository)
                .existsByNameIgnoreCase("Electronics");

        verify(categoryMapper)
                .toEntity(categoryCreateRequest);

        verify(categoryRepository)
                .saveAndFlush(category);

        verify(categoryMapper)
                .toResponse(savedCategory);
    }
    @Test
    void getCategoryById_shouldThrowException_whenCategoryNotFound() {

        // Arrange
        Long id = 999L;
        when(categoryRepository.findById(id))
                .thenReturn(Optional.empty());
        Category category = new Category();
        //Act
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class ,
                ()->categoryService.getCategoryById(id));
        assertEquals(
                "Category not found with ID: 999",
                exception.getMessage()
        );
        verify(categoryRepository).findById(id);

        verifyNoInteractions(categoryMapper);
    }
    @Test
    void getCategoryById_shouldReturnCategory_whenCategoryExists() {

        // Arrange
        Long id = 1L;

        Category category = new Category();
        category.setId(id);
        category.setName("Electronics");
        category.setDescription("Electronics item");
        category.setActive(true);

        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setId(id);
        categoryResponse.setName("Electronics");
        categoryResponse.setDescription("Electronics item");
        categoryResponse.setActive(true);

        when(categoryRepository.findById(id))
                .thenReturn(Optional.of(category));

        when(categoryMapper.toResponse(category))
                .thenReturn(categoryResponse);

        // Act
        CategoryResponse response =
                categoryService.getCategoryById(id);

        // Assert

        // TODO: Check response is not null
        // TODO: Check ID
        // TODO: Check name
        // TODO: Check active status
        // TODO: Check both response references are the same

        assertNotNull(response);

        assertEquals(1L , response.getId());
        assertEquals("Electronics" , response.getName());
        assertEquals("Electronics item",response.getDescription());
        assertEquals(true,response.getActive());
        assertSame(categoryResponse, response);

        // Verify

        // TODO: Verify repository findById()
        // TODO: Verify mapper toResponse()
        verify(categoryRepository).findById(id);
        verify(categoryMapper).toResponse(category);
    }
    @Test
    void updateCategory_ShouldUpdateExistingCategory() {

        // Arrange
        Long id = 1L;
        Long actorId = 2L;

        CategoryUpdateRequest updateRequest = new CategoryUpdateRequest();
        updateRequest.setName(" Mobile Phones ");
        updateRequest.setDescription("Smartphone products");


        Category existedCategory = new Category();
        existedCategory.setId(id);
        existedCategory.setName("Electronics");
        existedCategory.setDescription("Electronic products");
        existedCategory.setCreatedBy(1L);
        existedCategory.setUpdatedBy(1L);
        existedCategory.setActive(true);

        when(categoryRepository.findById(id))
                .thenReturn(Optional.of(existedCategory));

        when(categoryRepository
                .existsByNameIgnoreCaseAndIdNot("Mobile Phones", id))
                .thenReturn(false);

        when(categoryRepository.saveAndFlush(existedCategory))
                .thenReturn(existedCategory);


        // Mock void mapper method
        doAnswer(invocation -> {

            Category entity = invocation.getArgument(0);
            CategoryUpdateRequest request = invocation.getArgument(1);

            entity.setName(request.getName());
            entity.setDescription(request.getDescription());

            return null;

        }).when(categoryMapper).updateEntity(
                existedCategory, updateRequest);


        // Mock mapper response
        CategoryResponse expectedResponse = new CategoryResponse();
        expectedResponse.setId(id);
        expectedResponse.setName("Mobile Phones");
        expectedResponse.setDescription("Smartphone products");
        expectedResponse.setActive(true);

        when(categoryMapper.toResponse(existedCategory))
                .thenReturn(expectedResponse);


        // Act
        CategoryResponse response =
                categoryService.updateCategory(id, updateRequest, actorId);


        // Assert
        assertNotNull(response);
        assertSame(expectedResponse, response);

        assertEquals(id, response.getId());
        assertEquals("Mobile Phones", response.getName());
        assertEquals("Smartphone products", response.getDescription());
        assertTrue(response.getActive());

        assertEquals(actorId, existedCategory.getUpdatedBy());
        assertEquals(1L, existedCategory.getCreatedBy());
        assertEquals(id, existedCategory.getId());
        assertEquals("Mobile Phones", existedCategory.getName());
        assertEquals("Smartphone products", existedCategory.getDescription());
        assertTrue(existedCategory.getActive());


        // Verify repository interactions
        verify(categoryRepository).findById(id);

        verify(categoryRepository)
                .existsByNameIgnoreCaseAndIdNot("Mobile Phones", id);

        verify(categoryRepository).saveAndFlush(existedCategory);


        // Verify mapper interactions
        verify(categoryMapper)
                .updateEntity(existedCategory, updateRequest);

        verify(categoryMapper)
                .toResponse(existedCategory);
    }
    @Test
    void updateCategory_shouldThrowException_whenNameAlreadyExists() {

        // Arrange

        Long id = 1L;
        Long actorId = 2L;

        // TODO 1: Create existing Category
        Category existedCategory = new Category();
        existedCategory.setId(id);
        existedCategory.setName("Electronics");
        existedCategory.setDescription("Electronic products");
        existedCategory.setCreatedBy(1L);
        existedCategory.setUpdatedBy(1L);
        existedCategory.setActive(true);

        // TODO 2: Create CategoryUpdateRequest
        // Name: "Furniture"
        CategoryUpdateRequest updateRequest = new CategoryUpdateRequest();
        updateRequest.setName("Furniture");
        // TODO 3: Mock findById()
        when(categoryRepository.findById(id)).thenReturn(Optional.of(existedCategory));
        // TODO 4: Mock duplicate name check
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot(updateRequest.getName(), id)).thenReturn(true);
        // Act and Assert

        // TODO 5: Verify DuplicateResourceException
        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> categoryService.updateCategory(id, updateRequest, actorId)
        );
        // TODO 6: Verify exception message
        assertEquals(
                "Category already exists",
                exception.getMessage()
        );
        // Step 7: Verify original entity remains unchanged
        assertEquals("Electronics", existedCategory.getName());
        assertEquals("Electronic products", existedCategory.getDescription());
        assertEquals(1L, existedCategory.getUpdatedBy());
        assertTrue(existedCategory.getActive());

// Step 8: Verify repository interactions
        verify(categoryRepository).findById(id);

        verify(categoryRepository, times(1))
                .existsByNameIgnoreCaseAndIdNot(
                        updateRequest.getName(), id
                );

// Step 9: Verify save methods were never called
        verify(categoryRepository, never()).save(any(Category.class));
        verify(categoryRepository, never()).saveAndFlush(any(Category.class));

// Step 10: Verify no mapper interactions
        verifyNoInteractions(categoryMapper);
    }
    @Test
    void updateCategory_shouldThrowException_whenCategoryNotFound() {

        // Arrange
        Long id = 999L;
        Long actorId = 2L;

        CategoryUpdateRequest request =
                new CategoryUpdateRequest();

        request.setName("Furniture");
        request.setDescription("Home furniture");

        // TODO 1: Mock repository findById()
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());
        // Act and Assert

        // TODO 2: Verify expected exception
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class ,
                ()->categoryService.updateCategory(id,request,actorId));
        // TODO 3: Verify exception message
        assertEquals(
                "Category not found with ID: " + id,
                exception.getMessage()
        );
        // Verify

        // TODO 4: Verify findById()
        verify(categoryRepository).findById(id);
        // TODO 5: Verify duplicate-name check never executes
        verify(categoryRepository, never())
                .existsByNameIgnoreCaseAndIdNot(anyString(), anyLong());
        // TODO 6: Verify saveAndFlush() never executes
        verify(categoryRepository, never())
                .saveAndFlush(any(Category.class));
        // TODO 7: Verify no mapper interactions
        verifyNoInteractions(categoryMapper);
    }
    @Test
    void updateCategoryStatus_shouldDeactivateCategory_whenCategoryExists() {

        // Arrange
        Long id = 1L;
        Long actorId = 2L;

        // TODO 1: Create existing active Category
        Category existedCategory = new Category();
        existedCategory.setId(id);
        existedCategory.setName("Electronics");
        existedCategory.setDescription("Electronic products");
        existedCategory.setCreatedBy(1L);
        existedCategory.setUpdatedBy(1L);
        existedCategory.setActive(true);
        // TODO 2: Create CategoryStatusRequest
        // Set active to false
        CategoryStatusRequest request = new CategoryStatusRequest();
        request.setActive(false);
        // TODO 3: Create expected CategoryResponse
        CategoryResponse expectedResponse = new CategoryResponse();
        expectedResponse.setId(id);
        expectedResponse.setName("Electronics");
        expectedResponse.setDescription("Electronic products");
        expectedResponse.setActive(false);
        // TODO 4: Stub findById()
        when(categoryRepository.findById(id)).thenReturn(Optional.of(existedCategory));
        // TODO 5: Stub saveAndFlush()
        when(categoryRepository.saveAndFlush(existedCategory)).thenReturn(existedCategory);
        // TODO 6: Stub mapper.toResponse()
        when(categoryMapper.toResponse(existedCategory)).thenReturn(expectedResponse);
        // Act

        // TODO 7: Call updateCategoryStatus()
        CategoryResponse response = categoryService.updateCategoryStatus(id,request,actorId);
        // Assert

        // TODO 8: Verify returned response
        assertNotNull(response);
        assertSame(expectedResponse, response);
        assertEquals(id, response.getId());
        // TODO 9: Verify entity status is false
        assertFalse(response.getActive());
        assertFalse(existedCategory.getActive());
        // TODO 10: Verify updatedBy and createdBy
        assertEquals(1L , existedCategory.getCreatedBy());
        assertEquals(2L, existedCategory.getUpdatedBy());
        // TODO 11: Verify category name remains unchanged
        assertEquals("Electronics", existedCategory.getName());
        assertEquals("Electronic products", existedCategory.getDescription());
        // Verify

        // TODO 12: Verify repository interactions
        verify(categoryRepository).findById(id);
        verify(categoryRepository).saveAndFlush(existedCategory);
        // TODO 13: Verify mapper interaction
        verify(categoryMapper).toResponse(existedCategory);
    }
    @Test
    void updateCategoryStatus_shouldActivateCategory_whenCategoryIsInactive() {

        Long id = 1L;
        Long actorId = 2L;
        // Arrange
        // Create inactive category
        Category inactive = new Category();
        inactive.setId(id);
        inactive.setName("Electronics");
        inactive.setDescription("Electronic products");
        inactive.setCreatedBy(1L);
        inactive.setUpdatedBy(1L);
        inactive.setActive(false);
        // Create status request
        CategoryStatusRequest request = new CategoryStatusRequest();
        request.setActive(true);
        // Create expected response
        CategoryResponse expectedResponse = new CategoryResponse();
        expectedResponse.setId(id);
        expectedResponse.setName("Electronics");
        expectedResponse.setDescription("Electronic products");
        expectedResponse.setActive(true);
        // Configure repository and mapper mocks
        when(categoryRepository.findById(id))
                .thenReturn(Optional.of(inactive));

        when(categoryRepository.saveAndFlush(inactive))
                .thenReturn(inactive);

        when(categoryMapper.toResponse(inactive))
                .thenReturn(expectedResponse);
        // Act
        // Execute service method
        CategoryResponse response =
                categoryService.updateCategoryStatus(id, request, actorId);
        // Assert
        // Verify response
        assertNotNull(response);
        assertSame(expectedResponse, response);
        // Verify updated entity
        assertTrue(inactive.getActive());
        assertEquals(actorId, inactive.getUpdatedBy());

        // Verify preserved fields
        assertEquals(1L, inactive.getCreatedBy());
        assertEquals("Electronics", inactive.getName());
        assertEquals("Electronic products", inactive.getDescription());

        // Verify repository interactions
        verify(categoryRepository).findById(id);
        verify(categoryRepository).saveAndFlush(inactive);

// Verify mapper interaction
        verify(categoryMapper).toResponse(inactive);
    }
    @Test
    void updateCategoryStatus_shouldThrowException_whenCategoryNotFound() {

        // Arrange
        Long id = 999L;
        Long actorId = 2L;

        CategoryStatusRequest request = new CategoryStatusRequest();
        request.setActive(false);

        when(categoryRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act and Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.updateCategoryStatus(id, request, actorId)
        );

        assertEquals(
                "Category not found with ID: " + id,
                exception.getMessage()
        );

        // Verify repository interactions
        verify(categoryRepository).findById(id);

        verify(categoryRepository, never())
                .saveAndFlush(any(Category.class));

        // Verify no mapper interactions
        verifyNoInteractions(categoryMapper);
    }
    @Test
    void getCategories_shouldReturnAllCategories_whenNoFiltersProvided() {

        // Arrange
        String search = null;
        Boolean active = null;

        Pageable pageable = PageRequest.of(0, 10);

        // TODO 1: Create Category entity
        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        // TODO 2: Create expected CategoryResponse
        CategoryResponse expectedResponse = new CategoryResponse();
        expectedResponse.setId(1L);
        expectedResponse.setName("Electronics");

        // TODO 3: Create Page<Category> using PageImpl
        Page<Category> categoryPage = new PageImpl<>(
                List.of(category),
                pageable,
                1
        );

        // TODO 4: Mock repository findAll(pageable)
        when(categoryRepository.findAll(pageable))
                .thenReturn(categoryPage);

        // TODO 5: Mock mapper.toResponse(category)
        when(categoryMapper.toResponse(category))
                .thenReturn(expectedResponse);

        // Act
        // TODO 6: Call getCategories()
        Page<CategoryResponse> response =
                categoryService.getCategories(search, active, pageable);

        // Assert
        // TODO 7: Verify response is not null
        assertNotNull(response);

        // TODO 8: Verify total elements
        assertEquals(1L, response.getTotalElements());

        // TODO 9: Verify total pages
        assertEquals(1, response.getTotalPages());

        // TODO 10: Verify category name and ID
        assertEquals(1L, response.getContent().get(0).getId());
        assertEquals("Electronics", response.getContent().get(0).getName());

        // Additional pagination assertions
        assertEquals(0, response.getNumber());
        assertEquals(10, response.getSize());
        assertTrue(response.isFirst());
        assertTrue(response.isLast());

        // Verify
        // TODO 11: Verify repository interaction
        verify(categoryRepository).findAll(pageable);

        // TODO 12: Verify mapper interaction
        verify(categoryMapper).toResponse(category);
    }
    @Test
    void getCategories_shouldReturnMatchingCategories_whenSearchProvided() {

        // Arrange
        String search = "  elec  ";
        Boolean active = null;

        Pageable pageable = PageRequest.of(0, 10);

        // TODO 1: Create Category entity
        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");

        // TODO 2: Create expected CategoryResponse
        CategoryResponse expectedResponse = new CategoryResponse();
        expectedResponse.setId(1L);
        expectedResponse.setName("Electronics");

        // TODO 3: Create Page<Category> using PageImpl
        Page<Category> categoryPage = new PageImpl<>(
                List.of(category),
                pageable,
                1
        );

        // TODO 4: Mock search repository method
        when(categoryRepository.findByNameContainingIgnoreCase(
                "elec", pageable))
                .thenReturn(categoryPage);

        // TODO 5: Mock mapper.toResponse()
        when(categoryMapper.toResponse(category))
                .thenReturn(expectedResponse);

        // Act
        // TODO 6: Call categoryService.getCategories()
        Page<CategoryResponse> response =
                categoryService.getCategories(search, active, pageable);

        // Assert
        // TODO 7: Verify response is not null
        assertNotNull(response);

        // TODO 8: Verify total elements and total pages
        assertEquals(1L, response.getTotalElements());
        assertEquals(1, response.getTotalPages());

        // TODO 9: Verify returned category name and ID
        assertEquals(1L, response.getContent().get(0).getId());
        assertEquals("Electronics", response.getContent().get(0).getName());

        // Verify
        // TODO 10: Verify search repository method
        verify(categoryRepository).findByNameContainingIgnoreCase(
                "elec", pageable);

        // TODO 11: Verify mapper interaction
        verify(categoryMapper).toResponse(category);

        // TODO 12: Verify findAll() was never called
        verify(categoryRepository, never())
                .findAll(any(Pageable.class));
    }
    @Test
    void getCategories_shouldReturnInactiveCategories_whenActiveIsFalse() {

        // Arrange
        String search = null;
        Boolean active = false;

        Pageable pageable = PageRequest.of(0, 10);

        // TODO 1: Create inactive Category entity
        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");
        category.setActive(false);

        // TODO 2: Create inactive CategoryResponse
        CategoryResponse categoryResponse = new CategoryResponse();
        categoryResponse.setId(1L);
        categoryResponse.setName("Electronics");
        categoryResponse.setActive(false);

        // TODO 3: Create Page<Category> using PageImpl
        Page<Category> categoryPage =
                new PageImpl<>(List.of(category), pageable, 1);

        // TODO 4: Mock repository findByActive()
        when(categoryRepository.findByActive(active, pageable))
                .thenReturn(categoryPage);

        // TODO 5: Mock mapper.toResponse()
        when(categoryMapper.toResponse(category))
                .thenReturn(categoryResponse);

        // Act
        // TODO 6: Call service getCategories()
        Page<CategoryResponse> response =
                categoryService.getCategories(search, active, pageable);

        // Assert
        // TODO 7: Verify response is not null
        assertNotNull(response);

        // TODO 8: Verify total elements and total pages
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getTotalPages());

        // TODO 9: Verify category ID and name
        assertEquals(1L, response.getContent().get(0).getId());
        assertEquals("Electronics", response.getContent().get(0).getName());

        // TODO 10: Verify category status is false
        assertFalse(response.getContent().get(0).getActive());

        // Verify
        // TODO 11: Verify findByActive() executes
        verify(categoryRepository, times(1))
                .findByActive(active, pageable);

        // TODO 12: Verify mapper interaction
        verify(categoryMapper, times(1))
                .toResponse(category);

        // TODO 13: Verify findAll() never executes
        verify(categoryRepository, never())
                .findAll(any(Pageable.class));
    }
    @Test
    void getCategories_shouldReturnMatchingCategories_whenSearchAndActiveProvided() {

        // Arrange
        String search = "  elec  ";
        Boolean active = true;

        Pageable pageable = PageRequest.of(0, 10);

        Category category = new Category();
        category.setId(1L);
        category.setName("Electronics");
        category.setDescription("Electronic products");
        category.setActive(true);

        CategoryResponse expectedResponse = new CategoryResponse();
        expectedResponse.setId(1L);
        expectedResponse.setName("Electronics");
        expectedResponse.setDescription("Electronic products");
        expectedResponse.setActive(true);

        Page<Category> categoryPage = new PageImpl<>(
                List.of(category),
                pageable,
                1
        );

        when(categoryRepository
                .findByNameContainingIgnoreCaseAndActive(
                        "elec", active, pageable))
                .thenReturn(categoryPage);

        when(categoryMapper.toResponse(category))
                .thenReturn(expectedResponse);

        // Act
        Page<CategoryResponse> response =
                categoryService.getCategories(search, active, pageable);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals(0, response.getNumber());
        assertEquals(10, response.getSize());
        assertEquals(1, response.getContent().size());

        CategoryResponse result = response.getContent().get(0);

        assertEquals(1L, result.getId());
        assertEquals("Electronics", result.getName());
        assertTrue(result.getActive());

        // Verify
        verify(categoryRepository)
                .findByNameContainingIgnoreCaseAndActive(
                        "elec", active, pageable);

        verify(categoryMapper).toResponse(category);

        verify(categoryRepository, never())
                .findAll(any(Pageable.class));

        verify(categoryRepository, never())
                .findByActive(anyBoolean(), any(Pageable.class));

        verify(categoryRepository, never())
                .findByNameContainingIgnoreCase(
                        anyString(), any(Pageable.class));
    }

}
