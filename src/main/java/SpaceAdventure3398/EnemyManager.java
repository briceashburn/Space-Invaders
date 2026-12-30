/*
EnemyManager class will handle all of the enemies creation and movements. It will generate an arraylist of abstract aliens
and it will check if anyone of them has hit the screen bounds and will call on them to move and it will draw them to the
play panel. It can also return if there are no aliens and it should be able to check if any of the aliens were shot by a bullet.
*/

package SpaceAdventure3398;

import java.awt.*;
import javax.swing.*;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class EnemyManager
{
  private static Dimension getScreenSizeSafe() {
    try {
      return Toolkit.getDefaultToolkit().getScreenSize();
    } catch (java.awt.HeadlessException e) {
      return new Dimension(1920, 1080);
    }
  }

  final Dimension screenSize = getScreenSizeSafe();
  final int sWidth = screenSize.width;
  final int sHeight = screenSize.height;
  final ArrayList<Alien> aliens;
  final ArrayList<Projectile> alienBullets;
  final ArrayList<PowerUp> powerUps;
  final ImageIcon alienPic;
  final Scoreboard playerScore;
  boolean makeFaster = false;

  //constructor
  public EnemyManager()
  {
    alienPic = GameResources.icon("EnemyShip.png");
    aliens = new ArrayList<Alien>();
    alienBullets = new ArrayList<Projectile>();
    powerUps = new ArrayList<>();
    playerScore = new Scoreboard();
  }

  //fills an arraylist full of abstract aliens and puts them in a row format.
  public void makeAliens(int difficulty)
  {
    makeFaster = false;
    int rowX = sWidth/4;//x value to place the aliens
    int rowY = 15; //height to place the aliens on the same Y-coord on the same row
    for(int i = 0;i<30 + difficulty;i++)//produces x aliens
    {
      if(i%10 == 0)//limits x aliens per row
      {
        rowX = sWidth/4;
        rowY += 60;
      }
        aliens.add(new Alien(rowX,rowY,alienPic));
        rowX += 65;
    }
    gatherAlienBullets();

  }

  public void killAllAliens()
  {
    alienBullets.clear();
    aliens.clear();
    powerUps.clear();
  }

  private void gatherAlienBullets()
  {
    for(Alien a : aliens)
      alienBullets.add(a.getBullet());
  }

  //can be used to determine if there are anymore aliens
  //determine if any of the aliens has reached either the left or right side of the screen.
  //if an alien reaches it then it reverses the movement direction of all aliens.
  //Then calls for the aliens to update/move.
  public void update()
  {
    boolean boundReached = false;
    // we use the makeFaster flag to prevent repetitive allocation of
	// new Movement Type objects for the remaining aliens.
	if( ! makeFaster && aliens.size() < 5)
	{
	  makeFaster = true;
      for(Alien a : aliens)
        a.setMovement( new AlienMovementFast() );
	  }
    for(Alien a : aliens)
    {
      if(a.reachedScreenBounds())
      {
        boundReached = true;
        break;
      }
    }
    if(boundReached)
      for(Alien a : aliens)
        a.reverseDirection();
    for(Alien a : aliens)
      a.update();
  }

  void updatePowerUps()
  {
    for (PowerUp powerUp : powerUps)
      powerUp.update();
    powerUps.removeIf(powerUp -> powerUp.isBelowScreen(sHeight));
  }

  //checks to see if the players projectile hits any of the aliens.
  //if an alien is hit then it is deleted.
  public boolean checkHit(Projectile b)
  {
    for (int i = 0; i < aliens.size(); i++)
    {
      Alien a = aliens.get(i);
      if(a.gotHit(b.getPBox()))
      {
        int x = a.getXCoord();
        int y = a.getYCoord();
        a.kill();
        alienBullets.remove(i);
        aliens.remove(i);
	      playerScore.updateCurrentScore(10);
        b.setLoc(0,-15);
        if (ThreadLocalRandom.current().nextInt(5) == 0)
        {
          powerUps.add(new PowerUp(PowerUp.randomType(), x, y));
        }
        return true;
      }
    }
    return false;
  }

  boolean collectPowerUps(Player player)
  {
    boolean collected = false;
    Iterator<PowerUp> iterator = powerUps.iterator();
    while (iterator.hasNext())
    {
      PowerUp powerUp = iterator.next();
      if (powerUp.intersects(player.getHitbox()))
      {
        player.collectPowerUp(powerUp.type());
        iterator.remove();
        collected = true;
      }
    }
    return collected;
  }

  public void resetScore()
  {
    playerScore.resetScore();
  }

  public boolean saveScore(String name) {
    return playerScore.save(name);
  }

  public long getScore()
  {
	   return playerScore.getCurrentScore();
  }

  public boolean allDead()
  {
    return aliens.isEmpty();
  }

  public ArrayList<Projectile> getAlienBullets()
  {
    return alienBullets;
  }

  public void draw(Graphics g, Component c)
  {
    for(Alien a : aliens)
    {
      a.draw(g,c);
    }
    for (PowerUp powerUp : powerUps)
      powerUp.draw(g, c);
  }


}
