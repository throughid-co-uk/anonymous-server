package com.makefire.anonymous.config.swagger;

import com.makefire.anonymous.support.SpringMockMvcTestSupport;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SwaggerConfigTest extends SpringMockMvcTestSupport {
    @Test
    void documentsOnlyRestPackage() throws Exception {
        mockMvc.perform(get("/v3/api-docs").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/v1/healthCheck'].get").exists())
                .andExpect(jsonPath("$.paths['/swagger-resources']").doesNotHaveJsonPath());
    }
}
