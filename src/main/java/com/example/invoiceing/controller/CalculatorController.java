package com.example.invoiceing.controller;

import com.example.invoiceing.dto.CalculatorRequest;
import com.example.invoiceing.dto.CalculatorResponse;
import com.example.invoiceing.model.Calculator;
import com.example.invoiceing.repository.CalculatorRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/calculators")
public class CalculatorController {

    private final CalculatorRepository calculatorRepository;

    public CalculatorController(CalculatorRepository calculatorRepository) {
        this.calculatorRepository = calculatorRepository;
    }

    @GetMapping
    public List<CalculatorResponse> list() {
        return calculatorRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public CalculatorResponse get(@PathVariable Long id) {
        return calculatorRepository.findById(id).map(this::toResponse).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    public ResponseEntity<CalculatorResponse> create(@Valid @RequestBody CalculatorRequest request) {
        Calculator c = new Calculator();
        c.setProductName(request.productName());
        c.setUnitPrice(request.unitPrice());
        c.setSellingPrice(request.sellingPrice());
        Calculator saved = calculatorRepository.save(c);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @PutMapping("/{id}")
    public CalculatorResponse update(@PathVariable Long id, @Valid @RequestBody CalculatorRequest request) {
        Calculator c = calculatorRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        c.setProductName(request.productName());
        c.setUnitPrice(request.unitPrice());
        c.setSellingPrice(request.sellingPrice());
        return toResponse(calculatorRepository.save(c));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        calculatorRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private CalculatorResponse toResponse(Calculator c) {
        return new CalculatorResponse(c.getId(), c.getProductName(), c.getUnitPrice(), c.getSellingPrice());
    }
}
