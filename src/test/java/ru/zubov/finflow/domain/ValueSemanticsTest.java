package ru.zubov.finflow.domain;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class ValueSemanticsTest {

    @Test
    void shouldDemonstrateMutableKeyProblem() {
        Map<MutableKey, String> merchants = new HashMap<>();

        MutableKey key = new MutableKey("123");
        merchants.put(key, "Company A");

        assertThat(merchants.get(key)).isEqualTo("Company A");

        key.id = "456";

        assertThat(merchants.get(key)).isNull();
        assertThat(merchants.size()).isEqualTo(1);
        assertThat(merchants.containsKey(key)).isFalse();
        assertThat(merchants.get(new MutableKey("123"))).isNull();
        assertThat(merchants.get(new MutableKey("456"))).isNull();
    }

    @Test
    void shouldDemonstrateMissingHashCodeProblem() {
        BrokenKey first = new BrokenKey("123");
        BrokenKey second = new BrokenKey("123");

        Map<BrokenKey, String> merchants = new HashMap<>();

        merchants.put(first, "Company A");

        assertThat(first).isEqualTo(second);

        if (first.hashCode() != second.hashCode()) {
            assertThat(merchants.get(second)).isNull();

            merchants.put(second, "Company B");

            assertThat(merchants.size()).isEqualTo(2);
        } else {
            assertThat(merchants.get(second)).isEqualTo("Company A");

            merchants.put(second, "Company B");

            assertThat(merchants.size()).isEqualTo(1);
        }
    }

    @Test
    void shouldDemonstrateHashCodeCollision() {
        String first = "Aa";
        String second = "BB";

        assertThat(first).hasSameHashCodeAs(second);
        assertThat(first).isNotEqualTo(second);

        Map<String, String> values = new HashMap<>();

        values.put(first, "Value A");
        values.put(second, "Value B");

        assertThat(values.size()).isEqualTo(2);
        assertThat(values.get(first)).isEqualTo("Value A");
        assertThat(values.get(second)).isEqualTo("Value B");
    }

    @Test
    void shouldDemonstrateMutableRecordComponent() {
        List<PaymentId> paymentIds = new ArrayList<>();
        paymentIds.add(new PaymentId("123"));

        PaymentBatch batch = new PaymentBatch(paymentIds);

        paymentIds.add(new PaymentId("456"));

        assertThat(paymentIds.size()).isEqualTo(2);
        assertThat(batch.paymentIds().size()).isEqualTo(2);
        assertThat(batch.paymentIds()).isSameAs(paymentIds);

        batch.paymentIds().add(new PaymentId("789"));

        assertThat(paymentIds.size()).isEqualTo(3);
        assertThat(batch.paymentIds().size()).isEqualTo(3);
    }

    @Test
    void shouldProtectRecordFromExternalModification() {
        List<PaymentId> paymentIds = new ArrayList<>();
        paymentIds.add(new PaymentId("123"));

        ImmutablePaymentBatch batch = new ImmutablePaymentBatch(paymentIds);

        paymentIds.add(new PaymentId("456"));

        assertThat(paymentIds).hasSize(2);
        assertThat(batch.paymentIds()).containsExactly(new PaymentId("123"));

        assertThatThrownBy(() -> batch.paymentIds().add(new PaymentId("789")))
                .isInstanceOf(UnsupportedOperationException.class);

        assertThat(batch.paymentIds()).containsExactly(new PaymentId("123"));
    }

    private static final class MutableKey {

        private String id;

        private MutableKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof MutableKey that)) {
                return false;
            }
            return Objects.equals(id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    private static final class BrokenKey {

        private final String id;

        private BrokenKey(String id) {
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof BrokenKey that)) {
                return false;
            }
            return Objects.equals(id, that.id);
        }
    }

    private record PaymentBatch(List<PaymentId> paymentIds) {
    }

    private record ImmutablePaymentBatch(List<PaymentId> paymentIds) {

        private ImmutablePaymentBatch {
            paymentIds = List.copyOf(paymentIds);
        }
    }
}
