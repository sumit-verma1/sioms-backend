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
import com.sioms.catalog.service.ProductService;
import com.sioms.catalog.specification.ProductSpecification;
import com.sioms.shared.exception.BusinessRuleViolationException;
import com.sioms.shared.exception.DuplicateResourceException;
import com.sioms.shared.exception.InvalidRequestException;
import com.sioms.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse createProduct(
            ProductCreateRequest request, Long actorId) {

        // TODO 1: Normalize SKU
        String sku = request.getSku().strip().toUpperCase(Locale.ROOT);
        // TODO 2: Remove surrounding spaces from name
        String name = request.getName().strip();
        // TODO 3: Check duplicate SKU
        if (productRepository.existsBySkuIgnoreCase(sku)) {
            throw new DuplicateResourceException(
                    "Product with SKU " + sku + " already exists"
            );
        }
        // TODO 4: Retrieve category or throw exception
        // TODO 5: Check whether category is active
        Category category = findActiveCategoryOrThrow(request.getCategoryId());
        // TODO 6: Convert request into Product entity
        Product product = productMapper.toEntity(request , category);
        // TODO 7: Assign normalized SKU and name
        product.setSku(sku);
        product.setName(name);
        // TODO 8: Set active and audit fields
        product.setActive(true);
        product.setCreatedBy(actorId);
        product.setUpdatedBy(actorId);
        // TODO 9: Save and flush
        Product savedProduct = productRepository.saveAndFlush(product);
        // TODO 10: Convert saved entity into response
        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long id) {


        Product product = findProductOrThrow(id);

        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductResponse> getProducts(
            String search,
            Long categoryId,
            Boolean active,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable) {

        // TODO 1: Validate minimum and maximum price range
        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {

            throw new InvalidRequestException(
                    "Minimum price cannot be greater than maximum price"
            );
        }
        // TODO 2: Create unrestricted Specification
        Specification<Product> spec = Specification.unrestricted();
        // TODO 3: Add keyword filter if search is not blank
        if(search != null && !search.isBlank()){
            spec = spec.and(ProductSpecification.containsKeyword(search));
        }
        // TODO 4: Add category filter if categoryId is present
        if (categoryId != null){
            spec = spec.and(ProductSpecification.hasCategoryId(categoryId));
        }
        // TODO 5: Add active filter if active is present
        if (active != null){
            spec = spec.and(ProductSpecification.hasActiveStatus(active));
        }
        // TODO 6: Add minimum price filter if present
        if (minPrice != null) {
            spec = spec.and(
                    ProductSpecification.hasMinPrice(minPrice)
            );
        }
        // TODO 7: Add maximum price filter if present
        if (maxPrice != null) {
            spec = spec.and(
                    ProductSpecification.hasMaxPrice(maxPrice)
            );
        }
        // TODO 8: Execute repository query with pagination
        Page<Product> products=productRepository.findAll(spec , pageable);
        // TODO 9: Convert Page<Product> into Page<ProductResponse>
        return products.map(productMapper::toResponse);
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductUpdateRequest request, Long actorId) {

        // TODO 1: Find existing product
        Product product = findProductOrThrow(id);
        // TODO 2: Normalize product name
        String name = request.getName().strip();
        // TODO 3: Find requested category
        // TODO 4: Validate category is active
        Category category = findActiveCategoryOrThrow(request.getCategoryId());
        // TODO 5: Update entity using mapper
        productMapper.updateEntity(product , request , category );
        // TODO 6: Assign normalized name
        product.setName(name);
        // TODO 7: Update modified-by audit field
        product.setUpdatedBy(actorId);
        // TODO 8: Flush changes
        productRepository.flush();
        // TODO 9: Return mapped response
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse updateProductStatus(
            Long id, ProductStatusRequest request, Long actorId) {

        // TODO 1: Retrieve existing product
        Product product = findProductOrThrow(id);

        // TODO 2: Check whether requested status
        // is already the current status
        if (Objects.equals(product.getActive(), request.getActive())) {

            // TODO 3: Return existing response if unchanged
            return productMapper.toResponse(product);
        }

        // TODO 4: If activating, validate category status
        if (Boolean.TRUE.equals(request.getActive())) {
            findActiveCategoryOrThrow(product.getCategory().getId());
        }

        // TODO 5: Update product status
        product.setActive(request.getActive());

        // TODO 6: Set updatedBy
        product.setUpdatedBy(actorId);

        // TODO 7: Flush changes
        productRepository.flush();

        // TODO 8: Return response
        return productMapper.toResponse(product);
    }

    private Product findProductOrThrow(Long id) {

        // TODO: Retrieve product or throw
        // ResourceNotFoundException
        return productRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Product not found with ID: " + id));
    }
    private Category findActiveCategoryOrThrow(Long categoryId) {

        // TODO 1: Retrieve category or throw ResourceNotFoundException
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with ID: " + categoryId
                ));
        // TODO 2: Check whether category is active
        // TODO 3: Throw BusinessRuleViolationException if inactive
        if (!Boolean.TRUE.equals(category.getActive())) {
            throw new BusinessRuleViolationException(
                    "Cannot assign a product to an inactive category"
            );
        }
        // TODO 4: Return category
        return  category;
    }

}