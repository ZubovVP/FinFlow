package ru.zubov.finflow.domain;

public record MerchantId(String id) {

    public MerchantId {
        if (id == null || id.isBlank() || !id.equals(id.strip())) {
            throw new IllegalArgumentException("Invalid merchant ID");
        }
    }
}
