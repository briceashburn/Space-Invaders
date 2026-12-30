/*
  Author: Brice Ashburn

  This class will manage which screen is currently being displayed for the game.
*/

package SpaceAdventure3398;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.*;

public class ScreenManager
{
  private final GamePreferences preferences = new GamePreferences();
  private GameSettings gameSettings = preferences.load();
  private final GameAudio audio = new GameAudio();
  final JFrame frame = new JFrame();
  final JPanel container = new JPanel();
  final MainMenu menu = new MainMenu(this);
  final ScoreBoardDisplay sDisp = new ScoreBoardDisplay(this);
  final Settings setDisp = new Settings(this, gameSettings);
  final PlayRunner pRun = new PlayRunner(this);
  final About abDisp = new About(this);
  final CardLayout cl = new CardLayout();
  private boolean isFullScreen = false;


  public ScreenManager()
	{
    audio.configure(gameSettings.soundEffects(), gameSettings.music(), gameSettings.volume());
		runPanels();
    audio.startMusic();
	}

  //this adds the various panels to the screen manager so that it can switch between them easily.
  //it also sets the frame for the game.
	private void runPanels()
	{
    container.setLayout(cl);
    container.add(menu, "1");
    container.add(pRun, "2");
    container.add(sDisp, "3");
	  sDisp.setScoreboard(new Scoreboard() );
    container.add(setDisp, "4");
    container.add(abDisp, "5");
    cl.show(container, "1");

		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    frame.setIconImage(GameResources.image("GameIcon.png"));
    frame.addWindowListener(new WindowAdapter()
    {
      @Override
      public void windowClosing(WindowEvent e)
      {
        audio.close();
      }
    });
    frame.add(container);
		frame.pack();
    frame.getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
        .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "exit-full-screen");
    frame.getRootPane().getActionMap().put("exit-full-screen", new AbstractAction()
    {
      @Override
      public void actionPerformed(ActionEvent e)
      {
        if (isFullScreen) {
          stopFullScreen();
        }
      }
    });
    if (gameSettings.fullScreen())
    {
      makeFullScreen();
    }
    else
    {
      frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
      frame.setVisible(true);
    }
	}

  public int accessDifficultySetting()
  {
    return setDisp.getDifficulty();
  }

  void updateGameSettings(GameSettings settings)
  {
    gameSettings = settings;
    preferences.save(settings);
    audio.configure(settings.soundEffects(), settings.music(), settings.volume());
  }

  GameAudio audio()
  {
    return audio;
  }

  //switches to the main menu screen
  public void showMenu()
  {
    pRun.stopPlay();
    cl.show(container, "1");
    audio.startMusic();
  }

  //swtiches to the gameplay panel
  public void showPlay()
  {
    cl.show(container, "2");
    pRun.startPlay();
  }

  //switches to the scoreboard
  public void showScoreB()
  {
    sDisp.refreshScores();
    cl.show(container, "3");
  }

  //switches to the settings panel
  public void showSettings()
  {
    cl.show(container, "4");
  }

  //switches to the about panel
  public void showAbout()
  {
    cl.show(container, "5");
  }

  //makes the game frame full screen
  public void makeFullScreen()
  {
    if (isFullScreen)
    {
      return;
    }
    GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
    frame.setVisible(false);
    frame.dispose();
    frame.setUndecorated(true);
    frame.setExtendedState(JFrame.NORMAL);
    frame.setBounds(gd.getDefaultConfiguration().getBounds());
    frame.setVisible(true);
    isFullScreen = true;
    setDisp.setFullScreenSelected(true);
    frame.validate();
    frame.repaint();
  }

  //makes the game frame go to a windowed view
  public void stopFullScreen()
  {
    if (!isFullScreen)
    {
      return;
    }
    frame.setVisible(false);
    frame.dispose();
    frame.setUndecorated(false);
    frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
    frame.setVisible(true);
    isFullScreen = false;
    setDisp.setFullScreenSelected(false);
  }

  public boolean isFullScreen()
  {
    return isFullScreen;
  }

}
