package com.makefire.anonymous.aifactory.probes;

import com.makefire.anonymous.aifactory.probes.factoryharness.FactoryProbeHarness;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;

import java.util.Map;
import java.util.StringJoiner;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@EnabledIfSystemProperty(named = "factory.behavior.out", matches = ".+")
class HttpWireProbeTest extends FactoryProbeHarness {
    @Autowired
    @org.springframework.beans.factory.annotation.Qualifier("requestMappingHandlerAdapter")
    private RequestMappingHandlerAdapter adapter;

    @Test
    void converter() throws Exception {
        Object converter = adapter.getMessageConverters().stream()
                .filter(c -> c.canWrite(Map.class, MediaType.APPLICATION_JSON)).findFirst().orElseThrow();
        StringJoiner chain = new StringJoiner(" < ");
        for (Class<?> type = converter.getClass(); type != null; type = type.getSuperclass()) {
            chain.add(type.getName());
        }
        record("mvc-converter", "http-json-converter", chain.toString());
    }

    @Test
    void healthResponse() throws Exception {
        var accept = perform(get(PREPARED_HTTP_JSON_MEDIA_TYPE_2).accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();
        var noAccept = perform(get(PREPARED_HTTP_JSON_MEDIA_TYPE_2)).andReturn().getResponse();
        record("health-media", "http-json-media-type",
                "accept-json=" + accept.getContentType() + "; no-accept=" + noAccept.getContentType());
        record("health-response", "http-json-config-response", stableBody(accept.getContentAsString()));
    }

    @Test
    void boardWithUnknownProperty() throws Exception {
        String body = PREPARED_HTTP_JSON_CONFIG_REQUEST_1_BODY.replace("\"id\":1,", "")
                .replace("}", ",\"unmappedProbeProperty\":true}");
        String outcome = postOutcome(body);
        record("mvc-unknown", "unknown-property-request", outcome);
        record("mvc-request", "http-json-config-request", outcome);
    }

    @Test
    void boardWithTrailingTokens() throws Exception {
        String body = PREPARED_HTTP_JSON_CONFIG_REQUEST_1_BODY.replace("\"id\":1,", "");
        record("mvc-trailing", "trailing-tokens", postOutcome(body + " {}"));
    }

    static void record(String id, String obligation, String observed) throws java.io.IOException {
        var dir = java.nio.file.Path.of(System.getProperty("factory.behavior.out"));
        java.nio.file.Files.createDirectories(dir);
        java.nio.file.Files.writeString(dir.resolve(id + ".json"), "{\"case\":" + quote(id)
                + ",\"obligation\":" + quote(obligation) + ",\"observed\":" + quote(observed) + "}");
    }

    private static String quote(String value) {
        StringBuilder result = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            if (c == '"' || c == '\\') {
                result.append('\\').append(c);
            } else if (c < 32) {
                result.append(String.format("\\u%04x", (int) c));
            } else {
                result.append(c);
            }
        }
        return result.append('"').toString();
    }

    private String postOutcome(String body) throws Exception {
        MvcResult result = perform(post(PREPARED_HTTP_JSON_CONFIG_REQUEST_1)
                .contentType(MediaType.APPLICATION_JSON).content(body)).andReturn();
        return result.getResponse().getStatus() + " " + stableBody(result.getResponse().getContentAsString());
    }

    private static String stableBody(String body) {
        return body.replaceAll("(\"(?:timestamp|createDate|modifiedDate)\"\\s*:\\s*)\"[^\"]*\"", "$1\"<date>\"")
                .replaceAll("(?<prefix>\"id\"\\s*:\\s*)[0-9]+", "${prefix}0");
    }
}
