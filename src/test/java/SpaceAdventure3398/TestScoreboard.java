package SpaceAdventure3398;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestScoreboard {

    @TempDir
    Path tempDir;

    private Scoreboard scoreboard;

    @BeforeEach
    void setUp() {
        scoreboard = new Scoreboard(tempDir.resolve("scores.txt"));
    }

    @Test
    void updateCurrentScoreAddsPoints() {
        scoreboard.updateCurrentScore(50);

        assertEquals(50, scoreboard.getCurrentScore());
    }

    @Test
    void updateCurrentScoreNeverGoesBelowZero() {
        scoreboard.updateCurrentScore(-9999);

        assertEquals(0, scoreboard.getCurrentScore());
    }

    @Test
    void updateCurrentScoreSaturatesInsteadOfOverflowing() {
        scoreboard.updateCurrentScore(Long.MAX_VALUE);
        scoreboard.updateCurrentScore(1);

        assertEquals(Long.MAX_VALUE, scoreboard.getCurrentScore());
    }

    @Test
    void resetScoreSetsCurrentScoreToZero() {
        scoreboard.updateCurrentScore(100);

        scoreboard.resetScore();

        assertEquals(0, scoreboard.getCurrentScore());
    }

    @Test
    void scoreAndNameAccessorsReturnSafeValuesForInvalidPositions() {
        assertEquals(-1, scoreboard.getScoreAt(-1));
        assertEquals(-1, scoreboard.getScoreAt(100));
        assertEquals("", scoreboard.getNameAt(-1));
        assertEquals("", scoreboard.getNameAt(100));
    }

    @Test
    void saveAndReadPreserveNamesWithSpaces() {
        scoreboard.updateCurrentScore(999);
        scoreboard.save("Alice Smith");

        Scoreboard reader = new Scoreboard(tempDir.resolve("scores.txt"));

        assertEquals(999, reader.getScoreAt(0));
        assertEquals("Alice Smith", reader.getNameAt(0));
    }

    @Test
    void saveUsesFallbackForBlankOrMissingNames() {
        scoreboard.updateCurrentScore(10);

        assertDoesNotThrow(() -> scoreboard.save(null));
        assertEquals("Unknown", scoreboard.getNameAt(0));
    }

    @Test
    void readFileSkipsMalformedLinesAndSortsValidScores() throws Exception {
        Path scoreFile = tempDir.resolve("malformed-scores.txt");
        Files.writeString(scoreFile, """
                50\tCarol
                not-a-score\tBob
                100\tAlice Smith
                just-one-field
                """);

        Scoreboard reader = new Scoreboard(scoreFile);

        assertEquals(100, reader.getScoreAt(0));
        assertEquals("Alice Smith", reader.getNameAt(0));
        assertEquals(50, reader.getScoreAt(1));
        assertEquals("Carol", reader.getNameAt(1));
    }

    @Test
    void missingScoreFileStartsWithPlaceholderEntries() {
        assertEquals("------", scoreboard.getNameAt(0));
        assertEquals(0, scoreboard.getScoreAt(0));
    }

    @Test
    void getScoresReturnsNonNullText() {
        assertNotNull(scoreboard.getScores());
    }
}
