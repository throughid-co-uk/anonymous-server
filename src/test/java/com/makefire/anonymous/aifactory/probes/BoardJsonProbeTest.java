package com.makefire.anonymous.aifactory.probes;

import com.makefire.anonymous.rest.dto.response.board.BoardResponse;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

@JsonTest
@EnabledIfSystemProperty(named = "factory.behavior.out", matches = ".+")
class BoardJsonProbeTest {
    @Autowired
    JacksonTester<BoardResponse> json;

    @Test
    void observeMapper() throws Exception {
        BoardResponse board = new BoardResponse(41L, "Title", "Contents", "Author",
                LocalDateTime.of(2024, 2, 3, 4, 5, 6), null);
        String body = json.write(board).getJson();
        Observations.record("board-field-order", "bean-declaration-order", body);
        Observations.record("board-date", "java-time-value",
                com.jayway.jsonpath.JsonPath.read(body, "$.createDate").toString());
        Observations.record("board-duration", "duration-value", "absent");
        Observations.record("board-write", "injected-mapper-write", body);
    }

    @Test
    void observePrimitiveRead() throws Exception {
        String observed;
        try {
            observed = "id=" + json.parseObject("{\"id\":null}").getId();
        } catch (Exception error) {
            observed = error.getClass().getSimpleName();
        }
        Observations.record("board-null-id", "null-for-primitive", observed);
    }
}
