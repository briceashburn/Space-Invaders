/*
  Author: Brice Ashburn

  This class will be running the game and it's various moving components such as the background, player, and enemies
*/
package SpaceAdventure3398;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;




public class PlayRunner extends JPanel implements ActionListener
{
  private static final int PLAYER_SIZE = 50;
  private static final Font STAGE_FONT = new Font("courier",Font.BOLD,50);
  private static final Color SCORE_COLOR = new Color(51, 150, 255);

  final Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
  final int width = screenSize.width;
  final int height = screenSize.height;
  private JButton back,restart;//back button to return to the menu. restart to reset the game once it's over.
  ImageIcon backPic, playerPic, restartPic;
  private boolean running;
  private final ScreenManager manager;
  final Background background = new Background();

  final Player playerShip;
  final EnemyManager aMan = new EnemyManager();

  int stage,stageDelay;
  boolean newStage;
  boolean nameInputted = false;

  int difficulty;

  // variables used to move and maintain player ship position
  private int xDelta = 0;
  private final Timer gameLoop;
  private int xPos = width/2 - PLAYER_SIZE/2;
  private boolean leftPressed;
  private boolean rightPressed;

  public PlayRunner(ScreenManager manager)
  {
    this.manager = manager;
    backPic = GameResources.icon("Back.png");
    restartPic = GameResources.icon("Restart.png");
    playerPic = GameResources.icon("PlayerShip.png");

    this.setLayout(null);

    background.giveFrameWidth(width);
    setButton();//adds the back button

    playerShip = new Player(xPos, (int)(height*0.80) );
    playerShip.setPicture(playerPic);


	/*************************************************************************/
	/* Solution suggested by MadProgrammer on stackoverflow at:
	/*    https://stackoverflow.com/questions/15192610/java-object-movement
	/*************************************************************************/
	// Used to move and maintain ship position
	InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
	ActionMap am = getActionMap();
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, false), "pressed.left");
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, false), "pressed.right");
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, false), "pressed.space");
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, true), "released.left");
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, true), "released.right");

    am.put("pressed.left", new MoveAction(-1, true));
    am.put("pressed.right", new MoveAction(1, true));
    am.put("pressed.space", new AbstractAction()
    {
      public void actionPerformed(ActionEvent e)
      {
        if (running && playerShip.isAlive()) {
          playerShip.shoot();
        }
      }
    });
    am.put("released.left", new MoveAction(-1, false));
    am.put("released.right", new MoveAction(1, false));

	/***************************************************************/

    stage = 0;
    stageDelay = 0;
    newStage = false;

    difficulty = manager.accessDifficultySetting();
    running = false;

    gameLoop = new Timer(20, e -> updateGame());
    gameLoop.setInitialDelay(0);
    gameLoop.setCoalesce(true);
  }

	private final class MoveAction extends AbstractAction {

		private final int direction;
		private final boolean keyDown;

		public MoveAction(int direction, boolean down) {
		    this.direction = direction;
		    keyDown = down;
		}

		@Override
		public void actionPerformed(ActionEvent e) {
        if (direction < 0) {
          leftPressed = keyDown;
        } else {
          rightPressed = keyDown;
        }
        xDelta = (rightPressed ? 15 : 0) - (leftPressed ? 15 : 0);
		}
	}


  //makes the back button and restart button
  private void setButton()
  {
    back = new JButton(backPic);
    back.setOpaque(false);
    back.setContentAreaFilled(false);
    back.setBorder(BorderFactory.createEmptyBorder());
    back.addActionListener(this);
    this.add(back);

    restart = new JButton(restartPic);
    restart.setOpaque(false);
    restart.setContentAreaFilled(false);
    restart.setBorder(BorderFactory.createEmptyBorder());
    restart.addActionListener(new ActionListener()
    {
      public void actionPerformed(ActionEvent e)
      {
        resetGame();
        manager.showMenu();
      }
    });
    restart.setVisible(false);
    this.add(restart);
    addComponentListener(new ComponentAdapter()
    {
      @Override
      public void componentResized(ComponentEvent e)
      {
        layoutControls();
      }
    });
    layoutControls();
  }

  private void layoutControls()
  {
    int panelWidth = getWidth() > 0 ? getWidth() : width;
    int panelHeight = getHeight() > 0 ? getHeight() : height;
    int margin = Math.max(12, Math.min(panelWidth, panelHeight) / 40);
    back.setBounds(margin, margin, backPic.getIconWidth(), backPic.getIconHeight());
    restart.setBounds(
        (panelWidth - restartPic.getIconWidth()) / 2,
        (panelHeight - restartPic.getIconHeight()) / 2,
        restartPic.getIconWidth(),
        restartPic.getIconHeight());
  }

  //starts gameplay updates
  public void startPlay()
  {
    if (!playerShip.isAlive()) {
      resetGame();
    }
    difficulty = manager.accessDifficultySetting();
    running = true;
    leftPressed = false;
    rightPressed = false;
    xDelta = 0;
    gameLoop.start();
  }

  public void stopPlay()
  {
    running = false;
    leftPressed = false;
    rightPressed = false;
    xDelta = 0;
    gameLoop.stop();
  }

  private void resetGame()
  {
    aMan.killAllAliens();
    difficulty = manager.accessDifficultySetting();
    playerShip.revive();
    stage = 0;
    stageDelay = 0;
    newStage = false;
    xPos = width/2 - PLAYER_SIZE/2;
    restart.setVisible(false);
    nameInputted = false;
    aMan.resetScore();
  }

  //updates all of the gameplay parts
  private void updateGame()
  {
    if(running)
    {
      xPos = Math.max(0, Math.min(getWidth() - PLAYER_SIZE, xPos + xDelta));
      playerShip.setX(xPos);
      background.update();
      if(aMan.allDead() && !newStage)
      {
        stage++;
        newStage = true;
      }
      else if(stageDelay < 100 && newStage)
      {
        stageDelay++;
      }
      else
      {
        if(aMan.allDead())
          aMan.makeAliens(difficulty);
        newStage = false;
        stageDelay = 0;
        aMan.update();
        for(Projectile b : playerShip.getBullets())
          aMan.checkHit(b);
      }

      if(playerShip.isAlive())
      {
        playerShip.checkHit(aMan.getAlienBullets());
        playerShip.update();
      }
      else
      {
        if(!nameInputted)
        {
          nameInputted = true;
          String name = JOptionPane.showInputDialog("Enter Name");
          if (name == null || name.isBlank()) name = "Unknown";
          aMan.saveScore(name);
        }
        restart.setVisible(true);
        stopPlay();
      }

      repaint();
    }
  }

  //goes back to the menu screen
 // @Override
  public void actionPerformed(ActionEvent e)
  {
    stopPlay();
    manager.showMenu();
  }


	@Override
	public Dimension getPreferredSize() {
		return screenSize;
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		g.setColor(Color.black);
		g.fillRect(0, 0, getWidth(), getHeight());
		background.draw(g, getWidth(), getHeight());
    aMan.draw(g,this);

		playerShip.draw(g,this);
		g.setColor(SCORE_COLOR);
		g.drawString("Score:  " + aMan.getScore(), 20, getHeight() - 100);

    if(newStage)
    {
      g.setColor(Color.yellow);
      g.setFont(STAGE_FONT);
      g.drawString("Stage: " + stage,getWidth()/2-100,getHeight()/2);
    }

	}

}
