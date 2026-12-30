/*
Author: Brice Ashburn

This is a class that displays that main menu for the game SpaceAdventure 3398
*/
package SpaceAdventure3398;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class MainMenu extends JPanel implements ActionListener
{
  private BufferedImage title, background;//title image and static background image
  private final ImageIcon play, score, settings, about, exit;//image icons for the buttons
  private JButton playButton, scoreButton, settingsButton, aboutButton, exitButton;//menu buttons that change screens
  //JButton[] buttons = {playButton,scoreButton,settingsButton,aboutButton,exitButton};
  private final ScreenManager manager;//this is who manages the the menu

  public MainMenu(ScreenManager manager)
  {
    this.manager = manager;

    title = GameResources.image("Title.png");
    background = GameResources.image("stillBackground.png");

    //assigns the pics for the buttons to use
    play = GameResources.icon("Play.png");
    score = GameResources.icon("Scoreboard.png");
    settings = GameResources.icon("Settings.png");
    about = GameResources.icon("About.png");
    exit = GameResources.icon("Exit.png");

    setLayout(new GridBagLayout());
    makeButtons();
  }

  //makes the buttons and sets them to be transparent except for the png on them.
  //also sets the bounds for the buttons.
  private void makeButtons()
  {
    playButton = new JButton(play);
    scoreButton = new JButton(score);
    settingsButton = new JButton(settings);
    aboutButton = new JButton(about);
    exitButton = new JButton(exit);
    JButton[] buttons = {playButton, scoreButton, settingsButton, aboutButton, exitButton};
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.gridx = 0;
    constraints.weightx = 1;
    constraints.insets = new Insets(5, 0, 5, 0);
    constraints.anchor = GridBagConstraints.CENTER;
    int row = 1;
    for (JButton button : buttons)
    {
      button.setOpaque(false);
      button.setContentAreaFilled(false);
      button.setBorder(BorderFactory.createEmptyBorder());
      button.addActionListener(this);
      constraints.gridy = row++;
      add(button, constraints);
    }
  }

  //action listener that changes which screen is being displayed upon the press of the
  //repective button except for the exit button which will close the game
  @Override
  public void actionPerformed(ActionEvent e)
  {
    if(e.getSource() == playButton)
    {
      manager.showPlay();
    }
    else if(e.getSource() == scoreButton)
    {
      manager.showScoreB();
    }
    else if(e.getSource() == settingsButton)
    {
      manager.showSettings();
    }
    else if(e.getSource() == aboutButton)
    {
      manager.showAbout();
    }
    else if(e.getSource() == exitButton)
    {
      System.exit(0);//quits the program
    }
  }

  //draws the main menu
  @Override
  public void paintComponent(Graphics g)
	{
		super.paintComponent(g);
    g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
    g.drawImage(title, (getWidth() - title.getWidth()) / 2, 10, this);

	}
}
