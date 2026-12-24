package com.sioms.catalog.specification;

import com.sioms.catalog.entity.Product;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.Locale;

public class ProductSpecification {

    public static Specification<Product> hasActiveStatus(Boolean active) {

        return (root, query, cb) ->
                cb.equal(root.get("active"), active);
    }
    public static Specification<Product> hasCategoryId(
            Long categoryId) {

        // TODO: Compare category ID
        return (root, query, cb)->cb.equal(root.get("category").get("id"), categoryId);
    }
    public static Specification<Product> hasMinPrice(
            BigDecimal minPrice) {

        // TODO: Compare minimum price
        return (root, query, cb) ->
                cb.greaterThanOrEqualTo(
                        root.get("sellingPrice"),
                        minPrice
                );
    }
    public static Specification<Product> hasMaxPrice(
            BigDecimal maxPrice) {

        // TODO: Compare maximum price
        return (root, query, cb) ->
                cb.lessThanOrEqualTo(
                        root.get("sellingPrice"),
                        maxPrice
                );
    }
    public static Specification<Product> containsKeyword(
            String search) {

        // TODO 1: Remove surrounding spaces
        // TODO 2: Convert search into lowercase
        // TODO 3: Add percentage wildcards
        String pattern = "%" + search.strip()
                .toLowerCase(Locale.ROOT) + "%";
        return (root, query, cb) -> cb.or(

                // TODO 4: Search within product name
                cb.like(
                        cb.lower(root.get("name")), pattern),
                // TODO 5: Search within product SKU
                cb.like(
                        cb.lower(root.get("sku")),
                        pattern
                )
        );
    }
}