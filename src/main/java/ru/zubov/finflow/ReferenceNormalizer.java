package ru.zubov.finflow;

public final class ReferenceNormalizer {

    private ReferenceNormalizer() {
    }

    public static String normalize(String reference) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("reference cannot be blank");
        }
        return reference.strip();
    }
}
