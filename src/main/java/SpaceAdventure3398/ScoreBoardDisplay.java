/*
  Author: Brice Ashburn

  This class is intended to display the current contents of the scoreboard for the game
*/

package SpaceAdventure3398;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class ScoreBoardDisplay extends JPanel implements ActionListener
{
  private static final Font SCORE_FONT = new Font("Courier", Font.BOLD, 30);
  private static final Color SCORE_COLOR = new Color(51, 150, 255);

  private final BufferedImage background;
  private final BufferedImage panelTitle;
  private JButton back;//back button to return to menu
  private final ScreenManager manager;//screen manager
  private final ImageIcon backPic;
  private Scoreboard scoreboard;

  public ScoreBoardDisplay(ScreenManager manager)
  {
    this.manager = manager;
    backPic = GameResources.icon("Back.png");
    background = GameResources.image("stillBackground.png");
    panelTitle = GameResources.image("Score_Board_Panel.png");
    setLayout(new BorderLayout());
    setButton();
  }

  //sets the backbutton to return to the menu
  private void setButton()
  {
    back = new JButton(backPic);
    back.setOpaque(false);
    back.setContentAreaFilled(false);
    back.setBorder(BorderFactory.createEmptyBorder());
    back.addActionListener(this);
    JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEADING, 20, 20));
    topBar.setOpaque(false);
    topBar.add(back);
    add(topBar, BorderLayout.NORTH);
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
      repaint();
    }
  }

  @Override
  public void paintComponent(Graphics g)
  {
    super.paintComponent(g);
    int width = getWidth();
    int height = getHeight();
    g.drawImage(background, 0, 0, width, height, this);
    g.drawImage(panelTitle, (width - panelTitle.getWidth()) / 2, 10, this);
    if (scoreboard != null) {
      int fontSize = Math.max(12, Math.min(SCORE_FONT.getSize(), Math.min(width / 35, height / 20)));
      g.setFont(SCORE_FONT.deriveFont((float) fontSize));
      g.setColor(SCORE_COLOR);
      FontMetrics metrics = g.getFontMetrics();
      int lineHeight = metrics.getHeight() + 4;
      int rowCount = 12;
      int y = Math.max(lineHeight, (height - rowCount * lineHeight) / 2 + metrics.getAscent());
      drawCentered(g, "Score              Name", width / 2, y);
      y += lineHeight;
      drawCentered(g, "------------------------------", width / 2, y);
      y += lineHeight;
      for (int row = 0; row < 10; row++) {
        String prefix = scoreboard.getScoreAt(row) + "     ";
        int maxNameWidth = Math.max(0, width - 32 - metrics.stringWidth(prefix));
        String name = fitName(scoreboard.getNameAt(row), metrics, maxNameWidth);
        drawCentered(g, prefix + name, width / 2, y);
        y += lineHeight;
      }
    }
  }

  private static void drawCentered(Graphics g, String text, int centerX, int baseline)
  {
    g.drawString(text, centerX - g.getFontMetrics().stringWidth(text) / 2, baseline);
  }

  private static String fitName(String name, FontMetrics metrics, int maxWidth)
  {
    String fitted = name;
    while (!fitted.isEmpty() && metrics.stringWidth(fitted + "...") > maxWidth)
    {
      fitted = fitted.substring(0, fitted.length() - 1);
    }
    return fitted.equals(name) ? fitted : fitted.isEmpty() ? "" : fitted + "...";
  }

}
