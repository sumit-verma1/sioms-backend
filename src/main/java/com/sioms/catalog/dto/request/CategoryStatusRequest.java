package com.sioms.catalog.dto.request;

import com.sioms.catalog.entity.Category;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategoryStatusRequest {

    @NotNull(message = "Active status is required")
    private Boolean active;

}
