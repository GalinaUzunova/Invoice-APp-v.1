package com.example.invoiceing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CalculatorRequest(
    @NotBlank String productName,
    @NotNull BigDecimal unitPrice,
    @NotNull BigDecimal sellingPrice
) {}
