package ru.zubov.finflow.domain;

public record PaymentId(String id) {

    public PaymentId {
        if (id == null || id.isBlank() || !id.equals(id.strip())) {
            throw new IllegalArgumentException("Invalid payment ID");
        }
    }
}
