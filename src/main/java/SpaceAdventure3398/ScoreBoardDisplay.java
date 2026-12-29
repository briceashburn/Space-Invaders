/*
  Author: Brice Ashburn

  This class is intended to display the current contents of the scoreboard for the game
*/

package SpaceAdventure3398;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.imageio.ImageIO;

public class ScoreBoardDisplay extends JPanel implements ActionListener
{
  private static final Font SCORE_FONT = new Font("Courier", Font.BOLD, 30);
  private static final Color SCORE_COLOR = new Color(51, 150, 255);

  final Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
  final int width = screenSize.width;
  final int height = screenSize.height;
  private BufferedImage background, panelTitle;
  private JButton back;//back button to return to menu
  private final ScreenManager manager;//screen manager
  ImageIcon backPic;
  private Scoreboard scoreboard;
  private String[] scoreLines = new String[0];

  public ScoreBoardDisplay(ScreenManager manager)
  {
    this.manager = manager;
	  this.backPic = new ImageIcon(getClass().getResource("/images/Back.png"));

    //gets static background image
    try
    {
      background = ImageIO.read(getClass().getResource("/images/stillBackground.png"));
      panelTitle = ImageIO.read(getClass().getResource("/images/Score_Board_Panel.png"));
    }
    catch(Exception e)
    {
      System.out.println("background image not pulled");
    }
    this.setLayout(null);
    setButton();
  }

  //sets the backbutton to return to the menu
  private void setButton()
  {
    back = new JButton(backPic);
    back.setBounds(30,40,80,30);
    back.setOpaque(false);
    back.setContentAreaFilled(false);
    back.setBorder(BorderFactory.createEmptyBorder());
    back.addActionListener(this);
    this.add(back);
  }

  //makes the back button got back to the menu
  @Override
  public void actionPerformed(ActionEvent e)
  {
    manager.showMenu();
  }

  void setScoreboard(Scoreboard s)
  {
    scoreboard = s;
    updateScoreLines();
  }

  void refreshScores()
  {
    if (scoreboard != null) {
      scoreboard.readFile();
      updateScoreLines();
    }
  }

  private void updateScoreLines()
  {
    if (scoreboard != null) {
      scoreLines = scoreboard.getScores().lines().toArray(String[]::new);
      repaint();
    }
  }

  @Override
  public void paintComponent(Graphics g)
  {
    super.paintComponent(g);
    if (background != null) {
      g.drawImage(background,0,0,width,height,this);
    } else {
      g.setColor(Color.black);
      g.fillRect(0,0,width,height);
    }

    if (panelTitle != null) {
      g.drawImage(panelTitle,width/2-panelTitle.getWidth()/2,10,this);
    }

    if (scoreboard != null) {
      g.setFont(SCORE_FONT);
      g.setColor(SCORE_COLOR);
      int x = 460;
      int y = 200;
      int offset = 30;
      for (int lineNum = 0; lineNum < scoreLines.length; lineNum++) {
        g.drawString(scoreLines[lineNum], x, y + lineNum * offset);
      }
    }
  }

}
