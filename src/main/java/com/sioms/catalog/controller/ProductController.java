package com.sioms.catalog.controller;


import com.sioms.catalog.dto.request.ProductCreateRequest;
import com.sioms.catalog.dto.request.ProductStatusRequest;
import com.sioms.catalog.dto.request.ProductUpdateRequest;
import com.sioms.catalog.dto.response.ProductResponse;

import com.sioms.catalog.service.ProductService;
import com.sioms.shared.response.PageResponse;

import com.sioms.shared.util.PaginationUtils;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/products")
@Profile("dev")
public class ProductController {

    private final ProductService productService;
    private final Long actorId;

    public ProductController(
            ProductService productService,
            @Value("${sioms.audit.actor-id}") Long actorId) {

        this.productService = productService;
        this.actorId = actorId;

    }

    private static final Set<String> ALLOWED_SORT_FIELDS =
            Set.of("id", "name", "sku", "sellingPrice",
                    "createdAt", "updatedAt");

    @GetMapping
    public ResponseEntity<PageResponse<ProductResponse>> getProducts(

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String search,
            // TODO: categoryId (Long)
            @RequestParam(required = false) Long categoryId,
            // TODO: active (Boolean)
            @RequestParam(required = false) Boolean active,
            // TODO: minPrice (BigDecimal)
            @RequestParam(required = false) BigDecimal minPrice,
            // TODO: maxPrice (BigDecimal)
            @RequestParam(required = false) BigDecimal maxPrice
    ) {

        Pageable pageable = PaginationUtils.createPageable(
                page,
                size,
                sortBy,
                sortDir,
                ALLOWED_SORT_FIELDS
        );

        // TODO 1: Call productService.getProducts()
        // Store result in Page<ProductResponse>
        Page<ProductResponse> response = productService.getProducts(search, categoryId, active, minPrice, maxPrice, pageable);
        // TODO 2: Convert Page into PageResponse
        // Use PageResponse.from()
        PageResponse<ProductResponse> pageResponse = PageResponse.from(response);
        // TODO 3: Return HTTP 200 with response

        return ResponseEntity.ok(pageResponse);
    }
    @PostMapping
    public ResponseEntity<ProductResponse> createProduct(
            @Valid @RequestBody ProductCreateRequest request) {

        ProductResponse response =
                productService.createProduct(request, actorId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    // 2. Get Product by ID
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getProductById(
            @PathVariable Long id) {

        ProductResponse response =
                productService.getProductById(id);

        return ResponseEntity.ok(response);
    }

    // 3. Update Product
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductUpdateRequest request) {

        ProductResponse response =
                productService.updateProduct(id, request, actorId);

        return ResponseEntity.ok(response);
    }

    // 4. Update Product Status
    @PatchMapping("/{id}/status")
    public ResponseEntity<ProductResponse> updateProductStatus(
            @PathVariable Long id,
            @Valid @RequestBody ProductStatusRequest request) {

        ProductResponse response =
                productService.updateProductStatus(id, request, actorId);

        return ResponseEntity.ok(response);
    }

}
