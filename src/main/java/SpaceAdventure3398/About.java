/*
  Author: Brice Ashburn

  This class will display the about panel of the game. It will show details of the game such as who made it.
*/

package SpaceAdventure3398;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;

public class About extends JPanel implements ActionListener
{
  private final BufferedImage background;
  private final BufferedImage panelTitle;
  private final ScreenManager manager;
  private JButton back;//back button
  private final ImageIcon backPic;

  public About(ScreenManager manager)
  {
    this.manager = manager;
    backPic = GameResources.icon("Back.png");
    background = GameResources.image("stillBackground.png");
    panelTitle = GameResources.image("About_title.png");
    setLayout(new BorderLayout());
    setButton();
  }

  //makes the back button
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

  //makes the back button return to the menu
  @Override
  public void actionPerformed(ActionEvent e)
  {
    manager.showMenu();
  }

  @Override
  public void paintComponent(Graphics g)
  {
    super.paintComponent(g);
    int width = getWidth();
    int height = getHeight();
    g.drawImage(background, 0, 0, width, height, this);
    g.drawImage(panelTitle, (width - panelTitle.getWidth()) / 2, 10, this);
    int fontSize = Math.max(12, Math.min(30, Math.min(width / 30, height / 24)));
    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, fontSize));
    g.setColor(new Color(51, 150, 255));
    int lineHeight = g.getFontMetrics().getHeight() + 6;
    int y = Math.max(lineHeight * 2, height / 4);
    String[] lines = {
      "Purpose:",
      "This game is a class project for",
      "CS 3398 Software Engineering at",
      "Texas State University, Fall 2020.",
      "",
      "Authors:",
      "- Lucas Anesti",
      "- Brice Ashburn",
      "- Tanner Coker",
      "- Erik Cortez",
      "- Eric Figueroa"
    };
    for (String line : lines)
    {
      if (!line.isEmpty())
      {
        int x = Math.max(8, (width - g.getFontMetrics().stringWidth(line)) / 2);
        g.drawString(line, x, y);
      }
      y += lineHeight;
    }
  }
}
