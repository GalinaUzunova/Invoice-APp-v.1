package com.example.invoiceing.dto;

public record ClientResponse(
    Long id,
    String name,
    String email,
    String phone,
    String address
) {}
