package com.sioms.catalog.service;

import com.sioms.catalog.dto.request.ProductCreateRequest;
import com.sioms.catalog.dto.request.ProductStatusRequest;
import com.sioms.catalog.dto.request.ProductUpdateRequest;
import com.sioms.catalog.dto.response.ProductResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

public interface ProductService {

     ProductResponse createProduct(ProductCreateRequest request , Long actorId);

     ProductResponse getProductById(Long id);

     Page<ProductResponse> getProducts(String search, Long categoryId,
                                             Boolean active, BigDecimal  minPrice, BigDecimal maxPrice, Pageable pageable);
     ProductResponse updateProduct(Long id , ProductUpdateRequest request , Long actorId);

     ProductResponse updateProductStatus(Long id , ProductStatusRequest request , Long actorId);
}
