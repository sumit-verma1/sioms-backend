package com.sioms.catalog.service.impl;

import com.sioms.catalog.dto.request.ProductCreateRequest;
import com.sioms.catalog.dto.request.ProductStatusRequest;
import com.sioms.catalog.dto.request.ProductUpdateRequest;
import com.sioms.catalog.dto.response.ProductResponse;
import com.sioms.catalog.entity.Category;
import com.sioms.catalog.entity.Product;
import com.sioms.catalog.mapper.ProductMapper;
import com.sioms.catalog.repository.CategoryRepository;
import com.sioms.catalog.repository.ProductRepository;
import com.sioms.shared.exception.BusinessRuleViolationException;
import com.sioms.shared.exception.DuplicateResourceException;
import com.sioms.shared.exception.InvalidRequestException;
import com.sioms.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductServiceImpl productService;

    private ProductCreateRequest request;
    private Category category;
    private Long actorId;

    @BeforeEach
    void setUp() {

        actorId = 1L;

        request = ProductCreateRequest.builder()
                .sku("  lap-001  ")
                .name("  Dell Laptop  ")
                .description("Gaming Laptop")
                .categoryId(1L)
                .sellingPrice(new BigDecimal("55000.00"))
                .lowStockThreshold(10)
                .build();

        category = Category.builder()
                .id(1L)
                .name("Electronics")
                .active(true)
                .build();
    }
    @ParameterizedTest
    @ValueSource(strings = {
            "lap-001",
            "LAP-001",
            "  lap-001  ",
            "Lap-001"
    })
    void createProduct_shouldThrowException_whenSkuAlreadyExists(
            String inputSku) {

        // Arrange
        request.setSku(inputSku);

        when(productRepository.existsBySkuIgnoreCase("LAP-001"))
                .thenReturn(true);

        // Act and Assert
        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> productService.createProduct(request, actorId)
        );

        assertEquals(
                "Product with SKU LAP-001 already exists",
                exception.getMessage()
        );

        // Verify
        verify(productRepository)
                .existsBySkuIgnoreCase("LAP-001");

        verify(productRepository, never())
                .saveAndFlush(any(Product.class));

        verifyNoInteractions(categoryRepository, productMapper);
    }

    @Test
    void createProduct_shouldThrowException_whenCategoryNotFound() {

        // TODO 1: Mock SKU existence check returning false
        when(productRepository.existsBySkuIgnoreCase("LAP-001")).thenReturn(false);
        // TODO 2: Mock categoryRepository.findById()
        // Return Optional.empty()
        when(categoryRepository.findById(request.getCategoryId())).thenReturn(Optional.empty());

        // TODO 3: Call createProduct using assertThrows()
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class ,
                () ->productService.createProduct(request,actorId));
        // TODO 4: Verify ResourceNotFoundException message
        assertEquals(
                "Category not found with ID: 1",
                exception.getMessage()
        );
        // TODO 5: Verify categoryRepository.findById()
        verify(categoryRepository)
                .findById(request.getCategoryId());
        // TODO 6: Verify saveAndFlush() never executes
        verify(productRepository, never())
                .saveAndFlush(any(Product.class));

        // TODO 7: Verify no mapper interactions
        verifyNoInteractions(productMapper);
    }
    @Test
    void createProduct_shouldThrowException_whenCategoryIsInactive() {

        // TODO 1: Change existing category status to false
        category.setActive(false);

        // TODO 2: Mock SKU existence check returning false
        when(productRepository.existsBySkuIgnoreCase("LAP-001"))
                .thenReturn(false);

        // TODO 3: Mock categoryRepository.findById()
        // Return Optional.of(category)
        when(categoryRepository.findById(request.getCategoryId()))
                .thenReturn(Optional.of(category));

        // TODO 4: Assert BusinessRuleViolationException
        BusinessRuleViolationException exception = assertThrows(
                BusinessRuleViolationException.class,
                () -> productService.createProduct(request, actorId)
        );

        // TODO 5: Verify exception message
        assertEquals(
                "Cannot assign a product to an inactive category",
                exception.getMessage()
        );

        // TODO 6: Verify category lookup
        verify(categoryRepository)
                .findById(request.getCategoryId());

        // TODO 7: Verify saveAndFlush() never executes
        verify(productRepository, never())
                .saveAndFlush(any(Product.class));

        // TODO 8: Verify no mapper interactions
        verifyNoInteractions(productMapper);
    }
    @Test
    void createProduct_shouldSaveProduct_whenRequestIsValid() {

        // ARRANGE

        // TODO 1: Create Product object returned by mapper
        Product product = Product.builder()
                .sku(request.getSku())
                .name(request.getName())
                .description(request.getDescription())
                .category(category)
                .active(false)
                .build();

        // TODO 2: Create savedProduct with ID 10L
        Product savedProduct = Product.builder()
                .id(10L)
                .sku("LAP-001")
                .name("Dell Laptop")
                .description("Gaming Laptop")
                .category(category)
                .active(true)
                .build();


        // TODO 3: Create expected ProductResponse

        ProductResponse expectedResponse = new ProductResponse();

        expectedResponse.setId(10L);
        expectedResponse.setSku("LAP-001");
        expectedResponse.setName("Dell Laptop");
        expectedResponse.setDescription("Gaming Laptop");
        expectedResponse.setCategoryId(1L);
        expectedResponse.setCategoryName("Electronics");
        expectedResponse.setSellingPrice(new BigDecimal("55000.00"));
        expectedResponse.setLowStockThreshold(10);
        expectedResponse.setActive(true);


        // TODO 4: Mock SKU existence returning false
        when(productRepository.existsBySkuIgnoreCase("LAP-001"))
                .thenReturn(false);

        // TODO 5: Mock category lookup returning category
        when(categoryRepository.findById(request.getCategoryId()))
                .thenReturn(Optional.of(category));

        // TODO 6: Mock mapper.toEntity()
        when(productMapper.toEntity(request , category)).thenReturn(product);
        // TODO 7: Mock repository.saveAndFlush()
        when(productRepository.saveAndFlush(any(Product.class)))
                .thenReturn(savedProduct);

        // TODO 8: Mock mapper.toResponse()
        when(productMapper.toResponse(savedProduct))
                .thenReturn(expectedResponse);

        // ACT

        // TODO 9: Call createProduct()
        ProductResponse actualResponse =
                productService.createProduct(request, actorId);
        // ASSERT

        // TODO 10: Verify returned response
        assertNotNull(actualResponse);
        // ARGUMENT CAPTOR

        assertEquals(10L, actualResponse.getId());
        assertEquals("LAP-001", actualResponse.getSku());
        assertEquals("Dell Laptop", actualResponse.getName());
        assertEquals("Gaming Laptop", actualResponse.getDescription());
        assertEquals(1L, actualResponse.getCategoryId());
        assertEquals("Electronics", actualResponse.getCategoryName());
        assertEquals(new BigDecimal("55000.00"),
                actualResponse.getSellingPrice());
        assertEquals(10, actualResponse.getLowStockThreshold());
        assertTrue(actualResponse.getActive());


        // =========================
        // ARGUMENT CAPTOR
        // =========================

        // TODO 11: Create ArgumentCaptor<Product>

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);

        // TODO 12: Capture product passed to saveAndFlush()

        verify(productRepository).saveAndFlush(productCaptor.capture());
        // TODO 13: Retrieve captured product

        Product capturedProduct = productCaptor.getValue();

        // TODO 14: Verify normalized SKU and name
        assertEquals("LAP-001", capturedProduct.getSku());
        assertEquals("Dell Laptop", capturedProduct.getName());

        // TODO 15: Verify active status
        assertTrue(capturedProduct.getActive());

        // TODO 16: Verify createdBy and updatedBy
        assertEquals(actorId, capturedProduct.getCreatedBy());
        assertEquals(actorId, capturedProduct.getUpdatedBy());

        // Verify category reference
        assertSame(category, capturedProduct.getCategory());


        // =========================
        // VERIFY
        // =========================

        // TODO 17: Verify repository and mapper interactions

        verify(productRepository)
                .existsBySkuIgnoreCase("LAP-001");

        verify(categoryRepository)
                .findById(request.getCategoryId());

        verify(productMapper)
                .toEntity(request , category);


        verify(productMapper)
                .toResponse(savedProduct);


    }
    @ParameterizedTest
    @ValueSource(longs = {100L, 200L, 999L})
    void getProductById_shouldThrowException_whenProductNotFound(
            Long id) {

        // TODO 1: Mock findById returning Optional.empty()
        when(productRepository.findById(id))
                .thenReturn(Optional.empty());

        // TODO 2: Assert ResourceNotFoundException
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> productService.getProductById(id)
        );

        // TODO 3: Verify dynamic exception message
        assertEquals(
                "Product not found with ID: " + id,
                exception.getMessage()
        );

        // TODO 4: Verify repository interaction
        verify(productRepository).findById(id);

        // TODO 5: Verify no mapper interactions
        verifyNoInteractions(productMapper);
    }
    @ParameterizedTest
    @CsvSource({
            "true, false, false, 1",
            "false, true, true, 1",
            "true, true, true, 0",
            "false, false, false, 0"
    })
    void updateProductStatus_shouldHandleStatusChanges(
            boolean currentStatus,
            boolean requestedStatus,
            boolean expectedStatus,
            int expectedFlushCount) {

        // ARRANGE

        Long id = 10L;

        // TODO 1: Create existing product
        // Set active using currentStatus
        // Assign category
        // Set updatedBy to 99L

        Product product = Product.builder()
                .id(id)
                .name("Dell Laptop")
                .category(category)
                .active(currentStatus)
                .updatedBy(99L)
                .build();

        // TODO 2: Create ProductStatusRequest
        // Set active using requestedStatus
        ProductStatusRequest statusRequest =
                new ProductStatusRequest();
        statusRequest.setActive(requestedStatus);
        // TODO 3: Create expected ProductResponse
        ProductResponse expectedResponse = new ProductResponse();

        expectedResponse.setId(id);
        expectedResponse.setName("Dell Laptop");
        expectedResponse.setActive(expectedStatus);
        expectedResponse.setCategoryId(category.getId());
        expectedResponse.setCategoryName(category.getName());
        // TODO 4: Mock productRepository.findById()
        when(productRepository.findById(id))
                .thenReturn(Optional.of(product));
        // TODO 5: Mock category lookup only when activating
        if (!currentStatus && requestedStatus) {

            when(categoryRepository.findById(category.getId()))
                    .thenReturn(Optional.of(category));
        }
        // TODO 6: Mock productMapper.toResponse()
        when(productMapper.toResponse(product))
                .thenReturn(expectedResponse);
        // ACT

        // TODO 7: Call updateProductStatus()
        ProductResponse actualResponse =
                productService.updateProductStatus(
                        id,
                        statusRequest,
                        actorId
                );
        // ASSERT

        assertNotNull(actualResponse);

        // TODO 9: Verify product active status
        assertEquals(expectedStatus, product.getActive());

        // TODO 10: Verify updatedBy
        if (currentStatus != requestedStatus) {

            assertEquals(actorId, product.getUpdatedBy());

        } else {

            assertEquals(99L, product.getUpdatedBy());
        }


        // =========================
        // VERIFY
        // =========================

        // TODO 11: Verify repository lookup
        verify(productRepository).findById(id);

        // TODO 12: Verify flush invocation count
        verify(productRepository, times(expectedFlushCount))
                .flush();

        // TODO 13: Verify mapper interaction
        verify(productMapper).toResponse(product);

    }
    @Test
    void updateProductStatus_shouldThrowException_whenActivatingUnderInactiveCategory() {

        // Arrange
        Long id = 10L;

        // TODO 1: Set category status to false
        category.setActive(false);
        // TODO 2: Create inactive product
        // Assign category and updatedBy = 99L

        Product product = Product.builder()
                .id(id)
                .name("Dell Laptop")
                .category(category)
                .active(false)
                .updatedBy(99L)
                .build();
        // TODO 3: Create ProductStatusRequest
        // Set active to true
        ProductStatusRequest statusRequest = new ProductStatusRequest();
        statusRequest.setActive(true);
        // TODO 4: Mock productRepository.findById()
        when(productRepository.findById(id))
                .thenReturn(Optional.of(product));

        // TODO 5: Mock categoryRepository.findById()
        when(categoryRepository.findById(category.getId()))
                .thenReturn(Optional.of(category));

        // Act and Assert

        // TODO 6: Assert BusinessRuleViolationException
        BusinessRuleViolationException exception = assertThrows(BusinessRuleViolationException.class ,
                ()->productService.updateProductStatus(
                        id,
                        statusRequest,
                        actorId
                ));
        // TODO 7: Verify exception message
        assertEquals(
                "Cannot assign a product to an inactive category",
                exception.getMessage()
        );
        // TODO 8: Verify product remains inactive
        assertFalse(product.getActive());
        // TODO 9: Verify updatedBy remains unchanged
        assertEquals(99L, product.getUpdatedBy());
        // Verify

        // TODO 10: Verify product lookup
        verify(productRepository).findById(id);

        // TODO 11: Verify category lookup
        verify(categoryRepository).findById(category.getId());

        // TODO 12: Verify flush never executes
        verify(productRepository, never()).flush();

        // TODO 13: Verify no mapper interactions
        verifyNoInteractions(productMapper);
    }
    @ParameterizedTest
    @ValueSource(longs = {100L, 500L, 999L})
    void updateProductStatus_shouldThrowException_whenProductNotFound(
            Long id) {

        // =========================
        // ARRANGE
        // =========================

        // TODO 1: Create ProductStatusRequest
        ProductStatusRequest statusRequest = new ProductStatusRequest();
        statusRequest.setActive(false);

        // TODO 2: Mock product lookup returning Optional.empty()
        when(productRepository.findById(id))
                .thenReturn(Optional.empty());


        // =========================
        // ACT AND ASSERT
        // =========================

        // TODO 3: Assert ResourceNotFoundException
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> productService.updateProductStatus(
                        id,
                        statusRequest,
                        actorId
                )
        );

        // TODO 4: Verify dynamic exception message
        assertEquals(
                "Product not found with ID: " + id,
                exception.getMessage()
        );


        // =========================
        // VERIFY
        // =========================

        // TODO 5: Verify product lookup
        verify(productRepository).findById(id);

        // TODO 6: Verify flush never executes
        verify(productRepository, never()).flush();

        // TODO 7: Verify no category repository interactions
        verifyNoInteractions(categoryRepository);

        // TODO 8: Verify no mapper interactions
        verifyNoInteractions(productMapper);
    }

    @Test
    void getProductById_shouldReturnProduct_whenProductExists() {

        // Arrange
        Long id = 10L;

        Product product = Product.builder()
                .id(10L)
                .sku("LAP-001")
                .name("Dell Laptop")
                .category(category)
                .active(true)
                .build();

        ProductResponse expectedResponse = new ProductResponse();

        expectedResponse.setId(10L);
        expectedResponse.setSku("LAP-001");
        expectedResponse.setName("Dell Laptop");
        expectedResponse.setCategoryId(category.getId());
        expectedResponse.setCategoryName(category.getName());
        expectedResponse.setActive(true);

        when(productRepository.findById(id))
                .thenReturn(Optional.of(product));

        when(productMapper.toResponse(any(Product.class)))
                .thenReturn(expectedResponse);

        // Act
        ProductResponse actualResponse =
                productService.getProductById(id);

        // Assert
        assertNotNull(actualResponse);

        assertSame(expectedResponse, actualResponse);

        assertEquals(10L, actualResponse.getId());
        assertEquals("LAP-001", actualResponse.getSku());
        assertEquals("Dell Laptop", actualResponse.getName());

        // Verify
        verify(productRepository).findById(id);

        verify(productMapper).toResponse(any(Product.class));

        verify(productRepository, never()).flush();

        verifyNoInteractions(categoryRepository);
    }
    @ParameterizedTest
    @ValueSource(longs = {100L, 200L, 999L})
    void updateProduct_shouldThrowException_whenProductNotFound(
            Long id) {

        // TODO 1: Create ProductUpdateRequest
        ProductUpdateRequest request = ProductUpdateRequest.builder()
                .name("Dell Laptop Pro")
                .categoryId(1L)
                .sellingPrice(new BigDecimal("65000"))
                .lowStockThreshold(5)
                .build();

        // TODO 2: Mock product lookup returning Optional.empty()
        when(productRepository.findById(id))
                .thenReturn(Optional.empty());


        // =========================
        // ACT AND ASSERT
        // =========================

        // TODO 3: Assert ResourceNotFoundException
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> productService.updateProduct(id, request, actorId)
        );

        // TODO 4: Verify dynamic exception message
        assertEquals(
                "Product not found with ID: " + id,
                exception.getMessage()
        );


        // =========================
        // VERIFY
        // =========================

        // TODO 5: Verify product lookup
        verify(productRepository).findById(id);

        // TODO 6: Verify flush never executes
        verify(productRepository, never()).flush();

        // TODO 7: Verify no interactions with categoryRepository
        // and productMapper
        verifyNoInteractions(categoryRepository, productMapper);

    }

    @Test
    void updateProduct_shouldUpdateProduct_whenRequestIsValid() {

        // Arrange
        ProductServiceImpl service = new ProductServiceImpl(
                productRepository,
                categoryRepository,
                new ProductMapper()
        );

        Product product = createExistingProduct();

        ProductUpdateRequest updateRequest = createUpdateRequest();

        Category newCategory = Category.builder()
                .id(2L)
                .name("Computers")
                .active(true)
                .build();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(newCategory));

        // Act
        ProductResponse response = service.updateProduct(
                10L, updateRequest, actorId);

        // Assert
        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertEquals("Dell Laptop Pro", response.getName());
        assertEquals("Updated Gaming Laptop",
                response.getDescription());

        assertEquals(new BigDecimal("65000.00"),
                response.getSellingPrice());

        assertEquals(5, response.getLowStockThreshold());
        assertEquals(2L, response.getCategoryId());
        assertEquals("Computers", response.getCategoryName());

        // Verify updated fields
        assertSame(newCategory, product.getCategory());
        assertEquals(actorId, product.getUpdatedBy());

        // Verify preserved fields
        assertEquals("LAP-001", product.getSku());
        assertEquals(99L, product.getCreatedBy());
        assertTrue(product.getActive());

        // Verify
        verify(productRepository).findById(10L);
        verify(categoryRepository).findById(2L);
        verify(productRepository).flush();
    }
    @Test
    void updateProduct_shouldThrowException_whenCategoryNotFound() {

        // Arrange
        Product product = createExistingProduct();

        ProductUpdateRequest updateRequest = createUpdateRequest();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(categoryRepository.findById(2L))
                .thenReturn(Optional.empty());

        // Act and Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> productService.updateProduct(
                        10L, updateRequest, actorId)
        );

        assertEquals(
                "Category not found with ID: 2",
                exception.getMessage()
        );

        // Verify unchanged entity
        assertEquals("Dell Laptop", product.getName());
        assertEquals(99L, product.getUpdatedBy());
        assertSame(category, product.getCategory());

        // Verify
        verify(productRepository).findById(10L);
        verify(categoryRepository).findById(2L);
        verify(productRepository, never()).flush();

        verifyNoInteractions(productMapper);
    }
    @Test
    void updateProduct_shouldThrowException_whenCategoryIsInactive() {

        // Arrange
        Product product = createExistingProduct();

        ProductUpdateRequest updateRequest = createUpdateRequest();

        Category inactiveCategory = Category.builder()
                .id(2L)
                .name("Computers")
                .active(false)
                .build();

        when(productRepository.findById(10L))
                .thenReturn(Optional.of(product));

        when(categoryRepository.findById(2L))
                .thenReturn(Optional.of(inactiveCategory));

        // Act and Assert
        BusinessRuleViolationException exception = assertThrows(
                BusinessRuleViolationException.class,
                () -> productService.updateProduct(
                        10L, updateRequest, actorId)
        );

        assertEquals(
                "Cannot assign a product to an inactive category",
                exception.getMessage()
        );

        // Verify unchanged entity
        assertEquals("Dell Laptop", product.getName());
        assertEquals("LAP-001", product.getSku());
        assertEquals(99L, product.getUpdatedBy());
        assertSame(category, product.getCategory());

        // Verify
        verify(productRepository).findById(10L);
        verify(categoryRepository).findById(2L);
        verify(productRepository, never()).flush();

        verifyNoInteractions(productMapper);
    }
    @Test
    void getProducts_shouldReturnAllProducts_whenNoFiltersProvided() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        Product product = createExistingProduct();

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                pageable,
                1
        );

        ProductResponse expectedResponse = new ProductResponse();
        expectedResponse.setId(10L);
        expectedResponse.setName("Dell Laptop");
        expectedResponse.setSku("LAP-001");

        when(productRepository.findAll(
                ArgumentMatchers.<Specification<Product>>any(),
                eq(pageable)
        )).thenReturn(productPage);

        when(productMapper.toResponse(product))
                .thenReturn(expectedResponse);

        // Act
        Page<ProductResponse> response = productService.getProducts(
                null,
                null,
                null,
                null,
                null,
                pageable
        );

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getTotalPages());
        assertEquals(0, response.getNumber());
        assertEquals(10, response.getSize());

        assertSame(expectedResponse,
                response.getContent().get(0));

        assertEquals("Dell Laptop",
                response.getContent().get(0).getName());

        // Verify
        verify(productRepository).findAll(
                ArgumentMatchers.<Specification<Product>>any(),
                eq(pageable)
        );

        verify(productMapper).toResponse(product);
    }
    @Test
    void getProducts_shouldReturnMappedPage_whenAllFiltersProvided() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        Product product = createExistingProduct();

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                pageable,
                1
        );

        ProductResponse expectedResponse = new ProductResponse();
        expectedResponse.setId(10L);
        expectedResponse.setName("Dell Laptop");
        expectedResponse.setSku("LAP-001");
        expectedResponse.setActive(true);
        expectedResponse.setCategoryId(1L);
        expectedResponse.setSellingPrice(
                new BigDecimal("55000.00"));

        when(productRepository.findAll(
                ArgumentMatchers.<Specification<Product>>any(),
                eq(pageable)
        )).thenReturn(productPage);

        when(productMapper.toResponse(product))
                .thenReturn(expectedResponse);

        // Act
        Page<ProductResponse> response = productService.getProducts(
                "  laptop  ",
                1L,
                true,
                new BigDecimal("30000"),
                new BigDecimal("70000"),
                pageable
        );

        // Assert
        assertNotNull(response);
        assertEquals(1, response.getTotalElements());
        assertEquals(1, response.getContent().size());

        ProductResponse actualResponse =
                response.getContent().get(0);

        assertSame(expectedResponse, actualResponse);
        assertEquals("Dell Laptop", actualResponse.getName());
        assertEquals(1L, actualResponse.getCategoryId());
        assertTrue(actualResponse.getActive());

        assertEquals(
                new BigDecimal("55000.00"),
                actualResponse.getSellingPrice()
        );

        // Verify
        verify(productRepository).findAll(
                ArgumentMatchers.<Specification<Product>>any(),
                eq(pageable)
        );

        verify(productMapper).toResponse(product);
    }
    @Test
    void getProducts_shouldThrowException_whenMinPriceExceedsMaxPrice() {

        // Arrange
        Pageable pageable = PageRequest.of(0, 10);

        BigDecimal minPrice = new BigDecimal("80000");
        BigDecimal maxPrice = new BigDecimal("30000");

        // Act and Assert
        InvalidRequestException exception = assertThrows(
                InvalidRequestException.class,
                () -> productService.getProducts(
                        null,
                        null,
                        null,
                        minPrice,
                        maxPrice,
                        pageable
                )
        );

        assertEquals(
                "Minimum price cannot be greater than maximum price",
                exception.getMessage()
        );

        // Verify
        verifyNoInteractions(
                productRepository,
                categoryRepository,
                productMapper
        );
    }




    private Product createExistingProduct() {

        return Product.builder()
                .id(10L)
                .sku("LAP-001")
                .name("Dell Laptop")
                .description("Gaming Laptop")
                .category(category)
                .sellingPrice(new BigDecimal("55000.00"))
                .lowStockThreshold(10)
                .active(true)
                .createdBy(99L)
                .updatedBy(99L)
                .build();
    }

    private ProductUpdateRequest createUpdateRequest() {

        return ProductUpdateRequest.builder()
                .name("  Dell Laptop Pro  ")
                .description("Updated Gaming Laptop")
                .categoryId(2L)
                .sellingPrice(new BigDecimal("65000.00"))
                .lowStockThreshold(5)
                .build();
    }

}
//mvn test -Dtest=ProductServiceImplTest