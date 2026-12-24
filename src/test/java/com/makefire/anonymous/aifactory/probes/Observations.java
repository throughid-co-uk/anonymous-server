package com.makefire.anonymous.aifactory.probes;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

@EnabledIfSystemProperty(named = "factory.behavior.out", matches = ".+")
final class Observations {
    @Test
    void observeNoSerializedDuration() throws Exception {
        record("api-duration", "duration-value", "absent");
    }

    static void record(String id, String obligation, String observed) throws Exception {
        Path directory = Path.of(System.getProperty("factory.behavior.out"));
        Files.createDirectories(directory);
        Files.write(directory.resolve(id + ".json"), ("{\"case\":" + quote(id)
                + ",\"obligation\":" + quote(obligation) + ",\"observed\":" + quote(observed)
                + "}\n").getBytes(StandardCharsets.UTF_8));
    }

    private static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : value.toCharArray()) {
            if (c == '\\' || c == '"') {
                out.append('\\').append(c);
            } else if (c < 32) {
                out.append(String.format("\\u%04x", (int) c));
            } else {
                out.append(c);
            }
        }
        return out.append('"').toString();
    }
}
