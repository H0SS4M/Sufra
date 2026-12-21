package com.sufra.payment;

public record Card(String last4) implements Payment {
    public Card {
        if (last4 == null || !last4.matches("\\d{4}")) {
            throw new IllegalArgumentException("Card must contain exactly 4 digits");
        }
    }
}