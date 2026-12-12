package com.babel.employee.util;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneOffset;
import java.util.Objects;

public final class AgeCalculator {

    private AgeCalculator() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    public static int calculate(LocalDate birthDate) {
        return calculate(birthDate, LocalDate.now(ZoneOffset.UTC));
    }

    public static int calculate(LocalDate birthDate, LocalDate referenceDate) {
        Objects.requireNonNull(birthDate, "birthDate must not be null");
        Objects.requireNonNull(referenceDate, "referenceDate must not be null");
        return Period.between(birthDate, referenceDate).getYears();
    }
}
