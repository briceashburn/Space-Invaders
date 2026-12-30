/*
  Author: Brice Ashburn

  This class will display the settings panel and it's various settings.
*/

package SpaceAdventure3398;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;
import java.util.Hashtable;

public class Settings extends JPanel implements ActionListener, ItemListener
{
  private static final Color SLIDER_ACCENT = new Color(51, 150, 255);
  private static final Color SLIDER_TRACK = new Color(188, 208, 229);
  private static final Color SLIDER_LABEL = new Color(173, 222, 255);

  private BufferedImage background,panelTitle;
  private final ScreenManager manager;//screen manager
  private JButton back;//back button

  private JSlider diff; //difficulty setting
  private final JCheckBox fullscreen = new JCheckBox();
  private final JCheckBox soundEffects = new JCheckBox();
  private final JCheckBox music = new JCheckBox();
  private JSlider volume;


  public Settings(ScreenManager manager, GameSettings settings)
  {
    this.manager = manager;
    background = GameResources.image("stillBackground.png");
    panelTitle = GameResources.image("Settings_title.png");
    setLayout(new BorderLayout());

    fullscreen.setSelected(settings.fullScreen());
    soundEffects.setSelected(settings.soundEffects());
    music.setSelected(settings.music());
    setButton();
    setElements(settings);
  }

  //sets the back button
  private void setButton()
  {
    back = new GameButton("BACK TO MENU");
    back.addActionListener(this);
    JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEADING, 20, 20));
    topBar.setOpaque(false);
    topBar.add(back);
    add(topBar, BorderLayout.NORTH);
  }

  private void setElements(GameSettings settings)
  {
	  diff = new JSlider(JSlider.HORIZONTAL, 0, 20, settings.difficulty());
	  diff.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
    diff.setForeground(new Color(51, 150, 255));
    diff.setMajorTickSpacing(5);
    diff.setMinorTickSpacing(1);
    diff.setPaintLabels(true);
    diff.setPaintTicks(true);
    diff.setSnapToTicks(true);
    diff.setPaintTrack(true);
    diff.setAutoscrolls(true);
    diff.setOpaque(false);
    diff.setPreferredSize(new Dimension(200,50));
    diff.addChangeListener(event ->
    {
      if (!diff.getValueIsAdjusting())
      {
        persistSettings();
      }
    });

	  JLabel label;
	  Hashtable<Integer, JComponent> table = new Hashtable<Integer, JComponent>();
	  label = createSliderLabel("0");
    table.put(0, label);
	  label = createSliderLabel("5");
    table.put(5, label);
	  label = createSliderLabel("10");
    table.put(10, label);
	  label = createSliderLabel("15");
    table.put(15, label);
	  label = createSliderLabel("20");
    table.put(20, label);
	  diff.setLabelTable(table);
	  styleSlider(diff);

    fullscreen.setOpaque(false);
    fullscreen.addItemListener(this);
    soundEffects.setOpaque(false);
    soundEffects.addItemListener(this);
    music.setOpaque(false);
    music.addItemListener(this);
    volume = new JSlider(0, 100, settings.volume());
    volume.setForeground(new Color(51, 150, 255));
    volume.setMajorTickSpacing(25);
    volume.setPaintTicks(true);
    volume.setPaintLabels(true);
    volume.setOpaque(false);
    Hashtable<Integer, JComponent> volumeLabels = new Hashtable<>();
    for (int value = 0; value <= 100; value += 25)
    {
      volumeLabels.put(value, createSliderLabel(Integer.toString(value)));
    }
    volume.setLabelTable(volumeLabels);
    styleSlider(volume);
    volume.addChangeListener(event ->
    {
      if (!volume.getValueIsAdjusting())
      {
        persistSettings();
      }
    });

    JPanel controls = new JPanel(new GridBagLayout());
    controls.setOpaque(false);
    GridBagConstraints constraints = new GridBagConstraints();
    constraints.insets = new Insets(16, 12, 16, 12);
    constraints.anchor = GridBagConstraints.LINE_START;
    constraints.gridx = 0;
    constraints.gridy = 0;
    JLabel difficultyLabel = new JLabel("Difficulty:");
    difficultyLabel.setForeground(new Color(51, 150, 255));
    difficultyLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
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
    fullscreenLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
    controls.add(fullscreenLabel, constraints);
    constraints.gridx = 1;
    controls.add(fullscreen, constraints);
    addSettingRow(controls, constraints, 2, "Sound Effects:", soundEffects);
    addSettingRow(controls, constraints, 3, "Music:", music);
    constraints.gridy = 4;
    constraints.gridx = 0;
    constraints.fill = GridBagConstraints.NONE;
    constraints.weightx = 0;
    JLabel volumeLabel = createSettingLabel("Volume:");
    controls.add(volumeLabel, constraints);
    constraints.gridx = 1;
    constraints.fill = GridBagConstraints.HORIZONTAL;
    constraints.weightx = 1;
    controls.add(volume, constraints);
    add(controls, BorderLayout.CENTER);

  }

  private static void addSettingRow(JPanel panel, GridBagConstraints constraints,
      int row, String text, JComponent control)
  {
    constraints.gridy = row;
    constraints.gridx = 0;
    constraints.fill = GridBagConstraints.NONE;
    constraints.weightx = 0;
    panel.add(createSettingLabel(text), constraints);
    constraints.gridx = 1;
    panel.add(control, constraints);
  }

  private static JLabel createSettingLabel(String text)
  {
    JLabel label = new JLabel(text);
    label.setForeground(SLIDER_LABEL);
    label.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
    return label;
  }

  private static JLabel createSliderLabel(String text)
  {
    JLabel label = new JLabel(text);
    label.setForeground(SLIDER_LABEL);
    label.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
    return label;
  }

  private static void styleSlider(JSlider slider)
  {
    slider.setUI(new BasicSliderUI(slider)
    {
      @Override
      public void paintTrack(Graphics graphics)
      {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int centerY = trackRect.y + trackRect.height / 2;
        int trackX = trackRect.x;
        int trackWidth = Math.max(0, trackRect.width);
        g.setColor(SLIDER_TRACK);
        g.fillRoundRect(trackX, centerY - 3, trackWidth, 6, 6, 6);
        int valueWidth = Math.max(0, Math.min(trackWidth, xPositionForValue(slider.getValue()) - trackX));
        g.setColor(SLIDER_ACCENT);
        g.fillRoundRect(trackX, centerY - 3, valueWidth, 6, 6, 6);
        g.dispose();
      }

      @Override
      public void paintThumb(Graphics graphics)
      {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(SLIDER_ACCENT);
        g.fillOval(thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height);
        g.setColor(Color.WHITE);
        g.drawOval(thumbRect.x, thumbRect.y, thumbRect.width, thumbRect.height);
        g.dispose();
      }
    });
  }

  void setFullScreenSelected(boolean selected)
  {
    fullscreen.setSelected(selected);
  }

  private void persistSettings()
  {
    manager.updateGameSettings(new GameSettings(
        diff.getValue(),
        fullscreen.isSelected(),
        soundEffects.isSelected(),
        music.isSelected(),
        volume.getValue()));
  }

  public int getDifficulty()
  {
    return diff.getValue();
  }

  public void itemStateChanged(ItemEvent e)
  {
    if (e.getSource() == fullscreen) {
      boolean wantsFullScreen = (e.getStateChange() == ItemEvent.SELECTED);
      if (wantsFullScreen && !manager.isFullScreen())
        manager.makeFullScreen();
      else if (!wantsFullScreen && manager.isFullScreen())
        manager.stopFullScreen();
    }
    if (e.getSource() == fullscreen || e.getSource() == soundEffects || e.getSource() == music)
    {
      persistSettings();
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
