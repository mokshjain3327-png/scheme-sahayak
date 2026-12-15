package com.sahayak.backend.catalogue;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class SchemeCatalogueTest {

    private final SchemeCatalogue catalogue = new SchemeCatalogue(new ObjectMapper());

    @Test
    void loadsBothSchemes() {
        List<String> ids = catalogue.list().stream().map(SchemeRecord::schemeId).toList();
        assertEquals(List.of("post_matric_sc", "pm_kisan"), ids);
    }

    @Test
    void everyRuleAndDocumentHasASource() {
        for (SchemeRecord scheme : catalogue.list()) {
            assertFalse(scheme.sourceUrl().isBlank());
            scheme.rules().forEach(rule -> assertFalse(rule.sourceUrl().isBlank()));
            scheme.documents().forEach(doc -> assertFalse(doc.sourceUrl().isBlank()));
        }
    }

    @Test
    void postMatricHasRequiredCasteAndIncomeDocuments() {
        List<DocumentItem> docs = catalogue.require("post_matric_sc").documents();
        assertTrue(docs.stream().anyMatch(d -> d.docId().equals("caste_certificate") && d.required()));
        assertTrue(docs.stream().anyMatch(d -> d.docId().equals("income_certificate") && d.required()));
    }

    @Test
    void unknownSchemeThrowsNotFound() {
        assertThrows(SchemeNotFoundException.class, () -> catalogue.require("nope"));
    }

    @Test
    void rejectsRuleWithoutSource() {
        SchemeRecord bad = new SchemeRecord("bad", "Bad", "Test",
                java.time.LocalDate.of(2026, 12, 1), "https://example.gov.in",
                List.of(new com.sahayak.backend.rules.Rule("r1", "category", com.sahayak.backend.rules.Operator.EQ,
                        "SC", "Some rule", "")),
                List.of());
        assertThrows(IllegalStateException.class, () -> new SchemeCatalogue(List.of(bad)));
    }
}