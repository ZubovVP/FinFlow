package ru.zubov.finflow.common;

import org.junit.jupiter.api.Test;
import ru.zubov.finflow.domain.PaymentId;
import ru.zubov.finflow.enums.PaymentError;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class ResultTest {

    @Test
    void shouldCreateSuccessfulResult() {
        PaymentId paymentId = new PaymentId("123");

        Result<PaymentId, PaymentError> result =
                Result.success(paymentId);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.value()).isEqualTo(paymentId);
    }

    @Test
    void shouldCreateFailedResult() {
        Result<PaymentId, PaymentError> result =
                Result.failure(PaymentError.INVALID_AMOUNT);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.error()).isEqualTo(PaymentError.INVALID_AMOUNT);
    }

    @Test
    void shouldRejectNullValue() {
        assertThatThrownBy(() -> Result.success(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullError() {
        assertThatThrownBy(() -> Result.failure(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectValueAccessWhenFailed() {
        Result<PaymentId, PaymentError> result =
                Result.failure(PaymentError.INVALID_AMOUNT);

        assertThatThrownBy(result::value)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldRejectErrorAccessWhenSuccessful() {
        Result<PaymentId, PaymentError> result =
                Result.success(new PaymentId("123"));

        assertThatThrownBy(result::error)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void shouldMapSuccessfulValueToAnotherType() {
        Result<PaymentId, PaymentError> result =
                Result.success(new PaymentId("123"));

        Result<String, PaymentError> mapped =
                result.map(PaymentId::id);

        assertThat(mapped.isSuccess()).isTrue();
        assertThat(mapped.value()).isEqualTo("123");

        assertThat(result.value()).isEqualTo(new PaymentId("123"));
    }

    @Test
    void shouldRejectNullMapperWhenSuccessful() {
        Result<PaymentId, PaymentError> result =
                Result.success(new PaymentId("123"));

        assertThatThrownBy(() -> result.map(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullMapperWhenFailed() {
        Result<PaymentId, PaymentError> result =
                Result.failure(PaymentError.INVALID_AMOUNT);

        assertThatThrownBy(() -> result.map(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullMappedValue() {
        Result<PaymentId, PaymentError> result =
                Result.success(new PaymentId("123"));

        assertThatThrownBy(() -> result.map(payment -> null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldPropagateMapperException() {
        Result<PaymentId, PaymentError> result =
                Result.success(new PaymentId("123"));

        IllegalStateException exception =
                new IllegalStateException("Mapping failed");

        assertThatThrownBy(() -> result.map(payment -> {
            throw exception;
        })).isSameAs(exception);
    }

    @Test
    void shouldPreserveErrorWithoutInvokingMapper() {
        Result<PaymentId, PaymentError> source =
                Result.failure(PaymentError.INVALID_AMOUNT);

        Result<String, PaymentError> result = source.map(payment -> {
            throw new AssertionError("Mapper must not be invoked");
        });

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.error()).isEqualTo(PaymentError.INVALID_AMOUNT);
    }

}