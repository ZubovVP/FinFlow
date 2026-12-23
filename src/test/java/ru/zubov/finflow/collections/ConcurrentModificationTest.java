package ru.zubov.finflow.collections;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class ConcurrentModificationTest {

    @Test
    void shouldThrowWhenRemovingDuringIteration() {
        List<String> payments = new ArrayList<>(List.of("P1", "P2", "P3"));

        assertThrows(ConcurrentModificationException.class, () -> {
            for (String payment : payments) {
                if ("P1".equals(payment)) {
                    payments.remove(payment);
                }
            }
        });
    }

    @Test
    void shouldRemoveElementUsingIterator() {
        List<String> payments = new ArrayList<>(List.of("P1", "P2", "P3"));
        Iterator<String> iterator = payments.iterator();

        while (iterator.hasNext()) {
            if ("P1".equals(iterator.next())) {
                iterator.remove();
            }
        }

        assertEquals(List.of("P2", "P3"), payments);
    }

    @Test
    void shouldRemoveElementUsingRemoveIf() {
        List<String> payments = new ArrayList<>(List.of("P1", "P2", "P3"));

        payments.removeIf("P1"::equals);

        assertEquals(List.of("P2", "P3"), payments);
    }
}
