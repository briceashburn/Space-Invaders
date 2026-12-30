package SpaceAdventure3398;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.util.concurrent.ThreadLocalRandom;

final class PowerUp
{
  enum Type
  {
    RAPID_FIRE,
    SHIELD,
    HEALTH
  }

  private static final int SIZE = 28;
  private static final int FALL_SPEED = 3;
  private final Type type;
  private int x;
  private int y;

  PowerUp(Type type, int x, int y)
  {
    this.type = type;
    this.x = x;
    this.y = y;
  }

  static Type randomType()
  {
    Type[] types = Type.values();
    return types[ThreadLocalRandom.current().nextInt(types.length)];
  }

  Type type()
  {
    return type;
  }

  boolean intersects(Rectangle bounds)
  {
    return bounds.intersects(new Rectangle(x, y, SIZE, SIZE));
  }

  boolean isBelowScreen(int screenHeight)
  {
    return y > screenHeight;
  }

  void update()
  {
    y += FALL_SPEED;
  }

  void draw(Graphics g, Component component)
  {
    g.setColor(switch (type)
    {
      case RAPID_FIRE -> Color.YELLOW;
      case SHIELD -> Color.CYAN;
      case HEALTH -> Color.GREEN;
    });
    g.fillOval(x, y, SIZE, SIZE);
    g.setColor(Color.BLACK);
    g.drawString(switch (type)
    {
      case RAPID_FIRE -> "R";
      case SHIELD -> "S";
      case HEALTH -> "+";
    }, x + SIZE / 2 - 4, y + SIZE / 2 + 5);
  }
}
