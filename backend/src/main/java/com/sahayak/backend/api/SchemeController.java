package com.sahayak.backend.api;

import com.sahayak.backend.catalogue.DocumentItem;
import com.sahayak.backend.catalogue.SchemeCatalogue;
import com.sahayak.backend.catalogue.SchemeRecord;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/schemes")
public class SchemeController {

    private final SchemeCatalogue catalogue;

    public SchemeController(SchemeCatalogue catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping
    public Map<String, Object> list() {
        List<Map<String, Object>> items = catalogue.list().stream()
                .map(s -> Map.<String, Object>of(
                        "scheme_id", s.schemeId(),
                        "name", s.name(),
                        "department", s.department(),
                        "last_verified", s.lastVerified().toString(),
                        "source_url", s.sourceUrl()))
                .toList();
        return Map.of("schemes", items);
    }

    @GetMapping("/{schemeId}/documents")
    public Map<String, Object> documents(@PathVariable String schemeId) {
        SchemeRecord scheme = catalogue.require(schemeId);
        List<Map<String, Object>> docs = scheme.documents().stream()
                .map(SchemeController::toDocumentJson)
                .toList();
        return Map.of("scheme_id", scheme.schemeId(), "documents", docs);
    }

    private static Map<String, Object> toDocumentJson(DocumentItem doc) {
        return Map.of(
                "doc_id", doc.docId(),
                "name", doc.name(),
                "notes", doc.notes(),
                "required", doc.required(),
                "source_url", doc.sourceUrl());
    }
}