package com.sneakylink.dto;

import jakarta.validation.constraints.*;

public record CartItemRequest(
        @NotNull Long shoeId,
        @NotBlank String selectedSize,
        @Min(1) @Max(20) Integer quantity
) {}
