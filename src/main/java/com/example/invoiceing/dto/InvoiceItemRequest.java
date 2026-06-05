package com.example.invoiceing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record InvoiceItemRequest(
    @NotBlank String description,
    @NotNull @Positive Integer quantity,
    @NotNull @Positive BigDecimal unitPrice
) {}
