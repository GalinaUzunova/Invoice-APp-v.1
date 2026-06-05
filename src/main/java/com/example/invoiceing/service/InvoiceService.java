package com.example.invoiceing.service;

import com.example.invoiceing.dto.InvoiceRequest;
import com.example.invoiceing.dto.InvoiceResponse;

import java.util.List;

public interface InvoiceService {
    InvoiceResponse createInvoice(InvoiceRequest request);
    InvoiceResponse getInvoice(Long id);
    List<InvoiceResponse> listInvoices();
    InvoiceResponse updateInvoice(Long id, InvoiceRequest request);
    void deleteInvoice(Long id);
    
    // populate model for invoice view (controller should stay thin)
    void populateInvoiceModel(org.springframework.ui.Model model);
    
    // update invoice number (moved from controller)
    void updateInvoiceNumber(Long id, String invoiceNumber);
}
