package com.sahayak.backend.applications;

import java.util.Optional;

public interface ApplicationRepository {

    Application save(Application application);

    Optional<Application> findById(String appId);
}