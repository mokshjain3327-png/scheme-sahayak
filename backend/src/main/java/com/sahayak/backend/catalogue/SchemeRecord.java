package com.sahayak.backend.catalogue;

import com.sahayak.backend.rules.Rule;
import com.sahayak.backend.rules.Scheme;
import java.time.LocalDate;
import java.util.List;

public record SchemeRecord(
        String schemeId,
        String name,
        String department,
        LocalDate lastVerified,
        String sourceUrl,
        List<Rule> rules,
        List<DocumentItem> documents) {

    /** The engine only needs the rules; documents stay in the catalogue. */
    public Scheme toEngineScheme() {
        return new Scheme(schemeId, name, department, lastVerified, rules);
    }
}