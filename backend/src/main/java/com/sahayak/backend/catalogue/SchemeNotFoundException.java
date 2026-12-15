package com.sahayak.backend.catalogue;

public class SchemeNotFoundException extends RuntimeException {

    public SchemeNotFoundException(String schemeId) {
        super("Scheme not found: " + schemeId);
    }
}