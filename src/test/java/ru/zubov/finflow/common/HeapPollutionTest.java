package ru.zubov.finflow.common;

import org.junit.jupiter.api.Test;
import ru.zubov.finflow.domain.MerchantId;
import ru.zubov.finflow.domain.PaymentId;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

public class HeapPollutionTest {

    @Test
    @SuppressWarnings({"rawtypes", "unchecked"})
    void shouldDemonstrateHeapPollution() {
        List<PaymentId> payments = new ArrayList<>();
        payments.add(new PaymentId("123"));

        List rawList = payments;

        rawList.add(new MerchantId("456"));

        assertThatThrownBy(() -> {
            PaymentId paymentId = payments.get(1);
        }).isInstanceOf(ClassCastException.class);
    }

    @Test
    void shouldRetrievePaymentIdFromTypeSafeList() {
        List<PaymentId> payments = new ArrayList<>();
        PaymentId paymentId = new PaymentId("123");

        payments.add(paymentId);

        assertThat(payments.get(0)).isEqualTo(paymentId);

        // payments.add(new MerchantId("456"));
        // Ошибка компиляции: несовместимые типы.
    }
}
