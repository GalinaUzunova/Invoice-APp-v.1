package com.example.invoiceing.service;

import com.example.invoiceing.model.Quotation;
import java.math.BigDecimal;

public interface QuotationService {
    Quotation createQuotation(String itemName, Integer quantity, BigDecimal price);
}
