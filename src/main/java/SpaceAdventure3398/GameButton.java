package SpaceAdventure3398;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;
import javax.swing.BorderFactory;

final class GameButton extends JButton
{
  private static final Color BUTTON_COLOR = new Color(11, 31, 58);
  private static final Color HOVER_COLOR = new Color(20, 54, 91);
  private static final Color PRESSED_COLOR = new Color(7, 22, 42);
  private static final Color ACCENT_COLOR = new Color(51, 150, 255);

  GameButton(String text)
  {
    super(text);
    setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
    setForeground(new Color(232, 244, 255));
    setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));
    setContentAreaFilled(false);
    setBorderPainted(false);
    setFocusPainted(false);
    setOpaque(false);
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    getModel().addChangeListener(event -> repaint());
  }

  @Override
  protected void paintComponent(Graphics graphics)
  {
    Graphics2D g = (Graphics2D) graphics.create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    Color fill = getModel().isPressed() ? PRESSED_COLOR
        : getModel().isRollover() ? HOVER_COLOR : BUTTON_COLOR;
    g.setColor(fill);
    g.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
    g.setColor(ACCENT_COLOR);
    g.setStroke(new BasicStroke(getModel().isRollover() ? 2f : 1f));
    g.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
    g.dispose();
    super.paintComponent(graphics);
  }
}
