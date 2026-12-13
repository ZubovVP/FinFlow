package ru.zubov.finflow.domain;

import ru.zubov.finflow.enums.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record MoneyDraft(BigDecimal value, Currency currency) {

    public MoneyDraft {
        if (value == null || value.signum() < 0 || currency == null) {
            throw new IllegalArgumentException("Invalid MoneyDraft!");
        }

        try {
            value = value.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Invalid money precision", e);
        }
    }
}


