
package dev.karl.chess;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UciEngineTest {
    private static final String ENGINE = System.getProperty("engine", "stockfish");

    @Test
    void startposReturnsMove() {
        try (var e = new UciEngine(ENGINE)) {
            String move = e.bestMoveStartPos(300, null);
            assertNotNull(move);
            assertTrue(move.matches("[a-h][1-8][a-h][1-8][qrbn]?"));
        }
    }
}
