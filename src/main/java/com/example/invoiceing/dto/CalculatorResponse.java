package com.example.invoiceing.dto;

import java.math.BigDecimal;

public record CalculatorResponse(
    Long id,
    String productName,
    BigDecimal unitPrice,
    BigDecimal sellingPrice
) {}
