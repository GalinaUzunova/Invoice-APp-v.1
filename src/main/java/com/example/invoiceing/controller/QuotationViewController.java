package com.example.invoiceing.controller;

import com.example.invoiceing.repository.QuotationRepository;
import com.example.invoiceing.service.QuotationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
import com.example.invoiceing.model.Quotation;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Optional;

@Controller
public class QuotationViewController {

    private final QuotationRepository quotationRepository;
    private final QuotationService quotationService;

    public QuotationViewController(QuotationRepository quotationRepository, QuotationService quotationService) {
        this.quotationRepository = quotationRepository;
        this.quotationService = quotationService;
    }

    @GetMapping("/quotations")
    public String viewQuotations(Model model) {
        model.addAttribute("currentPage", "quotation");
        model.addAttribute("quotations", quotationRepository.findAll());
        return "quotation";
    }

    @PostMapping("/quotations")
    public String createQuotation(
            @RequestParam String itemName,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestParam(defaultValue = "0.00") BigDecimal price
    ) {
        quotationService.createQuotation(itemName, quantity, price);
        return "redirect:/quotations";
    }

    @PostMapping("/quotations/{id}/edit")
    public String editQuotation(@PathVariable Long id, @RequestParam String itemName) {
        Optional<Quotation> oq = quotationRepository.findById(id);
        if (oq.isPresent()) {
            Quotation q = oq.get();
            q.setItemName(itemName);
            quotationRepository.save(q);
        }
        return "redirect:/quotations";
    }
}
