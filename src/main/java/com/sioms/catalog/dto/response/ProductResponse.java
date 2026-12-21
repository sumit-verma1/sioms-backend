package com.sioms.catalog.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductResponse {

    private Long id;

    private String sku;

    private String name;

    private String description;

    private Long categoryId;

    private String categoryName;

    private BigDecimal sellingPrice;

    private Integer lowStockThreshold;

    private Boolean active;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;


}
