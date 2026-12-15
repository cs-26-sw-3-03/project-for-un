import java.awt.*;
import javax.swing.*;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.awt.event.*;

public class PageButtons extends JPanel {
  public PageButtons() {
    setLayout(new GridLayout(1,7,0,0));

    JLabel[] labelButtons = new JLabel[Pages.values().length];
    for (Pages page : Pages.values()) { 
      int ordinal = page.ordinal();
      // labelButtons[ordinal] = new JLabel(page.toString().replace('_',' '), SwingConstants.CENTER); // EN NAME
      labelButtons[ordinal] = new JLabel(PageName.GetDkName(page), SwingConstants.CENTER);         // DK NAME
      if (ordinal > 0)
        labelButtons[ordinal].setBorder(BorderFactory.createMatteBorder(0,1,0,0,Color.GRAY));
      labelButtons[ordinal].setPreferredSize(new Dimension(100,50));

      labelButtons[ordinal].addMouseListener(new ButtonListener(labelButtons[ordinal], (e) -> {PageSwitcher.switchPage(page);}));

      add(labelButtons[ordinal]);
    }
  }
}
