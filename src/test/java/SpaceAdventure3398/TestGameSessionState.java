package SpaceAdventure3398;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TestGameSessionState
{
  @Test
  void pauseAndResumeOnlyAffectAnActiveGame()
  {
    GameSessionState state = new GameSessionState();

    assertFalse(state.togglePause());
    state.start();
    assertTrue(state.togglePause());
    assertTrue(state.isPaused());
    assertTrue(state.togglePause());
    assertFalse(state.isPaused());
  }

  @Test
  void stoppingWhilePausedResetsTheSession()
  {
    GameSessionState state = new GameSessionState();
    state.start();
    state.togglePause();

    state.stop();

    assertFalse(state.isRunning());
    assertFalse(state.isPaused());
    assertFalse(state.togglePause());
  }
}
