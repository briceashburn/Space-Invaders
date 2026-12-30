package SpaceAdventure3398;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

final class GameResources
{
  private GameResources()
  {
  }

  static BufferedImage image(String name)
  {
    URL resource = resource(name);
    try
    {
      BufferedImage image = ImageIO.read(resource);
      if (image == null)
      {
        throw new IllegalStateException("Unsupported image format for " + resource);
      }
      return image;
    }
    catch (IOException e)
    {
      throw new IllegalStateException("Unable to load image resource " + resource, e);
    }
  }

  static ImageIcon icon(String name)
  {
    return new ImageIcon(image(name));
  }

  private static URL resource(String name)
  {
    String path = "/images/" + name;
    URL resource = GameResources.class.getResource(path);
    if (resource == null)
    {
      throw new IllegalStateException("Missing required game image resource: " + path);
    }
    return resource;
  }
}
