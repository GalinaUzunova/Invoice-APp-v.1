package com.example.invoiceing.service.impl;

import com.example.invoiceing.dto.*;
import com.example.invoiceing.model.Invoice;
import com.example.invoiceing.model.InvoiceItem;
import com.example.invoiceing.repository.InvoiceItemRepository;
import com.example.invoiceing.repository.InvoiceRepository;
import com.example.invoiceing.service.InvoiceService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Optional;

@Service
@Transactional
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceItemRepository itemRepository;

    public InvoiceServiceImpl(InvoiceRepository invoiceRepository, InvoiceItemRepository itemRepository) {
        this.invoiceRepository = invoiceRepository;
        this.itemRepository = itemRepository;
    }

    @Override
    public void populateInvoiceModel(org.springframework.ui.Model model) {
        java.util.List<Invoice> invoices = invoiceRepository.findAll();
        model.addAttribute("invoices", invoices);

        java.util.Map<Long, java.math.BigDecimal> subtotals = new java.util.HashMap<>();
        java.util.Map<Long, String> formattedSubtotals = new java.util.HashMap<>();
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,##0.00");
        for (Invoice inv : invoices) {
            java.math.BigDecimal sum = java.math.BigDecimal.ZERO;
            if (inv.getItems() != null) {
                for (InvoiceItem it : inv.getItems()) {
                    if (it.getAmount() != null) sum = sum.add(it.getAmount());
                }
            }
            subtotals.put(inv.getId(), sum);
            formattedSubtotals.put(inv.getId(), df.format(sum));
        }
        model.addAttribute("subtotals", subtotals);
        model.addAttribute("formattedSubtotals", formattedSubtotals);
    }

    @Override
    public void updateInvoiceNumber(Long id, String invoiceNumber) {
        invoiceRepository.findById(id).ifPresent(inv -> {
            inv.setInvoiceNumber(invoiceNumber);
            invoiceRepository.save(inv);
        });
    }

    @Override
    public InvoiceResponse createInvoice(InvoiceRequest request) {
        Invoice invoice = new Invoice();
        // generate next invoice number like INV0001
        Optional<Invoice> last = invoiceRepository.findTopByOrderByIdDesc();
        long next = 1L;
        if (last.isPresent()) {
            String lastNum = last.get().getInvoiceNumber();
            if (lastNum != null) {
                String digits = lastNum.replaceAll("\\D+", "");
                try {
                    if (!digits.isBlank()) {
                        next = Long.parseLong(digits) + 1L;
                    } else {
                        next = last.get().getId() + 1L;
                    }
                } catch (NumberFormatException e) {
                    next = last.get().getId() + 1L;
                }
            } else {
                next = last.get().getId() + 1L;
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append("INV");
        String generated = String.format("%s%04d", sb.toString(), next);
        invoice.setInvoiceNumber(generated);
        invoice.setCreatedAt(LocalDateTime.now());

        BigDecimal subtotal = BigDecimal.ZERO;
        for (InvoiceItemRequest it : request.items()) {
            InvoiceItem item = new InvoiceItem();
            item.setDescription(it.description());
            item.setQuantity(it.quantity());
            item.setUnitPrice(it.unitPrice());
            BigDecimal amount = it.unitPrice().multiply(BigDecimal.valueOf(it.quantity()));
            item.setAmount(amount);
            invoice.addItem(item);
            subtotal = subtotal.add(amount);
        }

        // totals (vat/total) are no longer stored on Invoice; derive from items when needed

        Invoice saved = invoiceRepository.save(invoice);
        return toResponse(saved);
    }

    @Override
    public InvoiceResponse getInvoice(Long id) {
        return invoiceRepository.findById(id).map(this::toResponse).orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
    }

    @Override
    public List<InvoiceResponse> listInvoices() {
        return invoiceRepository.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public InvoiceResponse updateInvoice(Long id, InvoiceRequest request) {
        Invoice invoice = invoiceRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invoice not found"));
        invoice.setInvoiceNumber(request.invoiceNumber());
        invoice.getItems().clear();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (InvoiceItemRequest it : request.items()) {
            InvoiceItem item = new InvoiceItem();
            item.setDescription(it.description());
            item.setQuantity(it.quantity());
            item.setUnitPrice(it.unitPrice());
            BigDecimal amount = it.unitPrice().multiply(BigDecimal.valueOf(it.quantity()));
            item.setAmount(amount);
            invoice.addItem(item);
            subtotal = subtotal.add(amount);
        }
        // totals (vat/total) are no longer stored on Invoice; derive from items when needed
        Invoice saved = invoiceRepository.save(invoice);
        return toResponse(saved);
    }

    @Override
    public void deleteInvoice(Long id) {
        invoiceRepository.deleteById(id);
    }

    private InvoiceResponse toResponse(Invoice invoice) {
        List<InvoiceItemResponse> items = invoice.getItems().stream().map(i -> new InvoiceItemResponse(
                i.getId(), i.getDescription(), i.getQuantity(), i.getUnitPrice(), i.getAmount()
        )).collect(Collectors.toList());

        return new InvoiceResponse(invoice.getId(), invoice.getInvoiceNumber(), items, invoice.getCreatedAt());
    }
}
