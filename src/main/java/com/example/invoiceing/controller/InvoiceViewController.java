package com.example.invoiceing.controller;

import com.example.invoiceing.repository.InvoiceRepository;
import com.example.invoiceing.service.InvoiceService;
import com.example.invoiceing.dto.InvoiceItemRequest;
import com.example.invoiceing.dto.InvoiceRequest;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.Optional;
import com.example.invoiceing.model.Invoice;
import com.example.invoiceing.model.InvoiceItem;

@Controller
public class InvoiceViewController {

    private final InvoiceService invoiceService;

    public InvoiceViewController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping("/invoices")
    public String viewInvoices(Model model) {
        model.addAttribute("currentPage", "invoice");
        invoiceService.populateInvoiceModel(model);
        return "invoice";
    }

    @PostMapping("/invoices")
    public String createInvoice(
            @RequestParam String description,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestParam(defaultValue = "0.00") BigDecimal unitPrice
    ) {
        InvoiceItemRequest itemReq = new InvoiceItemRequest(description, quantity, unitPrice);
        InvoiceRequest req = new InvoiceRequest(null, List.of(itemReq));
        invoiceService.createInvoice(req);
        return "redirect:/invoices";
    }

    @PostMapping("/invoices/{id}/edit")
    public String editInvoice(@PathVariable Long id, @RequestParam String invoiceNumber) {
        invoiceService.updateInvoiceNumber(id, invoiceNumber);
        return "redirect:/invoices";
    }
}
