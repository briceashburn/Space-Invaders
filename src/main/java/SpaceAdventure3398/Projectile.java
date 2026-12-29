package SpaceAdventure3398;

import java.awt.*;

public class Projectile extends Rectangle
{
  private static Dimension getScreenSizeSafe() {
    try {
      return Toolkit.getDefaultToolkit().getScreenSize();
    } catch (java.awt.HeadlessException e) {
      return new Dimension(1920, 1080);
    }
  }

  final Dimension screenSize = getScreenSizeSafe();
  final int ScreenWidth = screenSize.width;
  final int ScreenHeight = screenSize.height;
  int locx, locy;
  final int myWidth, myHeight, speed, owner;//1 = alien, 2 = player
  int damage;
  final Rectangle pBox;

  //pass either a 1 or 2 to the class to control the direction that the bullet travels in
  //this will make it go up if it's from a player and down if it's from an alien
  //it also will tell if the bullet belongs to a player or an enemy if needed
	Projectile(int owner)
	{
		locx= -15;
		locy = -15;
		myWidth = 7;
	  myHeight = 10;
    speed = 12;
    damage = 10;
    this.owner = owner;
    pBox = new Rectangle(locx, locy, myWidth, myHeight);
	}

	public void update()
	{
    if(locy > -15 && locy < ScreenHeight+15)
      if(owner == 1)
        locy += speed;
      else if(owner == 2)
        locy -= speed;
    pBox.setLocation(locx, locy);
	}

  public void setLoc(int x, int y)
  {
    locx = x;
    locy = y;
    pBox.setLocation(x, y);
  }

  public boolean hitBound()
  {
    if(locy < -10 || locy > ScreenHeight+15)
      return true;
    return false;
  }

  public void setDamage(int d)
  {
    damage = d;
  }

  public int getDamage()
  {
    return damage;
  }

  public Rectangle getPBox()
  {
    return pBox;
  }


  public int getYCoord()
  {
 	  return locy;
  }

  public int getXCoord()
  {
    return locx;
  }


  public void draw(Graphics g, Component c)
	{
		g.setColor(Color.yellow);
    g.fillRect(locx,locy,myWidth,myHeight);
	}


}
