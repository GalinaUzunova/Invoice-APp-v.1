package com.example.invoiceing.controller;

import com.example.invoiceing.repository.CalculatorRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
import com.example.invoiceing.model.Calculator;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Optional;

@Controller
public class CalculatorViewController {

    private final CalculatorRepository calculatorRepository;

    public CalculatorViewController(CalculatorRepository calculatorRepository) {
        this.calculatorRepository = calculatorRepository;
    }

    @GetMapping("/calculators")
    public String viewCalculators(Model model) {
        model.addAttribute("currentPage", "calculator");
        model.addAttribute("calculators", calculatorRepository.findAll());
        return "calculator";
    }

    @PostMapping("/calculators")
    public String createCalculator(
            @RequestParam String productName,
            @RequestParam(defaultValue = "0.00") BigDecimal unitPrice,
            @RequestParam(defaultValue = "0.00") BigDecimal sellingPrice
    ) {
        Calculator c = new Calculator();
        c.setProductName(productName);
        c.setUnitPrice(unitPrice);
        c.setSellingPrice(sellingPrice);
        calculatorRepository.save(c);
        return "redirect:/calculators";
    }

    @PostMapping("/calculators/{id}/edit")
    public String editCalculator(@PathVariable Long id, @RequestParam String productName) {
        Optional<Calculator> oc = calculatorRepository.findById(id);
        if (oc.isPresent()) {
            Calculator c = oc.get();
            c.setProductName(productName);
            calculatorRepository.save(c);
        }
        return "redirect:/calculators";
    }
}
