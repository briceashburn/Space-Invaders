package SpaceAdventure3398;

final class GameSessionState
{
  private boolean running;
  private boolean paused;

  void start()
  {
    running = true;
    paused = false;
  }

  void stop()
  {
    running = false;
    paused = false;
  }

  boolean togglePause()
  {
    if (!running)
    {
      return false;
    }
    paused = !paused;
    return true;
  }

  boolean isRunning()
  {
    return running;
  }

  boolean isPaused()
  {
    return paused;
  }
}
