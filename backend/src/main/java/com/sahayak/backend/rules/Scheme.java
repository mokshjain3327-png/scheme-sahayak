package com.sahayak.backend.rules;

import java.time.LocalDate;
import java.util.List;

public record Scheme(
        String schemeId,
        String name,
        String department,
        LocalDate lastVerified,
        List<Rule> rules) {
}