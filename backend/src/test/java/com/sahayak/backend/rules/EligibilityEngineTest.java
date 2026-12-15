package com.sahayak.backend.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class EligibilityEngineTest {

    private final EligibilityEngine engine = new EligibilityEngine();

    private static final Scheme SCHEME = new Scheme(
            "post_matric_sc",
            "Post-Matric Scholarship for SC Students",
            "Social Justice and Empowerment",
            LocalDate.of(2026, 12, 1),
            List.of(
                    new Rule("category_sc", "category", Operator.EQ, "SC",
                            "Student must belong to the Scheduled Caste category.",
                            "https://scholarships.gov.in"),
                    new Rule("income_le_250k", "family_income", Operator.LE, 250000,
                            "Parent or guardian annual income must be up to Rs 2,50,000.",
                            "https://scholarships.gov.in")
            ));

    private static Map<String, Object> profile(String category, Integer income) {
        Map<String, Object> profile = new HashMap<>();
        if (category != null) {
            profile.put("category", category);
        }
        if (income != null) {
            profile.put("family_income", income);
        }
        return profile;
    }

    private RuleStatus statusOf(List<RuleResult> results, String ruleId) {
        return results.stream()
                .filter(r -> r.ruleId().equals(ruleId))
                .findFirst()
                .orElseThrow()
                .status();
    }

    @Test
    void passingProfileIsMetOnEveryRule() {
        List<RuleResult> results = engine.evaluate(SCHEME, profile("SC", 200000));
        assertEquals(RuleStatus.MET, statusOf(results, "category_sc"));
        assertEquals(RuleStatus.MET, statusOf(results, "income_le_250k"));
    }

    @Test
    void incomeAboveLimitIsNotMet() {
        List<RuleResult> results = engine.evaluate(SCHEME, profile("SC", 300000));
        assertEquals(RuleStatus.NOT_MET, statusOf(results, "income_le_250k"));
    }

    @Test
    void wrongCategoryIsNotMet() {
        List<RuleResult> results = engine.evaluate(SCHEME, profile("General", 200000));
        assertEquals(RuleStatus.NOT_MET, statusOf(results, "category_sc"));
    }

    @Test
    void missingIncomeNeedsVerificationNotMet() {
        List<RuleResult> results = engine.evaluate(SCHEME, profile("SC", null));
        assertEquals(RuleStatus.NEEDS_VERIFICATION, statusOf(results, "income_le_250k"));
    }

    @Test
    void missingCategoryNeedsVerificationNotMet() {
        List<RuleResult> results = engine.evaluate(SCHEME, profile(null, 200000));
        assertEquals(RuleStatus.NEEDS_VERIFICATION, statusOf(results, "category_sc"));
    }

    @Test
    void sameInputGivesSameResult() {
        Map<String, Object> input = profile("SC", 200000);
        assertEquals(engine.evaluate(SCHEME, input), engine.evaluate(SCHEME, input));
    }

    @Test
    void resultsKeepRuleOrderAndSourceUrl() {
        List<RuleResult> results = engine.evaluate(SCHEME, profile("SC", 200000));
        assertEquals("category_sc", results.get(0).ruleId());
        assertEquals("income_le_250k", results.get(1).ruleId());
        assertEquals("https://scholarships.gov.in", results.get(1).sourceUrl());
    }

    @Test
    void inOperatorChecksMembership() {
        Scheme courseScheme = new Scheme("course_check", "Course check", "Test",
                LocalDate.of(2026, 12, 1),
                List.of(new Rule("course_ok", "course", Operator.IN,
                        List.of("UG", "PG"), "Course must be UG or PG.", "https://example.gov.in")));

        Map<String, Object> input = new HashMap<>();
        input.put("course", "PG");
        assertEquals(RuleStatus.MET, engine.evaluate(courseScheme, input).get(0).status());

        input.put("course", "Diploma");
        assertEquals(RuleStatus.NOT_MET, engine.evaluate(courseScheme, input).get(0).status());
    }
}