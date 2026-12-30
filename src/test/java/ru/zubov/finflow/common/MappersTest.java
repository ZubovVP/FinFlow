package ru.zubov.finflow.common;

import org.junit.jupiter.api.Test;
import ru.zubov.finflow.domain.PaymentId;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MappersTest {

    @Test
    void shouldMapElementsPreservingOrder() {
        List<PaymentId> sources = List.of(
                new PaymentId("123"),
                new PaymentId("456")
        );

        List<String> result = Mappers.mapAll(sources, PaymentId::id);

        assertThat(result).containsExactly("123", "456");
    }

    @Test
    void shouldReturnEmptyListWithoutInvokingMapper() {
        List<String> sources = List.of();

        List<Integer> result = Mappers.mapAll(sources, source -> {
            throw new AssertionError("Mapper must not be invoked");
        });

        assertThat(result).isEmpty();
    }

    @Test
    void shouldRejectNullSourceList() {
        assertThatThrownBy(() -> Mappers.mapAll(null, String::length))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullMapper() {
        assertThatThrownBy(() -> Mappers.mapAll(List.of("abc"), null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullSourceElement() {
        List<String> sources = Arrays.asList("abc", null);

        assertThatThrownBy(() -> Mappers.mapAll(sources, String::length))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldRejectNullMappedValue() {
        assertThatThrownBy(() -> Mappers.mapAll(
                List.of("abc"), source -> null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldPropagateMapperException() {
        IllegalStateException exception =
                new IllegalStateException("Mapping failed");

        assertThatThrownBy(() -> Mappers.mapAll(List.of("abc"), source -> {
            throw exception;
        })).isSameAs(exception);
    }

    @Test
    void shouldCreateIndependentResultList() {
        List<String> sources = new ArrayList<>(List.of("abc", "de"));

        List<Integer> result = Mappers.mapAll(sources, String::length);

        sources.clear();

        assertThat(result).containsExactly(3, 2);

        result.add(10);

        assertThat(sources).isEmpty();
    }

    @Test
    void shouldMapEachElementExactlyOnce() {
        List<String> sources = List.of("abc", "de");
        List<String> visited = new ArrayList<>();

        Mappers.mapAll(sources, source -> {
            visited.add(source);
            return source.length();
        });

        assertThat(visited).containsExactly("abc", "de");
    }

    @Test
    void shouldSupportContravariantInputAndCovariantOutput() {
        List<String> sources = List.of("abc", "de");
        Mapper<Object, Integer> mapper =  object -> object.toString().length();

        List<Number> result = Mappers.mapAll(sources, mapper);
        assertThat(result).containsExactly(3, 2);
    }
}