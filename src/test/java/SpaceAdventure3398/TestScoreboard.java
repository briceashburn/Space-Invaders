package SpaceAdventure3398;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
        assertTrue(scoreboard.save("Alice Smith"));

        Scoreboard reader = new Scoreboard(tempDir.resolve("scores.txt"));

        assertEquals(999, reader.getScoreAt(0));
        assertEquals("Alice Smith", reader.getNameAt(0));
    }

    @Test
    void saveReportsWhetherTheScoreReachedTheLeaderboard() {
        assertFalse(scoreboard.save("No score"));

        scoreboard.updateCurrentScore(250);

        assertTrue(scoreboard.save("New Leader"));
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
                -10\tNegative
                just-one-field
                """);

        Scoreboard reader = new Scoreboard(scoreFile);

        assertEquals(100, reader.getScoreAt(0));
        assertEquals("Alice Smith", reader.getNameAt(0));
        assertEquals(50, reader.getScoreAt(1));
        assertEquals("Carol", reader.getNameAt(1));
    }

    @Test
    void readFailurePreservesScoresAndPreventsSaveFromReplacingTheFile() throws Exception {
        Path scoreFile = tempDir.resolve("scores.txt");
        Files.writeString(scoreFile, "100\tAlice\n");
        Scoreboard reader = new Scoreboard(scoreFile);
        Files.delete(scoreFile);
        Files.createDirectory(scoreFile);

        assertFalse(reader.readFile());
        assertEquals(100, reader.getScoreAt(0));
        reader.updateCurrentScore(1000);
        reader.save("Bob");

        assertTrue(Files.isDirectory(scoreFile));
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

    @Test
    void defaultScoreFileIsStoredOutsideTheLaunchDirectory() {
        assertEquals(
                Path.of(System.getProperty("user.home"), ".space-adventure-3398", "topScores.txt"),
                Scoreboard.defaultScoreFile());
    }

    @Test
    void migrateLegacyScoreFileCopiesExistingScoresWithoutOverwritingDestination() throws Exception {
        Path legacy = tempDir.resolve("topScores.txt");
        Path destination = tempDir.resolve("user-data").resolve("topScores.txt");
        Files.writeString(legacy, "500\tPlayer\n");

        Scoreboard.migrateLegacyScoreFile(legacy, destination);
        assertEquals("500\tPlayer\n", Files.readString(destination));

        Files.writeString(destination, "900\tNew Player\n");
        Scoreboard.migrateLegacyScoreFile(legacy, destination);

        assertEquals("900\tNew Player\n", Files.readString(destination));
    }
}
