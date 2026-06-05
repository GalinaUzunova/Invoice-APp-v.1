package com.example.invoiceing.dto;

import java.math.BigDecimal;

public record QuotationResponse(
    Long id,
    String itemName,
    Integer quantity,
    BigDecimal price
) {}
