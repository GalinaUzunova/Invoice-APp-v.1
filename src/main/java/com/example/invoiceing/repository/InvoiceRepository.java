package com.example.invoiceing.repository;

import com.example.invoiceing.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
	Optional<Invoice> findTopByOrderByIdDesc();
}
