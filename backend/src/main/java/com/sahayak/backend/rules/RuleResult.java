package com.sahayak.backend.rules;

public record RuleResult(
        String ruleId,
        RuleStatus status,
        String ruleText,
        String sourceUrl) {
}