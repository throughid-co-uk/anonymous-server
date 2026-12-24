package com.makefire.anonymous.aifactory.probes;

import com.makefire.anonymous.aifactory.probes.factoryharness.FactoryProbeHarness;
import com.jayway.jsonpath.JsonPath;
import java.util.Map;
import java.util.StringJoiner;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@EnabledIfSystemProperty(named = "factory.behavior.out", matches = ".+")
class BoardHttpJsonProbeTest extends FactoryProbeHarness {
    private static final Pattern CLOCK = Pattern.compile("(\"timestamp\"\\s*:\\s*)(\"[^\"]*\"|-?\\d+(?:\\.\\d+)?)");

    @Autowired
    @org.springframework.beans.factory.annotation.Qualifier("requestMappingHandlerAdapter")
    RequestMappingHandlerAdapter adapter;

    @Test
    void observeResponse() throws Exception {
        StringJoiner chain = new StringJoiner(" < ");
        Object converter = adapter.getMessageConverters().stream()
                .filter(c -> c.canWrite(Map.class, MediaType.APPLICATION_JSON))
                .findFirst().orElseThrow();
        for (Class<?> type = converter.getClass(); type != null; type = type.getSuperclass()) {
            chain.add(type.getName());
        }
        Observations.record("mvc-writer", "http-json-converter", chain.toString());

        var accepted = perform(get(PREPARED_HTTP_JSON_MEDIA_TYPE_2).accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();
        var unconstrained = perform(get(PREPARED_HTTP_JSON_MEDIA_TYPE_2)).andReturn().getResponse();
        Observations.record("health-media", "http-json-media-type",
                "accept-json=" + accepted.getContentType() + "; no-accept=" + unconstrained.getContentType());

        String body = perform(get(PREPARED_HTTP_JSON_CONFIG_RESPONSE_2)).andReturn().getResponse().getContentAsString();
        // Preserve the clock value's JSON representation, but not the wall-clock reading.
        String normalized = CLOCK.matcher(body).replaceAll(m -> {
            String value = m.group(2);
            return m.group(1) + (value.startsWith("\"") ? value.replaceAll("\\.\\d+", ".0")
                    .replaceAll("\\d", "0") : (value.contains(".") ? "0.0" : "0"));
        });
        Observations.record("health-response-format", "http-json-config-response", normalized);
    }

    @Test
    void observeRequest() throws Exception {
        String body = PREPARED_HTTP_JSON_CONFIG_REQUEST_1_BODY.replace("\"id\":1,", "");
        String unknown = "{\"extraProbeField\":true," + body.substring(1);
        String outcome = write(unknown);
        Observations.record("board-unknown", "unknown-property-request", outcome);
        Observations.record("board-http-unknown", "http-json-config-request", outcome);
        Observations.record("board-trailing", "trailing-tokens", write(body + " {}"));
    }

    private String write(String body) throws Exception {
        MvcResult result = perform(post(PREPARED_HTTP_JSON_CONFIG_REQUEST_1)
                .contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();
        var response = result.getResponse();
        String responseBody = response.getContentAsString();
        return response.getStatus() + (response.getStatus() == 200
                ? "; title=" + JsonPath.read(responseBody, "$.data.title")
                : "; body=" + responseBody);
    }
}
