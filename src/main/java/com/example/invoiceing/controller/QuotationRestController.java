package com.example.invoiceing.controller;

import com.example.invoiceing.model.Quotation;
import com.example.invoiceing.repository.QuotationRepository;
import com.example.invoiceing.service.QuotationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/quotations")
public class QuotationRestController {

    private final QuotationRepository quotationRepository;
    private final QuotationService quotationService;

    public QuotationRestController(QuotationRepository quotationRepository, QuotationService quotationService) {
        this.quotationRepository = quotationRepository;
        this.quotationService = quotationService;
    }

    @GetMapping
    public List<Quotation> list() {
        return quotationRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<Quotation> create(@RequestBody Quotation request) {
        Quotation created = quotationService.createQuotation(request.getItemName(), request.getQuantity(), request.getPrice());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
