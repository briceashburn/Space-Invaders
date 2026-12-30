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
  private JButton back, pauseButton, restart;
  ImageIcon backPic, playerPic, restartPic;
  private final GameSessionState session = new GameSessionState();
  private boolean newHighScore;
  private boolean pauseKeyDown;
  private boolean firePressed;
  private boolean rapidFireTipShown;
  private int rapidFireTipTicks;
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
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, true), "released.space");
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0, false), "pressed.pause");
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_P, 0, true), "released.pause");
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0, true), "released.left");
    im.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0, true), "released.right");

    am.put("pressed.left", new MoveAction(-1, true));
    am.put("pressed.right", new MoveAction(1, true));
    am.put("pressed.space", new AbstractAction()
    {
      public void actionPerformed(ActionEvent e)
      {
        firePressed = true;
        tryShoot();
      }
    });
    am.put("released.space", new AbstractAction()
    {
      @Override
      public void actionPerformed(ActionEvent e)
      {
        firePressed = false;
      }
    });
    am.put("pressed.pause", new AbstractAction()
    {
      @Override
      public void actionPerformed(ActionEvent e)
      {
        if (!pauseKeyDown)
        {
          pauseKeyDown = true;
          togglePause();
        }
      }
    });
    am.put("released.pause", new AbstractAction()
    {
      @Override
      public void actionPerformed(ActionEvent e)
      {
        pauseKeyDown = false;
      }
    });
    am.put("released.left", new MoveAction(-1, false));
    am.put("released.right", new MoveAction(1, false));

	/***************************************************************/

    stage = 0;
    stageDelay = 0;
    newStage = false;

    difficulty = manager.accessDifficultySetting();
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
        if (!session.isRunning() || session.isPaused()) {
          if (!keyDown) {
            if (direction < 0) {
              leftPressed = false;
            } else {
              rightPressed = false;
            }
          }
          xDelta = 0;
          return;
        }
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

    pauseButton = new JButton("Pause (P)");
    pauseButton.addActionListener(event -> togglePause());
    this.add(pauseButton);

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
    pauseButton.setBounds(panelWidth - margin - 120, margin, 120, 36);
    restart.setBounds(
        (panelWidth - restartPic.getIconWidth()) / 2,
        panelHeight / 2 + 70,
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
    session.start();
    newHighScore = false;
    pauseKeyDown = false;
    firePressed = false;
    leftPressed = false;
    rightPressed = false;
    xDelta = 0;
    pauseButton.setText("Pause (P)");
    pauseButton.setVisible(true);
    gameLoop.start();
    manager.audio().startMusic();
  }

  public void stopPlay()
  {
    session.stop();
    leftPressed = false;
    rightPressed = false;
    firePressed = false;
    xDelta = 0;
    gameLoop.stop();
    pauseButton.setVisible(false);
    manager.audio().stopMusic();
  }

  private void togglePause()
  {
    if (!session.isRunning())
    {
      return;
    }
    session.togglePause();
    leftPressed = false;
    rightPressed = false;
    firePressed = false;
    xDelta = 0;
    pauseButton.setText(session.isPaused() ? "Resume (P)" : "Pause (P)");
    if (session.isPaused())
    {
      gameLoop.stop();
      manager.audio().stopMusic();
    }
    else
    {
      gameLoop.start();
      manager.audio().startMusic();
    }
    repaint();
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
    newHighScore = false;
    rapidFireTipTicks = 0;
    aMan.resetScore();
  }

  //updates all of the gameplay parts
  private void updateGame()
  {
    if(session.isRunning() && !session.isPaused())
    {
      if (firePressed)
      {
        tryShoot();
      }
      rapidFireTipTicks = Math.max(0, rapidFireTipTicks - 1);
      xPos = Math.max(0, Math.min(getWidth() - PLAYER_SIZE, xPos + xDelta));
      playerShip.setX(xPos);
      background.update();
      aMan.updatePowerUps();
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
        {
          aMan.makeAliens(difficulty);
          manager.audio().play(GameAudio.Effect.WAVE_START);
        }
        newStage = false;
        stageDelay = 0;
        aMan.update();
        for(Projectile b : playerShip.getBullets())
        {
          if (aMan.checkHit(b))
          {
            manager.audio().play(GameAudio.Effect.ENEMY_HIT);
          }
        }
      }

      if(playerShip.isAlive())
      {
        if (aMan.collectPowerUps(playerShip))
        {
          manager.audio().play(GameAudio.Effect.POWER_UP);
          if (!rapidFireTipShown && playerShip.hasRapidFire())
          {
            rapidFireTipShown = true;
            rapidFireTipTicks = 180;
          }
        }
        if (playerShip.checkHit(aMan.getAlienBullets()))
        {
          manager.audio().play(GameAudio.Effect.PLAYER_HIT);
        }
        playerShip.update();
      }
      else
      {
        if(!nameInputted)
        {
          nameInputted = true;
          String name = JOptionPane.showInputDialog("Enter Name");
          if (name == null || name.isBlank()) name = "Unknown";
          newHighScore = aMan.saveScore(name);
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
    drawPowerUpStatus(g);

    if (session.isPaused())
    {
      drawOverlay(g, "PAUSED", "Press P or select Resume to continue");
    }
    else if (!playerShip.isAlive())
    {
      drawOverlay(g, "GAME OVER",
          "Wave reached: " + stage + "    Score: " + aMan.getScore()
              + (newHighScore ? "    NEW HIGH SCORE!" : ""));
    }

    if(newStage && !session.isPaused() && playerShip.isAlive())
    {
      g.setColor(Color.yellow);
      g.setFont(STAGE_FONT);
      g.drawString("Stage: " + stage,getWidth()/2-100,getHeight()/2);
    }
    if (rapidFireTipTicks > 0 && playerShip.isAlive() && !session.isPaused())
    {
      drawRapidFireTip(g);
    }
  }

  private void tryShoot()
  {
    if (session.isRunning() && !session.isPaused() && playerShip.isAlive() && playerShip.shoot())
    {
      manager.audio().play(GameAudio.Effect.SHOT);
    }
  }

  private void drawPowerUpStatus(Graphics g)
  {
    int margin = Math.max(12, Math.min(getWidth(), getHeight()) / 40);
    int barWidth = 180;
    int x = getWidth() - margin - barWidth;
    int y = margin + 46;
    if (playerShip.hasRapidFire())
    {
      drawPowerUpBar(g, x, y, "RAPID FIRE", playerShip.getRapidFireTicks(), Color.YELLOW);
      y += 42;
    }
    if (playerShip.hasShield())
    {
      drawPowerUpBar(g, x, y, "SHIELD", playerShip.getShieldTicks(), Color.CYAN);
    }
  }

  private void drawPowerUpBar(Graphics g, int x, int y, String label, int remainingTicks, Color color)
  {
    g.setColor(new Color(0, 0, 0, 170));
    g.fillRoundRect(x - 8, y - 4, 196, 38, 8, 8);
    g.setColor(Color.WHITE);
    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
    int seconds = (int) Math.ceil(remainingTicks / 50.0);
    g.drawString(label + "  " + seconds + "s", x, y + 10);
    g.setColor(Color.DARK_GRAY);
    g.fillRect(x, y + 16, 180, 10);
    int fillWidth = (int) (180.0 * remainingTicks / Player.POWER_UP_DURATION_TICKS);
    g.setColor(color);
    g.fillRect(x, y + 16, fillWidth, 10);
    g.setColor(Color.WHITE);
    g.drawRect(x, y + 16, 180, 10);
  }

  private void drawRapidFireTip(Graphics g)
  {
    String message = "RAPID FIRE ACTIVE  -  Hold SPACE to fire quickly";
    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
    FontMetrics metrics = g.getFontMetrics();
    int width = Math.min(getWidth() - 40, metrics.stringWidth(message) + 32);
    int x = (getWidth() - width) / 2;
    int y = Math.max(70, getHeight() / 8);
    g.setColor(new Color(0, 0, 0, 190));
    g.fillRoundRect(x, y, width, 44, 12, 12);
    g.setColor(Color.WHITE);
    g.drawString(message, (getWidth() - metrics.stringWidth(message)) / 2, y + 29);
  }

  private void drawOverlay(Graphics g, String title, String detail)
  {
    g.setColor(new Color(0, 0, 0, 180));
    g.fillRect(0, 0, getWidth(), getHeight());
    g.setColor(Color.WHITE);
    g.setFont(STAGE_FONT);
    FontMetrics titleMetrics = g.getFontMetrics();
    g.drawString(title, (getWidth() - titleMetrics.stringWidth(title)) / 2, getHeight() / 2 - 30);
    g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 24));
    FontMetrics detailMetrics = g.getFontMetrics();
    g.drawString(detail, (getWidth() - detailMetrics.stringWidth(detail)) / 2, getHeight() / 2 + 15);
  }

}
