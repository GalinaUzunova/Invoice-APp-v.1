package com.example.invoiceing.model;

public enum Tax {
    VAT(15),
    DISCOUNT(10);

    private final int value;

    Tax(int value) { this.value = value; }

    public int value() { return value; }
}
