package com.example.invoiceing.dto;

import java.math.BigDecimal;

public record InvoiceItemResponse(
    Long id,
    String description,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal amount
) {}
