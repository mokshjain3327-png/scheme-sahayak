package com.sahayak.backend.catalogue;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sahayak.backend.api.SchemeController;
import com.sahayak.backend.catalogue.SchemeCatalogue;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(SchemeController.class)
@Import(SchemeCatalogue.class)
class SchemeControllerTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void listsBothSchemesWithSources() throws Exception {
        mvc.perform(get("/api/schemes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schemes.length()").value(2))
                .andExpect(jsonPath("$.schemes[0].source_url").isNotEmpty());
    }

    @Test
    void returnsDocumentChecklist() throws Exception {
        mvc.perform(get("/api/schemes/post_matric_sc/documents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.scheme_id").value("post_matric_sc"))
                .andExpect(jsonPath("$.documents.length()").value(6));
    }

    @Test
    void unknownSchemeReturnsStandardNotFound() throws Exception {
        mvc.perform(get("/api/schemes/nope/documents"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("SCHEME_NOT_FOUND"));
    }
}