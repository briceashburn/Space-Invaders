package SpaceAdventure3398;

import java.awt.*;
import javax.swing.*;
import java.util.*;

public class Player
{
  private static final int SPRITE_SIZE = 50;
  static final int POWER_UP_DURATION_TICKS = 500;
  private static final Font HEALTH_FONT = new Font("Courier", Font.BOLD, 25);

  private static Dimension getScreenSizeSafe() {
    try {
      return Toolkit.getDefaultToolkit().getScreenSize();
    } catch (java.awt.HeadlessException e) {
      return new Dimension(1920, 1080);
    }
  }

  final Dimension screenSize = getScreenSizeSafe();
  final int width = screenSize.width;
  final int height = screenSize.height;
  ImageIcon picture;
  boolean alive;
  int locX, locY;
  ArrayList<Projectile> bullets;
  private int health;
  private int rapidFireTicks;
  private int shieldTicks;
  private int fireCooldown;
  private int hitFlashTicks;
  private final Rectangle hitbox;

  public Player(int x, int y)
  {
    locX = x;
    locY = y;
    bullets = new ArrayList<Projectile>();
    alive = true;
    health = 100;
    hitbox = new Rectangle(locX, locY, SPRITE_SIZE, SPRITE_SIZE);
  }

  public void setPicture(ImageIcon p)
	{
		picture = p;
	}

  public void kill()
  {
    locX = (picture != null) ? 0-picture.getIconWidth() : -50;
    locY = (picture != null) ? 0-picture.getIconHeight() : -50;
    hitbox.setLocation(locX, locY);
    alive = false;
  }

  public void revive()
  {
    locX = (picture != null) ? width/2-(picture.getIconWidth()/2) : width/2;
    locY = (int)(height*.8);
    hitbox.setLocation(locX, locY);
    health = 100;
    alive = true;
    bullets.clear();
    rapidFireTicks = 0;
    shieldTicks = 0;
    fireCooldown = 0;
    hitFlashTicks = 0;
  }

  public boolean shoot()
  {
    if (!alive || fireCooldown > 0)
    {
      return false;
    }
    int offsetX = (picture != null) ? picture.getIconWidth()/2 : 25;
    Projectile b = new Projectile(2);
    b.setLoc(locX + offsetX, locY - 5);
    bullets.add(b);
    fireCooldown = rapidFireTicks > 0 ? 3 : 9;
    return true;
  }

  public void update()
  {
    hitbox.setLocation(locX, locY);
    bullets.forEach(Projectile::update);
    bullets.removeIf(Projectile::hitBound);
    rapidFireTicks = Math.max(0, rapidFireTicks - 1);
    shieldTicks = Math.max(0, shieldTicks - 1);
    fireCooldown = Math.max(0, fireCooldown - 1);
    hitFlashTicks = Math.max(0, hitFlashTicks - 1);
    if(health <= 0)
    {
      kill();
    }

  }

  public boolean checkHit(ArrayList<Projectile> b)
  {
    boolean wasHit = false;
    for(Projectile p : b)
    {
      if(hitbox.intersects(p.getPBox()))
      {
        p.setLoc(0,height+10);
        wasHit = true;
        if (shieldTicks == 0)
        {
          health -= p.getDamage();
          hitFlashTicks = 8;
        }
      }
    }
    return wasHit;
  }

  void collectPowerUp(PowerUp.Type type)
  {
    switch (type)
    {
      case RAPID_FIRE -> rapidFireTicks = POWER_UP_DURATION_TICKS;
      case SHIELD -> shieldTicks = POWER_UP_DURATION_TICKS;
      case HEALTH -> health = Math.min(100, health + 25);
    }
  }

  boolean hasShield()
  {
    return shieldTicks > 0;
  }

  boolean hasRapidFire()
  {
    return rapidFireTicks > 0;
  }

  int getRapidFireTicks()
  {
    return rapidFireTicks;
  }

  int getShieldTicks()
  {
    return shieldTicks;
  }

  int getHealth()
  {
    return health;
  }

  Rectangle getHitbox()
  {
    return new Rectangle(hitbox);
  }

  public void setX(int x)
  {
  	locX = x;
    hitbox.setLocation(locX, locY);
  }

  public ArrayList<Projectile> getBullets()
  {
    return bullets;
  }

  public boolean isAlive()
  {
    return alive;
  }

  public void draw(Graphics g, Component c)
  {
    if(alive)
    {
      if(picture != null)
      {
        g.drawImage(picture.getImage(),locX,locY,SPRITE_SIZE,SPRITE_SIZE,c);
        if (hitFlashTicks > 0)
        {
          g.setColor(new Color(255, 40, 40, 150));
          g.fillOval(locX, locY, SPRITE_SIZE, SPRITE_SIZE);
        }
        if (shieldTicks > 0)
        {
          g.setColor(Color.CYAN);
          g.drawOval(locX - 6, locY - 6, SPRITE_SIZE + 12, SPRITE_SIZE + 12);
        }
        for(Projectile b : bullets)
          b.draw(g,c);
        g.setColor(Color.red);
        g.fillRect(150,c.getHeight()-80,health*2,20);
        g.setFont(HEALTH_FONT);
        g.drawString("Health: ",20,c.getHeight()-60);
      }
      else
      {
        g.setColor(Color.blue);
        g.fillRect(locX, locY, SPRITE_SIZE, SPRITE_SIZE);
      }
    }
    else
    {
      g.setColor(Color.red);
      g.setFont(HEALTH_FONT);
      g.drawString("Health: ",20,c.getHeight()-60);
      g.drawString("Dead", 150,c.getHeight()-60);
    }


  }


}
