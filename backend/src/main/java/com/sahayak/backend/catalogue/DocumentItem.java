package com.sahayak.backend.catalogue;

public record DocumentItem(
        String docId,
        String name,
        String notes,
        boolean required,
        String sourceUrl) {
}