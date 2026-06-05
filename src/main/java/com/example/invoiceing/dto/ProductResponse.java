package com.example.invoiceing.dto;

import java.math.BigDecimal;

public record ProductResponse(
    Long id,
    String name,
    String description,
    Integer quantity,
    String skuCode,
    BigDecimal price
) {}
