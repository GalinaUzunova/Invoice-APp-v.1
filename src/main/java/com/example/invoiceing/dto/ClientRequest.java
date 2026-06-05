package com.example.invoiceing.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ClientRequest(
    @NotBlank String name,
    @Email String email,
    String phone,
    String address
) {}
