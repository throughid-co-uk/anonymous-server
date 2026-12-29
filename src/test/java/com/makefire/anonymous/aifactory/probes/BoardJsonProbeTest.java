package com.makefire.anonymous.aifactory.probes;

import com.makefire.anonymous.rest.dto.response.board.BoardResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

@JsonTest
@EnabledIfSystemProperty(named = "factory.behavior.out", matches = ".+")
class BoardJsonProbeTest {
    static final class Observations {
        static void record(String id, String obligation, String value) throws Exception {
            Path directory = Path.of(System.getProperty("factory.behavior.out"));
            Files.createDirectories(directory);
            Files.writeString(directory.resolve(id + ".json"), "{\"case\":" + quote(id)
                    + ",\"obligation\":" + quote(obligation) + ",\"observed\":" + quote(value) + "}");
        }

        private static String quote(String value) {
            StringBuilder out = new StringBuilder("\"");
            for (char c : value.toCharArray()) {
                if (c == '\\' || c == '"') out.append('\\').append(c);
                else if (c < 32) out.append(String.format("\\u%04x", (int) c));
                else out.append(c);
            }
            return out.append('"').toString();
        }
    }

    @Autowired
    private JacksonTester<BoardResponse> json;

    @Test
    void writesProjectResponse() throws Exception {
        String body = json.write(BoardResponse.builder().id(7L).title("title").contents("contents")
                .author("author").createDate(LocalDateTime.of(2024, 2, 3, 4, 5, 6)).build()).getJson();
        Observations.record("board-declaration-order", "bean-declaration-order", body);
        Observations.record("board-local-date", "java-time-value", body);
        Observations.record("board-mapper-write", "injected-mapper-write", body);
        Observations.record("no-duration-dto", "duration-value", "absent");
    }

    @Test
    void readsProjectResponse() throws Exception {
        Observations.record("board-null-id", "null-for-primitive", read("{\"id\":null}"));
        Observations.record("board-trailing-object", "trailing-tokens", read("{\"id\":7} {}"));
    }

    private String read(String body) throws Exception {
        try {
            return "id=" + json.parseObject(body).getId();
        } catch (java.io.IOException ex) {
            return ex.getClass().getName();
        }
    }
}
