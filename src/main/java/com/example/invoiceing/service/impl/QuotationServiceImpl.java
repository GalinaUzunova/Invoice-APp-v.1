package com.example.invoiceing.service.impl;

import com.example.invoiceing.model.Quotation;
import com.example.invoiceing.repository.QuotationRepository;
import com.example.invoiceing.service.QuotationService;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Transactional
public class QuotationServiceImpl implements QuotationService {

    private final QuotationRepository quotationRepository;

    public QuotationServiceImpl(QuotationRepository quotationRepository) {
        this.quotationRepository = quotationRepository;
    }

    @Override
    public Quotation createQuotation(String itemName, Integer quantity, BigDecimal price) {
        Quotation q = new Quotation();
        // generate quotation number like QUT0001
        Optional<Quotation> last = quotationRepository.findTopByOrderByIdDesc();
        long next = 1L;
        if (last.isPresent()) {
            String lastNum = last.get().getQuotationNumber();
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
        sb.append("QUT");
        String generated = String.format("%s%04d", sb.toString(), next);
        q.setQuotationNumber(generated);
        q.setItemName(itemName);
        q.setQuantity(quantity);
        q.setPrice(price);
        return quotationRepository.save(q);
    }
}
