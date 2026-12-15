package com.sahayak.backend.rules;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class EligibilityEngine {

    public List<RuleResult> evaluate(Scheme scheme, Map<String, Object> profile) {
        List<RuleResult> results = new ArrayList<>();
        for (Rule rule : scheme.rules()) {
            results.add(evaluateRule(rule, profile));
        }
        return results;
    }

    RuleResult evaluateRule(Rule rule, Map<String, Object> profile) {
        Object actual = profile.get(rule.field());
        RuleStatus status;

        if (actual == null) {
            // A missing input is never treated as met.
            status = RuleStatus.NEEDS_VERIFICATION;
        } else if (rule.operator().test(actual, rule.value())) {
            status = RuleStatus.MET;
        } else {
            status = RuleStatus.NOT_MET;
        }

        return new RuleResult(rule.ruleId(), status, rule.ruleText(), rule.sourceUrl());
    }
}