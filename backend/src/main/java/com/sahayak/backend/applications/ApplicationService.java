package com.sahayak.backend.applications;

import com.sahayak.backend.catalogue.SchemeCatalogue;
import com.sahayak.backend.catalogue.SchemeRecord;
import com.sahayak.backend.rules.EligibilityEngine;
import com.sahayak.backend.rules.RuleResult;
import com.sahayak.backend.rules.RuleStatus;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ApplicationService {

    private final SchemeCatalogue catalogue;
    private final EligibilityEngine engine;
    private final ApplicationRepository repository;
    private final Clock clock;

    public ApplicationService(SchemeCatalogue catalogue,
                              EligibilityEngine engine,
                              ApplicationRepository repository,
                              Clock clock) {
        this.catalogue = catalogue;
        this.engine = engine;
        this.repository = repository;
        this.clock = clock;
    }

    /**
     * Blocks submission when any rule is NOT_MET.
     * NEEDS_VERIFICATION is allowed, because the officer can check it later.
     */
    public Application submit(String profileId, String schemeId, String instituteId,
                              Map<String, Object> profile) {
        SchemeRecord scheme = catalogue.require(schemeId);
        List<RuleResult> results = engine.evaluate(scheme.toEngineScheme(), profile);

        List<RuleResult> failed = results.stream()
                .filter(r -> r.status() == RuleStatus.NOT_MET)
                .toList();
        if (!failed.isEmpty()) {
            throw new ApplicationRejectedException(failed);
        }

        Application application = new Application(
                UUID.randomUUID().toString(),
                profileId,
                schemeId,
                instituteId,
                ApplicationStage.SUBMITTED,
                Instant.now(clock));
        return repository.save(application);
    }

    public Application get(String appId) {
        return repository.findById(appId)
                .orElseThrow(() -> new ApplicationNotFoundException(appId));
    }
}