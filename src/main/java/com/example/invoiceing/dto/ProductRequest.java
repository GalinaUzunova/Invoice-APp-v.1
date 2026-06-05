package com.example.invoiceing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;

public record ProductRequest(
    @NotBlank String name,
    String description,
    @NotNull @PositiveOrZero Integer quantity,
    @NotBlank String skuCode,
    @NotNull BigDecimal price
) {}
