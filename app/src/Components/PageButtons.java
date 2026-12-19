import java.awt.*;
import javax.swing.*;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.awt.event.*;

public class PageButtons extends JPanel {
  private static JLabel[] pageButtons;
  private static PageButtons INSTANCE;

  // Singelton Instance methods:
  public static PageButtons MakeInstance() {
    return INSTANCE = new PageButtons();
  }
  
  public static void DeleteInstance() {
    INSTANCE = null;
  }
  
  public static PageButtons GetInstance() {
    return INSTANCE;
  }
  private PageButtons() {
    setLayout(new GridLayout(1,7,0,0));

    pageButtons = new JLabel[Pages.values().length];
    for (Pages page : Pages.values()) { 
      int ordinal = page.ordinal();
      // labelButtons[ordinal] = new JLabel(page.toString().replace('_',' '), SwingConstants.CENTER); // EN NAME
      pageButtons[ordinal] = new JLabel(PageName.GetName(page), SwingConstants.CENTER);         // DK NAME
      if (ordinal > 0)
        pageButtons[ordinal].setBorder(BorderFactory.createMatteBorder(0,1,0,0,Color.GRAY));
      pageButtons[ordinal].setPreferredSize(new Dimension(100,50));

      pageButtons[ordinal].addMouseListener(new ButtonListener(pageButtons[ordinal], (e) -> {PageSwitcher.switchPage(page);}));

      add(pageButtons[ordinal]);
    }
  }

  public static void RefreshText() {
    for (Pages page : Pages.values()) { 
      int ordinal = page.ordinal();
      pageButtons[ordinal].setText(PageName.GetName(page));
    }
    INSTANCE.revalidate();
    INSTANCE.repaint();
  }
}
