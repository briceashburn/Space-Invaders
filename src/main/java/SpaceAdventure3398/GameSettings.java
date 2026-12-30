package SpaceAdventure3398;

record GameSettings(int difficulty, boolean fullScreen, boolean soundEffects, boolean music, int volume)
{
  static GameSettings defaults()
  {
    return new GameSettings(10, true, true, true, 50);
  }

  GameSettings
  {
    if (difficulty < 0 || difficulty > 20)
    {
      throw new IllegalArgumentException("Difficulty must be between 0 and 20");
    }
    if (volume < 0 || volume > 100)
    {
      throw new IllegalArgumentException("Volume must be between 0 and 100");
    }
  }
}
