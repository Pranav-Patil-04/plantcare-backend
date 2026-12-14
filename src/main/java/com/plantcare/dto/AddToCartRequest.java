package com.plantcare.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record AddToCartRequest(
        @NotBlank(message = "productId is required") String productId,
        @Min(value = 1, message = "qty must be at least 1") @Max(value = 99, message = "qty can be at most 99") Integer qty) {
    public int qtyOrDefault() { return qty == null ? 1 : qty; }
}
