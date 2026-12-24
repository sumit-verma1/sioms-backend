package com.sioms.catalog.mapper;

import com.sioms.catalog.dto.request.ProductCreateRequest;
import com.sioms.catalog.dto.request.ProductUpdateRequest;
import com.sioms.catalog.dto.response.ProductResponse;
import com.sioms.catalog.entity.Category;
import com.sioms.catalog.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class ProductMapperTest {

    private ProductMapper productMapper;
    private Category category;

    @BeforeEach
    void setUp() {

        productMapper = new ProductMapper();

        category = Category.builder()
                .id(1L)
                .name("Electronics")
                .active(true)
                .build();
    }

    @Test
    void toEntity_shouldMapRequestToProduct() {

        // Arrange
        ProductCreateRequest request = ProductCreateRequest.builder()
                .sku("LAP-001")
                .name("Dell Laptop")
                .description("Gaming Laptop")
                .sellingPrice(new BigDecimal("55000.00"))
                .lowStockThreshold(10)
                .categoryId(1L)
                .build();

        // Act
        Product product = productMapper.toEntity(request, category);

        // Assert
        assertNotNull(product);
        assertEquals("LAP-001", product.getSku());
        assertEquals("Dell Laptop", product.getName());
        assertEquals("Gaming Laptop", product.getDescription());
        assertEquals(new BigDecimal("55000.00"),
                product.getSellingPrice());

        assertEquals(10, product.getLowStockThreshold());
        assertSame(category, product.getCategory());
        assertTrue(product.getActive());
        assertNull(product.getId());
    }
    @Test
    void toResponse_shouldMapProductToResponse() {

        // Arrange
        LocalDateTime now = LocalDateTime.now();

        Product product = Product.builder()
                .id(10L)
                .sku("LAP-001")
                .name("Dell Laptop")
                .description("Gaming Laptop")
                .category(category)
                .sellingPrice(new BigDecimal("55000.00"))
                .lowStockThreshold(10)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        // Act
        ProductResponse response = productMapper.toResponse(product);

        // Assert
        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("LAP-001", response.getSku());
        assertEquals("Dell Laptop", response.getName());
        assertEquals("Gaming Laptop", response.getDescription());
        assertEquals(1L, response.getCategoryId());
        assertEquals("Electronics", response.getCategoryName());
        assertEquals(new BigDecimal("55000.00"),
                response.getSellingPrice());
        assertEquals(10, response.getLowStockThreshold());
        assertTrue(response.getActive());
        assertEquals(now, response.getCreatedAt());
        assertEquals(now, response.getUpdatedAt());
    }
    @Test
    void updateEntity_shouldUpdateOnlyEditableFields() {

        // Arrange
        LocalDateTime createdAt = LocalDateTime.now();

        Product product = Product.builder()
                .id(10L)
                .sku("LAP-001")
                .name("Dell Laptop")
                .description("Old description")
                .category(category)
                .sellingPrice(new BigDecimal("55000.00"))
                .lowStockThreshold(10)
                .active(true)
                .createdAt(createdAt)
                .createdBy(1L)
                .updatedBy(1L)
                .build();

        Category newCategory = Category.builder()
                .id(2L)
                .name("Computers")
                .active(true)
                .build();

        ProductUpdateRequest request = ProductUpdateRequest.builder()
                .name("Dell Laptop Pro")
                .description("Updated description")
                .categoryId(2L)
                .sellingPrice(new BigDecimal("65000.00"))
                .lowStockThreshold(5)
                .build();

        // Act
        productMapper.updateEntity(product, request, newCategory);

        // Assert updated fields
        assertEquals("Dell Laptop Pro", product.getName());
        assertEquals("Updated description", product.getDescription());
        assertSame(newCategory, product.getCategory());
        assertEquals(new BigDecimal("65000.00"),
                product.getSellingPrice());
        assertEquals(5, product.getLowStockThreshold());

        // Assert preserved fields
        assertEquals(10L, product.getId());
        assertEquals("LAP-001", product.getSku());
        assertTrue(product.getActive());
        assertEquals(createdAt, product.getCreatedAt());
        assertEquals(1L, product.getCreatedBy());
        assertEquals(1L, product.getUpdatedBy());
    }
}