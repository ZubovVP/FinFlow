package ru.zubov.finflow.collections;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.zubov.finflow.domain.PaymentId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MiniHashTableTest {

    private MiniHashTable<Integer, String> table;

    @BeforeEach
    void setUp() {
        table = new MiniHashTable<>();
    }

    @Test
    void shouldBeEmptyAfterCreation() {
        assertThat(table.size()).isZero();
        assertThat(table.get(1)).isNull();
        assertThat(table.containsKey(1)).isFalse();
        assertThat(table.remove(1)).isNull();
    }

    @Test
    void shouldInsertAndRetrieveValue() {
        assertThat(table.put(1, "A")).isNull();

        assertThat(table.get(1)).isEqualTo("A");
        assertThat(table.containsKey(1)).isTrue();
        assertThat(table.size()).isEqualTo(1);
    }

    @Test
    void shouldReplaceValueWithoutIncreasingSize() {
        table.put(1, "A");

        assertThat(table.put(1, "B")).isEqualTo("A");

        assertThat(table.get(1)).isEqualTo("B");
        assertThat(table.size()).isEqualTo(1);
    }

    @Test
    void shouldTreatEqualPaymentIdsAsSameKey() {
        MiniHashTable<PaymentId, String> payments = new MiniHashTable<>();

        PaymentId first = new PaymentId("123");
        PaymentId second = new PaymentId("123");

        assertThat(first).isNotSameAs(second);

        assertThat(payments.put(first, "A")).isNull();
        assertThat(payments.put(second, "B")).isEqualTo("A");

        assertThat(payments.get(first)).isEqualTo("B");
        assertThat(payments.get(second)).isEqualTo("B");
        assertThat(payments.size()).isEqualTo(1);
    }

    @Test
    void shouldHandleHashCollisions() {
        table.put(1, "A");
        table.put(5, "B");
        table.put(9, "C");

        assertThat(table.containsKey(1)).isTrue();
        assertThat(table.containsKey(5)).isTrue();
        assertThat(table.containsKey(9)).isTrue();
        assertThat(table.get(1)).isEqualTo("A");
        assertThat(table.get(5)).isEqualTo("B");
        assertThat(table.get(9)).isEqualTo("C");
        assertThat(table.size()).isEqualTo(3);
    }

    @Test
    void shouldRemoveEntryWithoutLosingOtherCollidingEntries() {
        table.put(1, "A");
        table.put(5, "B");
        table.put(9, "C");

        assertThat(table.remove(5)).isEqualTo("B");
        assertThat(table.containsKey(1)).isTrue();
        assertThat(table.containsKey(9)).isTrue();
        assertThat(table.containsKey(5)).isFalse();
        assertThat(table.get(1)).isEqualTo("A");
        assertThat(table.get(9)).isEqualTo("C");
        assertThat(table.size()).isEqualTo(2);

        assertThat(table.get(5)).isNull();
        assertThat(table.remove(5)).isNull();
        assertThat(table.size()).isEqualTo(2);
    }

    @Test
    void shouldPreserveEntriesAfterResize() {

        table.put(1, "A");
        table.put(5, "B");
        table.put(9, "C");
        table.put(13, "D");

        assertThat(table.containsKey(1)).isTrue();
        assertThat(table.containsKey(5)).isTrue();
        assertThat(table.containsKey(9)).isTrue();
        assertThat(table.containsKey(13)).isTrue();

        assertThat(table.get(1)).isEqualTo("A");
        assertThat(table.get(5)).isEqualTo("B");
        assertThat(table.get(9)).isEqualTo("C");
        assertThat(table.get(13)).isEqualTo("D");
        assertThat(table.size()).isEqualTo(4);
    }

    @Test
    void shouldReplaceValueAtResizeThreshold() {
        table.put(1, "A");
        table.put(5, "B");
        table.put(9, "C");

        assertThat(table.put(5, "NEW")).isEqualTo("B");

        assertThat(table.get(1)).isEqualTo("A");
        assertThat(table.get(5)).isEqualTo("NEW");
        assertThat(table.get(9)).isEqualTo("C");
        assertThat(table.size()).isEqualTo(3);
    }

    @Test
    void shouldHandleNegativeHashCodes() {
        table.put(-5, "A");
        table.put(Integer.MIN_VALUE, "B");

        assertThat(table.get(-5)).isEqualTo("A");
        assertThat(table.get(Integer.MIN_VALUE)).isEqualTo("B");
        assertThat(table.size()).isEqualTo(2);
    }

    @Test
    void shouldPreserveEntriesAfterMultipleResizes() {
        int count = 1000;

        for (int i = 0; i < count; i++) {
            assertThat(table.put(i, "value-" + i)).isNull();
        }

        assertThat(table.size()).isEqualTo(count);

        for (int i = 0; i < count; i++) {
            assertThat(table.get(i)).isEqualTo("value-" + i);
        }
    }

    @Test
    void shouldRejectNullKeys() {
        assertThatThrownBy(() -> table.put(null, "A"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> table.get(null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> table.containsKey(null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> table.remove(null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(table.size()).isZero();
    }

    @Test
    void shouldRejectNullValues() {
        table.put(1, "A");

        assertThatThrownBy(() -> table.put(2, null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> table.put(1, null))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(table.get(1)).isEqualTo("A");
        assertThat(table.containsKey(2)).isFalse();
        assertThat(table.size()).isEqualTo(1);
    }
}