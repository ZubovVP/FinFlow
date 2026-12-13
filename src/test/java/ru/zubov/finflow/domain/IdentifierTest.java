package ru.zubov.finflow.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class IdentifierTest {

    @Test
    void shouldBeEqualWhenMerchantIdsHaveSameValue() {
        MerchantId merchantId = new MerchantId("123");
        MerchantId merchantId2 = new MerchantId("123");

        assertThat(merchantId).isEqualTo(merchantId2);
    }

    @Test
    void shouldNotBeEqualWhenMerchantIdsHaveDifferentValues() {
        MerchantId merchantId = new MerchantId("123");
        MerchantId merchantId2 = new MerchantId("456");

        assertThat(merchantId).isNotEqualTo(merchantId2);
    }

    @Test
    void shouldBeEqualWhenPaymentIdsHaveSameValue() {
        PaymentId paymentId = new PaymentId("123");
        PaymentId paymentId1 = new PaymentId("123");

        assertThat(paymentId).isEqualTo(paymentId1);
    }

    @Test
    void shouldNotBeEqualWhenPaymentIdsHaveDifferentValues() {
        PaymentId paymentId = new PaymentId("123");
        PaymentId paymentId1 = new PaymentId("456");

        assertThat(paymentId).isNotEqualTo(paymentId1);
    }

    @Test
    void shouldHaveSameHashCodeWhenMerchantIdsAreEqual() {
        MerchantId first = new MerchantId("123");
        MerchantId second = new MerchantId("123");

        assertThat(first).hasSameHashCodeAs(second);
    }

    @Test
    void shouldHaveSameHashCodeWhenPaymentIdsAreEqual() {
        PaymentId first = new PaymentId("123");
        PaymentId second = new PaymentId("123");

        assertThat(first).hasSameHashCodeAs(second);
    }

    @Test
    void shouldReplaceValueWhenMerchantIdsAreEqual() {
        Map<MerchantId, String> merchants = new HashMap<>();

        merchants.put(new MerchantId("123"), "Company A");
        merchants.put(new MerchantId("123"), "Company B");

        String result = merchants.get(new MerchantId("123"));

        assertThat(merchants.size()).isEqualTo(1);
        assertThat(result).isEqualTo("Company B");
    }

    @Test
    void shouldReplaceValueWhenPaymentIdsAreEqual() {
        Map<PaymentId, String> payments = new HashMap<>();

        payments.put(new PaymentId("123"), "Company A");
        payments.put(new PaymentId("123"), "Company B");

        String result = payments.get(new PaymentId("123"));

        assertThat(payments.size()).isEqualTo(1);
        assertThat(result).isEqualTo("Company B");
    }

    @Test
    void shouldNotAddDuplicatePaymentIds() {
        Set<PaymentId> paymentIds = new HashSet<>();

        paymentIds.add(new PaymentId("123"));
        paymentIds.add(new PaymentId("123"));
        paymentIds.add(new PaymentId("456"));

        assertThat(paymentIds).containsExactlyInAnyOrder(
                new PaymentId("123"),
                new PaymentId("456")
        );
    }

    @Test
    void shouldNotAddDuplicateMerchantIds() {
        Set<MerchantId> merchantIds = new HashSet<>();

        merchantIds.add(new MerchantId("123"));
        merchantIds.add(new MerchantId("123"));
        merchantIds.add(new MerchantId("456"));

        assertThat(merchantIds).containsExactlyInAnyOrder(
                new MerchantId("123"),
                new MerchantId("456")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", " 123", "123 ", "\u2003123"})
    void shouldRejectInvalidMerchantId(String input) {

        assertThatThrownBy(() -> new MerchantId(input))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldNotBeEqualWhenIdentifiersHaveDifferentTypes() {
        MerchantId merchantId = new MerchantId("123");
        PaymentId paymentId = new PaymentId("123");

        assertThat(merchantId).isNotEqualTo(paymentId);
        assertThat(paymentId).isNotEqualTo(merchantId);
    }

    @Test
    void shouldBeCaseSensitiveWhenComparingMerchantIds() {
        assertThat(new MerchantId("ABC"))
                .isNotEqualTo(new MerchantId("abc"));
    }

    @Test
    void shouldBeCaseSensitiveWhenComparingPaymentIds() {
        assertThat(new PaymentId("ABC"))
                .isNotEqualTo(new PaymentId("abc"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", " 123", "123 ", "\u2003123"})
    void shouldRejectInvalidPaymentId(String input) {
        assertThatThrownBy(() -> new PaymentId(input))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "AbC-123", "Pay_123", "12 34"})
    void shouldPreserveMerchantIdValue(String input) {
        assertThat(new MerchantId(input).id()).isEqualTo(input);
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "AbC-123", "Pay_123", "12 34"})
    void shouldPreservePaymentIdValue(String input) {
        assertThat(new PaymentId(input).id()).isEqualTo(input);
    }


}