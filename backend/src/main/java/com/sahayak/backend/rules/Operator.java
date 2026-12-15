package com.sahayak.backend.rules;

import java.util.Collection;
import java.util.Objects;

public enum Operator {
    EQ,
    LE,
    GE,
    IN;

    public boolean test(Object actual, Object expected) {
        return switch (this) {
            case EQ -> Objects.equals(actual, expected);
            case LE -> toNumber(actual) <= toNumber(expected);
            case GE -> toNumber(actual) >= toNumber(expected);
            case IN -> expected instanceof Collection<?> options && options.contains(actual);
        };
    }

    private static double toNumber(Object value) {
        if (value instanceof Number number) {
            return number.doubleValue();
        }
        throw new IllegalArgumentException("Expected a number but got: " + value);
    }
}