package com.sioms.catalog.mapper;

import com.sioms.catalog.dto.request.ProductCreateRequest;
import com.sioms.catalog.dto.request.ProductUpdateRequest;
import com.sioms.catalog.dto.response.ProductResponse;
import com.sioms.catalog.entity.Category;
import com.sioms.catalog.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductCreateRequest request, Category category) {

        return Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .sku(request.getSku())
                .sellingPrice(request.getSellingPrice())
                .lowStockThreshold(request.getLowStockThreshold())
                .category(category)
                .build();

    }

    public ProductResponse toResponse(Product product) {

        ProductResponse response = new ProductResponse();

        response.setId(product.getId());
        response.setName(product.getName());
        response.setCategoryId(product.getCategory().getId());
        response.setCategoryName(product.getCategory().getName());
        response.setSku(product.getSku());
        response.setDescription(product.getDescription());
        response.setSellingPrice(product.getSellingPrice());
        response.setLowStockThreshold(product.getLowStockThreshold());
        response.setActive(product.getActive());
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());

        return response;
    }

    public void updateEntity(Product product,
                             ProductUpdateRequest request,
                             Category category) {

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(category);
        product.setSellingPrice(request.getSellingPrice());
        product.setLowStockThreshold(request.getLowStockThreshold());

    }

}
