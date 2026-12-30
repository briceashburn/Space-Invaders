/*
  Author: Brice Ashburn

  This class will display the settings panel and it's various settings.
*/

package SpaceAdventure3398;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import java.util.Hashtable;

public class Settings extends JPanel implements ActionListener, ItemListener
{
  private BufferedImage background,panelTitle;
  private final ScreenManager manager;//screen manager
  private JButton back;//back button
  private final ImageIcon backPic;

  private JSlider diff; //difficulty setting
  private final JCheckBox fullscreen = new JCheckBox();


  public Settings(ScreenManager manager)
  {
    this.manager = manager;
    backPic = GameResources.icon("Back.png");
    background = GameResources.image("stillBackground.png");
    panelTitle = GameResources.image("Settings_title.png");
    setLayout(new BorderLayout());

    setButton();
    setElements();
  }

  //sets the back button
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

  private void setElements()
  {
	  diff = new JSlider(JSlider.HORIZONTAL, 0, 20, 10);
	  diff.setFont(new Font( "Courier", Font.BOLD, 15 ));
    diff.setMajorTickSpacing(5);
    diff.setMinorTickSpacing(1);
    diff.setPaintLabels(true);
    diff.setPaintTicks(true);
    diff.setSnapToTicks(true);
    diff.setPaintTrack(true);
    diff.setAutoscrolls(true);
    diff.setOpaque(false);
    diff.setPreferredSize(new Dimension(200,50));

	  JLabel label;
	  Hashtable<Integer, JComponent> table = new Hashtable<Integer, JComponent>();
	  label = new JLabel("0");
	  label.setForeground( new Color(51, 150, 255) );
    table.put(0, label);
	  label = new JLabel("5");
	  label.setForeground( new Color(51, 150, 255) );
    table.put(5, label);
	  label = new JLabel("10");
	  label.setForeground( new Color(51, 150, 255) );
    table.put(10, label);
	  label = new JLabel("15");
	  label.setForeground( new Color(51, 150, 255) );
    table.put(15, label);
	  label = new JLabel("20");
	  label.setForeground( new Color(51, 150, 255) );
    table.put(20, label);
	  diff.setLabelTable(table);

    fullscreen.setSelected(true); // game launches in fullscreen by default
    fullscreen.setOpaque(false);
    fullscreen.addItemListener(this);

    JPanel controls = new JPanel(new GridBagLayout());
    controls.setOpaque(false);
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.insets = new Insets(16, 12, 16, 12);
    constraints.anchor = GridBagConstraints.LINE_START;
    constraints.gridx = 0;
    constraints.gridy = 0;
    JLabel difficultyLabel = new JLabel("Difficulty:");
    difficultyLabel.setForeground(new Color(51, 150, 255));
    difficultyLabel.setFont(new Font("Courier", Font.BOLD, 30));
    controls.add(difficultyLabel, constraints);
    constraints.gridx = 1;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1;
    controls.add(diff, constraints);
    constraints.gridx = 0;
    constraints.gridy = 1;
    constraints.fill = GridBagConstraints.NONE;
    constraints.weightx = 0;
    JLabel fullscreenLabel = new JLabel("Full Screen:");
    fullscreenLabel.setForeground(new Color(51, 150, 255));
    fullscreenLabel.setFont(new Font("Courier", Font.BOLD, 30));
    controls.add(fullscreenLabel, constraints);
    constraints.gridx = 1;
    controls.add(fullscreen, constraints);
    add(controls, BorderLayout.CENTER);

  }

  void setFullScreenSelected(boolean selected)
  {
    fullscreen.setSelected(selected);
  }

  public int getDifficulty()
  {
    return diff.getValue();
  }

  public void itemStateChanged(ItemEvent e)
  {
    if(e.getSource() == fullscreen) {
      boolean wantsFullScreen = (e.getStateChange() == ItemEvent.SELECTED);
      if (wantsFullScreen && !manager.isFullScreen())
        manager.makeFullScreen();
      else if (!wantsFullScreen && manager.isFullScreen())
        manager.stopFullScreen();
    }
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
    g.drawImage(background, 0, 0, getWidth(), getHeight(), this);
    g.drawImage(panelTitle, (getWidth() - panelTitle.getWidth()) / 2, 10, this);
  }
}
