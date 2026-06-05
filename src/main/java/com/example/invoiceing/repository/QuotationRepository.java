package com.example.invoiceing.repository;

import com.example.invoiceing.model.Quotation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface QuotationRepository extends JpaRepository<Quotation, Long> {
	Optional<Quotation> findTopByOrderByIdDesc();
}
