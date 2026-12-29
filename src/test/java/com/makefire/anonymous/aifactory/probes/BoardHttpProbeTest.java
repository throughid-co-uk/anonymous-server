package com.makefire.anonymous.aifactory.probes;

import com.makefire.anonymous.aifactory.probes.factoryharness.FactoryProbeHarness;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;

import java.util.Map;
import com.makefire.anonymous.aifactory.probes.BoardJsonProbeTest.Observations;
import java.util.StringJoiner;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@EnabledIfSystemProperty(named = "factory.behavior.out", matches = ".+")
class BoardHttpProbeTest extends FactoryProbeHarness {
    @Autowired
    private RequestMappingHandlerAdapter requestMappingHandlerAdapter;

    @Test
    void writesBoardList() throws Exception {
        MvcResult withAccept = perform(get(PREPARED_HTTP_JSON_CONFIG_RESPONSE_1)
                .accept(MediaType.APPLICATION_JSON)).andReturn();
        MvcResult withoutAccept = perform(get(PREPARED_HTTP_JSON_MEDIA_TYPE_1)).andReturn();
        Observations.record("board-http-media", "http-json-media-type",
                "accept-json=" + withAccept.getResponse().getContentType()
                        + "; no-accept=" + withoutAccept.getResponse().getContentType());
        Observations.record("board-http-response", "http-json-config-response",
                normalize(withAccept.getResponse().getContentAsString()));

        Object converter = requestMappingHandlerAdapter.getMessageConverters().stream()
                .filter(c -> c.canWrite(Map.class, MediaType.APPLICATION_JSON)).findFirst().orElseThrow();
        StringJoiner chain = new StringJoiner(" < ");
        for (Class<?> type = converter.getClass(); type != null; type = type.getSuperclass()) {
            chain.add(type.getName());
        }
        Observations.record("board-http-converter", "http-json-converter", chain.toString());
    }

    @Test
    void readsUnknownRequestProperty() throws Exception {
        String request = PREPARED_HTTP_JSON_CONFIG_REQUEST_1_BODY.replace("}", ",\"probeExtra\":true}");
        MvcResult result = perform(post(PREPARED_HTTP_JSON_CONFIG_REQUEST_1)
                .contentType(MediaType.APPLICATION_JSON).content(request)).andReturn();
        String body = normalize(result.getResponse().getContentAsString())
                .replaceAll("(\"id\"\\s*:\\s*)[0-9]+", "$1<id>");
        String outcome = "status=" + result.getResponse().getStatus() + "; body=" + body;
        Observations.record("board-unknown-property", "unknown-property-request", outcome);
        Observations.record("board-http-request", "http-json-config-request", outcome);
    }

    private static String normalize(String body) {
        return body.replaceAll("(\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2})(?:\\.\\d+)?", "<iso-date-time>")
                .replaceAll("(\"timestamp\"\\s*:\\s*)-?[0-9]+(?:\\.[0-9]+)?", "$1<numeric-date-time>");
    }
}
