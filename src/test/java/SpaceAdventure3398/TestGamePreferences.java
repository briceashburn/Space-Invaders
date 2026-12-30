package SpaceAdventure3398;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TestGamePreferences
{
  @TempDir
  Path tempDir;

  @Test
  void missingSettingsUseDefaults()
  {
    GamePreferences preferences = new GamePreferences(tempDir.resolve("settings.properties"));

    assertEquals(GameSettings.defaults(), preferences.load());
  }

  @Test
  void settingsRoundTripToDisk()
  {
    GamePreferences preferences = new GamePreferences(tempDir.resolve("settings.properties"));
    GameSettings settings = new GameSettings(17, false, false, true, 35);

    preferences.save(settings);

    assertEquals(settings, preferences.load());
  }

  @Test
  void invalidSettingsFallBackToSafeValues() throws Exception
  {
    Path file = tempDir.resolve("settings.properties");
    Files.writeString(file, "difficulty=99\nmusic=perhaps\n");
    GamePreferences preferences = new GamePreferences(file);
    GameSettings loaded = preferences.load();

    assertEquals(10, loaded.difficulty());
    assertEquals(true, loaded.music());
  }
}
