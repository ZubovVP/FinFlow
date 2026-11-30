package ru.zubov.finflow;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class ReferenceNormalizerTest {

    @ParameterizedTest
    @CsvSource({
            "'  PAY-123  ', 'PAY-123'",
            "' PAY-123', 'PAY-123'",
            "'PAY-123 ', 'PAY-123'",
            "'PAY-123', 'PAY-123'",
            "'  Pay 123  ', 'Pay 123'"
    })
    void shouldNormalizeReference(String input, String expected) {
        String result = ReferenceNormalizer.normalize(input);

        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   ", "\t", "\n"})
    void shouldRejectBlankReference(String input) {
        assertThatThrownBy(() -> ReferenceNormalizer.normalize(input))
                .isInstanceOf(IllegalArgumentException.class);
    }

}