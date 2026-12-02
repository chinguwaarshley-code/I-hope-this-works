package com.sneakylink.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ShoeUpdateRequest(
        @NotBlank String name,
        @NotBlank String brand,
        @NotBlank String category,
        @NotBlank String colorway,
        @NotBlank String material,
        @DecimalMin("3.5") @DecimalMax("16.0") Double minSize,
        @DecimalMin("4.0") @DecimalMax("18.0") Double maxSize,
        @NotNull @DecimalMin("1.00") BigDecimal price,
        @Min(0) Integer stockQuantity,
        @NotBlank String imageUrl,
        @NotBlank String description,
        Boolean featured
) {}
