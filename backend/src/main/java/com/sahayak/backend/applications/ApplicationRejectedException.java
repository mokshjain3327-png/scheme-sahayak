package com.sahayak.backend.applications;

import com.sahayak.backend.rules.RuleResult;
import java.util.List;

public class ApplicationRejectedException extends RuntimeException {

    private final List<RuleResult> failedRules;

    public ApplicationRejectedException(List<RuleResult> failedRules) {
        super("Application rejected: profile does not meet " + failedRules.size() + " required rule(s)");
        this.failedRules = List.copyOf(failedRules);
    }

    public List<RuleResult> getFailedRules() {
        return failedRules;
    }
}