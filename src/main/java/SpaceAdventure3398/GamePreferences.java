package SpaceAdventure3398;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

final class GamePreferences
{
  private final Path file;

  GamePreferences()
  {
    this(Path.of(System.getProperty("user.home"), ".space-adventure-3398", "settings.properties"));
  }

  GamePreferences(Path file)
  {
    this.file = file;
  }

  GameSettings load()
  {
    Properties properties = new Properties();
    try (InputStream input = Files.newInputStream(file))
    {
      properties.load(input);
    }
    catch (java.nio.file.NoSuchFileException e)
    {
      return GameSettings.defaults();
    }
    catch (IOException e)
    {
      System.err.printf("Unable to read game settings from %s: %s%n", file, e.getMessage());
      return GameSettings.defaults();
    }

    GameSettings defaults = GameSettings.defaults();
    return new GameSettings(
        readInt(properties, "difficulty", defaults.difficulty(), 0, 20),
        readBoolean(properties, "fullScreen", defaults.fullScreen()),
        readBoolean(properties, "soundEffects", defaults.soundEffects()),
        readBoolean(properties, "music", defaults.music()),
        readInt(properties, "volume", defaults.volume(), 0, 100));
  }

  boolean save(GameSettings settings)
  {
    Properties properties = new Properties();
    properties.setProperty("difficulty", Integer.toString(settings.difficulty()));
    properties.setProperty("fullScreen", Boolean.toString(settings.fullScreen()));
    properties.setProperty("soundEffects", Boolean.toString(settings.soundEffects()));
    properties.setProperty("music", Boolean.toString(settings.music()));
    properties.setProperty("volume", Integer.toString(settings.volume()));

    Path absoluteFile = file.toAbsolutePath();
    Path parent = absoluteFile.getParent();
    try
    {
      Files.createDirectories(parent);
      try (OutputStream output = Files.newOutputStream(absoluteFile))
      {
        properties.store(output, "Space Adventure 3398 settings");
      }
      return true;
    }
    catch (IOException e)
    {
      System.err.printf("Unable to save game settings to %s: %s%n", file, e.getMessage());
      return false;
    }
  }

  private static int readInt(Properties properties, String key, int fallback, int minimum, int maximum)
  {
    String value = properties.getProperty(key);
    if (value == null)
    {
      return fallback;
    }
    try
    {
      int parsed = Integer.parseInt(value);
      if (parsed >= minimum && parsed <= maximum)
      {
        return parsed;
      }
    }
    catch (NumberFormatException e)
    {
      System.err.printf("Invalid %s setting '%s'; using %d%n", key, value, fallback);
      return fallback;
    }
    System.err.printf("Out-of-range %s setting '%s'; using %d%n", key, value, fallback);
    return fallback;
  }

  private static boolean readBoolean(Properties properties, String key, boolean fallback)
  {
    String value = properties.getProperty(key);
    if (value == null)
    {
      return fallback;
    }
    if ("true".equalsIgnoreCase(value))
    {
      return true;
    }
    if ("false".equalsIgnoreCase(value))
    {
      return false;
    }
    System.err.printf("Invalid %s setting '%s'; using %s%n", key, value, fallback);
    return fallback;
  }
}
