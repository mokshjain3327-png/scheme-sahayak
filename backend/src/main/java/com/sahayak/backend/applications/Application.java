package com.sahayak.backend.applications;

import java.time.Instant;

public record Application(
        String appId,
        String profileId,
        String schemeId,
        String instituteId,
        ApplicationStage stage,
        Instant submittedAt) {

    public Application withStage(ApplicationStage newStage) {
        return new Application(appId, profileId, schemeId, instituteId, newStage, submittedAt);
    }
}