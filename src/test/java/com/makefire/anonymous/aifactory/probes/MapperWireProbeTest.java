package com.makefire.anonymous.aifactory.probes;

import com.makefire.anonymous.rest.dto.response.board.BoardResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import java.time.LocalDateTime;
import java.time.Duration;

@JsonTest
@EnabledIfSystemProperty(named = "factory.behavior.out", matches = ".+")
class MapperWireProbeTest {
    @Autowired
    private JacksonTester<BoardResponse> boards;

    @Autowired
    private JacksonTester<Duration> durations;

    @Test
    void writesBoard() throws Exception {
        BoardResponse board = BoardResponse.builder().id(42L).title("Probe").contents("Contents")
                .author("Author").createDate(LocalDateTime.of(2024, 3, 2, 1, 2, 3)).build();
        String json = boards.write(board).getJson();
        HttpWireProbeTest.record("board-property-order", "bean-declaration-order", json);
        HttpWireProbeTest.record("board-mapper-write", "injected-mapper-write", json);
        HttpWireProbeTest.record("board-date", "java-time-value", json);
        HttpWireProbeTest.record("mapper-duration", "duration-value", durations.write(Duration.ofMillis(1250)).getJson());
    }

    @Test
    void readsNullPrimitive() throws Exception {
        String outcome;
        try {
            outcome = "id=" + boards.parseObject("{\"id\":null,\"title\":\"Probe\"}").getId();
        } catch (Exception e) {
            outcome = e.getClass().getSimpleName();
        }
        HttpWireProbeTest.record("board-null-id", "null-for-primitive", outcome);
    }
}
