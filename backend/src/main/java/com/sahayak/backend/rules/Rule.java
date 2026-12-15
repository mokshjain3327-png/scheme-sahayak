package com.sahayak.backend.rules;

public record Rule(
        String ruleId,
        String field,
        Operator operator,
        Object value,
        String ruleText,
        String sourceUrl) {
}