package com.harshit.ecommerce.DTO;

import jakarta.validation.constraints.*;

public record CartItemRequest(
        @NotNull Long productId,
        @NotNull @Min(1) @Max(100) Integer quantity
) {}