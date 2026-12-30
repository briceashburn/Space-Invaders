package SpaceAdventure3398;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TestGameResources
{
  @Test
  void existingImagesLoadFromTheClasspath()
  {
    String[] imageNames = {
      "About.png", "About_title.png", "Back.png", "EnemyShip.png", "Exit.png",
      "Play.png", "PlayerShip.png", "Restart.png", "Score_Board_Panel.png",
      "Scoreboard.png", "Settings.png", "Settings_title.png", "Title.png",
      "stillBackground.png"
    };

    for (String imageName : imageNames)
    {
      assertNotNull(GameResources.icon(imageName).getImage(), imageName);
    }
    assertNotNull(GameResources.image("Title.png"));
  }

  @Test
  void missingImagesFailWithTheResourcePath()
  {
    IllegalStateException error = assertThrows(
        IllegalStateException.class,
        () -> GameResources.icon("missing-image.png"));

    assertTrue(error.getMessage().contains("/images/missing-image.png"));
  }
}
