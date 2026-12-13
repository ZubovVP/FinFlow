package ru.zubov.finflow.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import ru.zubov.finflow.enums.Currency;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class MoneyDraftTest {

    @Test
    void shouldBeEqualWhenAmountsHaveDifferentScale() {
        MoneyDraft moneyDraft = new MoneyDraft(new BigDecimal("10.0"), Currency.RUB);
        MoneyDraft moneyDraft1 = new MoneyDraft(new BigDecimal("10.00"), Currency.RUB);

        assertThat(moneyDraft).isEqualTo(moneyDraft1);
    }

    @Test
    void shouldNotBeEqualWhenAmountsDiffer() {
        MoneyDraft moneyDraft = new MoneyDraft(new BigDecimal("10.01"), Currency.RUB);
        MoneyDraft moneyDraft1 = new MoneyDraft(new BigDecimal("10.00"), Currency.RUB);

        assertThat(moneyDraft).isNotEqualTo(moneyDraft1);
    }

    @Test
    void shouldNotBeEqualWhenCurrenciesDiffer() {
        MoneyDraft moneyDraft = new MoneyDraft(new BigDecimal("10.00"), Currency.RUB);
        MoneyDraft moneyDraft1 = new MoneyDraft(new BigDecimal("10.00"), Currency.USD);

        assertThat(moneyDraft).isNotEqualTo(moneyDraft1);
    }

    @Test
    void shouldHaveSameHashCodeWhenAmountsAreEqual() {
        MoneyDraft moneyDraft = new MoneyDraft(new BigDecimal("10.0"), Currency.RUB);
        MoneyDraft moneyDraft1 = new MoneyDraft(new BigDecimal("10.00"), Currency.RUB);

        assertThat(moneyDraft).hasSameHashCodeAs(moneyDraft1);
    }

    @Test
    void shouldNormalizeAmountToScaleTwo() {
        MoneyDraft moneyDraft = new MoneyDraft(new BigDecimal("10.000"), Currency.RUB);

        assertThat(moneyDraft.value().scale()).isEqualTo(2);
        assertThat(moneyDraft.value()).isEqualTo(new BigDecimal("10.00"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"-10.00", "-0.01", "10.001", "10.129"})
    void shouldRejectInvalidAmount(BigDecimal amount) {
        assertThatThrownBy(() -> new MoneyDraft(amount, Currency.RUB))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldAcceptZeroAmount() {
        MoneyDraft money = new MoneyDraft(BigDecimal.ZERO, Currency.RUB);

        assertThat(money.value()).isEqualTo(new BigDecimal("0.00"));
        assertThat(money.value().scale()).isEqualTo(2);
    }

    @Test
    void shouldRejectNullCurrency() {
        assertThatThrownBy(() -> new MoneyDraft(BigDecimal.TEN, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldPreserveCauseWhenPrecisionIsInvalid() {
        assertThatThrownBy(() ->
                new MoneyDraft(new BigDecimal("10.001"), Currency.RUB))
                .isInstanceOf(IllegalArgumentException.class)
                .hasCauseInstanceOf(ArithmeticException.class);
    }

    @Test
    void shouldReplaceValueWhenMoneyDraftsAreEqual() {
        Map<MoneyDraft, String> payments = new HashMap<>();

        payments.put(new MoneyDraft(new BigDecimal("10.0"), Currency.RUB), "Payment A");
        payments.put(new MoneyDraft(new BigDecimal("10.00"), Currency.RUB), "Payment B");

        assertThat(payments).hasSize(1);
        assertThat(payments.get(
                new MoneyDraft(new BigDecimal("10"), Currency.RUB)
        )).isEqualTo("Payment B");
    }

    @Test
    void shouldNotAddDuplicateMoneyDrafts() {
        Set<MoneyDraft> amounts = new HashSet<>();

        amounts.add(new MoneyDraft(new BigDecimal("10.0"), Currency.RUB));
        amounts.add(new MoneyDraft(new BigDecimal("10.00"), Currency.RUB));
        amounts.add(new MoneyDraft(new BigDecimal("10.00"), Currency.USD));

        assertThat(amounts).containsExactlyInAnyOrder(
                new MoneyDraft(new BigDecimal("10.00"), Currency.RUB),
                new MoneyDraft(new BigDecimal("10.00"), Currency.USD)
        );
    }

    @Test
    void shouldPreserveAmountAfterBigDecimalOperation() {
        BigDecimal amount = new BigDecimal("10.00");
        MoneyDraft money = new MoneyDraft(amount, Currency.RUB);

        BigDecimal increasedAmount = amount.add(new BigDecimal("5.00"));

        assertThat(increasedAmount).isEqualTo(new BigDecimal("15.00"));
        assertThat(money.value()).isEqualTo(new BigDecimal("10.00"));
    }

}