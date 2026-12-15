package com.sahayak.backend.applications;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.sahayak.backend.catalogue.SchemeCatalogue;
import com.sahayak.backend.rules.EligibilityEngine;
import java.time.Clock;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class ApplicationServiceTest {

    private ApplicationService service;
    private InMemoryApplicationRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryApplicationRepository();
        service = new ApplicationService(
                new SchemeCatalogue(new ObjectMapper()),
                new EligibilityEngine(),
                repository,
                Clock.systemDefaultZone());
    }

    private static Map<String, Object> profile(String category, int income) {
        Map<String, Object> profile = new HashMap<>();
        profile.put("category", category);
        profile.put("family_income", income);
        return profile;
    }

    @Test
    void eligibleProfileIsSavedAsSubmitted() {
        Application app = service.submit("P-001", "post_matric_sc", null,
                profile("SC", 200000));

        assertEquals(ApplicationStage.SUBMITTED, app.stage());
        assertEquals("post_matric_sc", app.schemeId());
        assertEquals(app.appId(), service.get(app.appId()).appId());
    }

    @Test
    void notMetRuleBlocksSubmission() {
        ApplicationRejectedException ex = assertThrows(
                ApplicationRejectedException.class,
                () -> service.submit("P-002", "post_matric_sc", null,
                        profile("SC", 300000)));

        assertEquals(1, ex.getFailedRules().size());
        assertEquals("income_le_250k", ex.getFailedRules().get(0).ruleId());
    }

    @Test
    void missingInputIsAllowedAndSubmitted() {
        Map<String, Object> partial = new HashMap<>();
        partial.put("category", "SC");
        Application app = service.submit("P-003", "post_matric_sc", null, partial);

        assertEquals(ApplicationStage.SUBMITTED, app.stage());
    }

    @Test
    void rejectedApplicationIsNotStored() {
        assertThrows(ApplicationRejectedException.class,
                () -> service.submit("P-004", "post_matric_sc", null,
                        profile("General", 200000)));

        assertFalse(repository.findById("P-004").isPresent());
    }

    @Test
    void unknownAppIdIsNotFound() {
        assertThrows(ApplicationNotFoundException.class, () -> service.get("missing"));
    }
}