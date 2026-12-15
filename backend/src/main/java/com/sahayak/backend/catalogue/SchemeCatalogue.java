package com.sahayak.backend.catalogue;

import com.sahayak.backend.rules.Rule;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class SchemeCatalogue {

    private static final String DATA_FILE = "data/schemes.json";

    private final Map<String, SchemeRecord> schemesById;

    @Autowired
    public SchemeCatalogue(ObjectMapper objectMapper) {
        this(load(objectMapper));
    }

    SchemeCatalogue(List<SchemeRecord> records) {
        Map<String, SchemeRecord> map = new LinkedHashMap<>();
        for (SchemeRecord record : records) {
            validate(record);
            if (map.put(record.schemeId(), record) != null) {
                throw new IllegalStateException("Duplicate scheme_id: " + record.schemeId());
            }
        }
        this.schemesById = Collections.unmodifiableMap(map);
    }

    public List<SchemeRecord> list() {
        return List.copyOf(schemesById.values());
    }

    public SchemeRecord require(String schemeId) {
        SchemeRecord record = schemesById.get(schemeId);
        if (record == null) {
            throw new SchemeNotFoundException(schemeId);
        }
        return record;
    }

    private static List<SchemeRecord> load(ObjectMapper objectMapper) {
        try (InputStream in = new ClassPathResource(DATA_FILE).getInputStream()) {
            return objectMapper.readValue(in, SchemeFile.class).schemes();
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read " + DATA_FILE, e);
        }
    }

    /** Fails at startup if any source is missing, so no unsourced rule reaches the app. */
    private static void validate(SchemeRecord record) {
        requireText(record.sourceUrl(), record.schemeId() + ": scheme sourceUrl");
        if (record.lastVerified() == null) {
            throw new IllegalStateException(record.schemeId() + ": lastVerified is required");
        }
        for (Rule rule : record.rules()) {
            requireText(rule.sourceUrl(), record.schemeId() + "/" + rule.ruleId() + ": sourceUrl");
        }
        for (DocumentItem doc : record.documents()) {
            requireText(doc.sourceUrl(), record.schemeId() + "/" + doc.docId() + ": sourceUrl");
            if (doc.notes() == null) {
                throw new IllegalStateException(record.schemeId() + "/" + doc.docId() + ": notes is required");
            }
        }
    }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException(label + " is required");
        }
    }
}