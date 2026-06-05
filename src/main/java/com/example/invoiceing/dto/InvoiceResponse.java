package com.example.invoiceing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record InvoiceResponse(
    Long id,
    String invoiceNumber,
    List<InvoiceItemResponse> items,
    LocalDateTime createdAt
) {}
