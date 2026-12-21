package com.sioms.catalog.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductStatusRequest {

    @NotNull
    private Boolean active ;
}
