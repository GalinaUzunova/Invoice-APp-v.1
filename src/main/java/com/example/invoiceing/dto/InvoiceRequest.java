package com.example.invoiceing.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.util.List;

public record InvoiceRequest(
    String invoiceNumber,
    @NotEmpty List<InvoiceItemRequest> items
) {}
