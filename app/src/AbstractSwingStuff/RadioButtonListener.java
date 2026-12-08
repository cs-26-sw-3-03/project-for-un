import java.awt.event.*;
import javax.swing.*;
import java.util.HashMap;

public class RadioButtonListener implements MouseListener {
  private static HashMap<String, java.awt.Color> themeColors = CustomTheme.getTheme();
  private JComponent parent;
  private String colorSet;
  private ToggleFunction OnToggle;
  private RadioButtonSet buttonSet;
  
  private boolean mouseOver = false;
  private boolean mouseDown = false;

  public interface ToggleFunction {
    void run(boolean active);
  }

  public RadioButtonListener(JComponent parent, RadioButtonSet buttonSet, ToggleFunction OnToggle) {
    this(parent, buttonSet, "primær", OnToggle);
  }
  
  public RadioButtonListener(JComponent parent, RadioButtonSet buttonSet, String colorSet, ToggleFunction OnToggle) {
    this.parent = parent;
    this.buttonSet = buttonSet;
    buttonSet.add(this);
    this.colorSet = colorSet;
    this.OnToggle = OnToggle;
    parent.setOpaque(true);
    parent.setBackground(themeColors.get(colorSet + (buttonSet.GetSelected() == this ? "_skifteknap_aktiv_standard" : "_skifteknap_inaktiv_standard")));
  }


  public void mouseEntered(MouseEvent e) {
    parent.setBackground(themeColors.get(colorSet + (buttonSet.GetSelected() == this ? "_skifteknap_aktiv_fremhævet" : "_skifteknap_inaktiv_fremhævet")));
    mouseOver = true;
  }

  public void mouseExited(MouseEvent e) {
    parent.setBackground(themeColors.get(colorSet + (buttonSet.GetSelected() == this ? "_skifteknap_aktiv_standard" : "_skifteknap_inaktiv_standard")));
    mouseOver = false;
  }

  public void mousePressed(MouseEvent e) {
    parent.setBackground(themeColors.get(colorSet + (buttonSet.GetSelected() == this ? "_skifteknap_aktiv_tryk" : "_skifteknap_inaktiv_tryk")));
    mouseDown = true;
  }

  public void mouseReleased(MouseEvent e) {
    parent.setBackground(themeColors.get(colorSet + (buttonSet.GetSelected() == this ? "_skifteknap_aktiv_standard" : "_skifteknap_inaktiv_standard")));
    mouseDown = false;
  }

  public void mouseClicked(MouseEvent e) {
    buttonSet.Toggle(this);
  }
  
  public void Toggle(boolean active) {
    OnToggle.run(active);
    parent.repaint();
    
    if(mouseOver)
        if(mouseDown)
            mousePressed(null);
        else
            mouseEntered(null);
    else
        mouseExited(null);
    
  }
}
