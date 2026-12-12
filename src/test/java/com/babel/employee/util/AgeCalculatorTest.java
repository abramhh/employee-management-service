package com.babel.employee.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class AgeCalculatorTest {

    private static final LocalDate BIRTH_DATE = LocalDate.of(1990, 5, 20);

    @Test
    @DisplayName("should count the year when the reference date is the birthday")
    void shouldCountYearOnBirthday() {
        assertThat(AgeCalculator.calculate(BIRTH_DATE, LocalDate.of(2026, 5, 20))).isEqualTo(36);
    }

    @Test
    @DisplayName("should not count the year the day before the birthday")
    void shouldNotCountYearTheDayBeforeBirthday() {
        assertThat(AgeCalculator.calculate(BIRTH_DATE, LocalDate.of(2026, 5, 19))).isEqualTo(35);
    }

    @Test
    @DisplayName("should return zero when born on the reference date")
    void shouldReturnZeroWhenBornOnReferenceDate() {
        assertThat(AgeCalculator.calculate(BIRTH_DATE, BIRTH_DATE)).isZero();
    }

    @Test
    @DisplayName("should handle leap day birthdays in non-leap years")
    void shouldHandleLeapDayBirthday() {
        LocalDate leapDayBirth = LocalDate.of(2000, 2, 29);

        assertThat(AgeCalculator.calculate(leapDayBirth, LocalDate.of(2026, 2, 28))).isEqualTo(25);
        assertThat(AgeCalculator.calculate(leapDayBirth, LocalDate.of(2026, 3, 1))).isEqualTo(26);
    }

    @Test
    @DisplayName("should throw when birth date is null")
    void shouldThrowWhenBirthDateIsNull() {
        assertThatNullPointerException()
                .isThrownBy(() -> AgeCalculator.calculate(null, LocalDate.of(2026, 1, 1)))
                .withMessageContaining("birthDate");
    }

    @Test
    @DisplayName("should throw when reference date is null")
    void shouldThrowWhenReferenceDateIsNull() {
        assertThatNullPointerException()
                .isThrownBy(() -> AgeCalculator.calculate(BIRTH_DATE, null))
                .withMessageContaining("referenceDate");
    }
}
