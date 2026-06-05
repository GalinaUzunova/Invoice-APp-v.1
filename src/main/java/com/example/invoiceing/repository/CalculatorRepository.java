package com.example.invoiceing.repository;

import com.example.invoiceing.model.Calculator;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CalculatorRepository extends JpaRepository<Calculator, Long> {
}
