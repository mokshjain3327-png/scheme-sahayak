package com.sahayak.backend.applications;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryApplicationRepository implements ApplicationRepository {

    private final Map<String, Application> store = new ConcurrentHashMap<>();

    @Override
    public Application save(Application application) {
        store.put(application.appId(), application);
        return application;
    }

    @Override
    public Optional<Application> findById(String appId) {
        return Optional.ofNullable(store.get(appId));
    }
}