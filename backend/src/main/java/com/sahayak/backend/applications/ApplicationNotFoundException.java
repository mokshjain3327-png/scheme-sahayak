package com.sahayak.backend.applications;

public class ApplicationNotFoundException extends RuntimeException {

    public ApplicationNotFoundException(String appId) {
        super("Application not found: " + appId);
    }
}