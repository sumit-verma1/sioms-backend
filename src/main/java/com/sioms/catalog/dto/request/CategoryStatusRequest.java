package com.sioms.catalog.dto.request;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CategoryStatusRequest {

    @NotNull(message = "Active status is required")
    private Boolean active;

}
