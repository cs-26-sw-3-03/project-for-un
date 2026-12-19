import java.awt.event.*;
import javax.swing.*;
import java.awt.*;
import java.util.*;

public class KeyboardShortcuts {

  private static Set<Integer> pressedKeys = new HashSet<>();
  
  // Runs when application launches - adds a "keyEventDispatcher", basically begins monitoring the keystrokes.
  public static void Initialize() {
    KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(e -> {
      int keyCode = e.getKeyCode();

      if (e.getID() == KeyEvent.KEY_PRESSED) 
        if(pressedKeys.add(keyCode))
          KeyPressed(keyCode, e.getModifiersEx());
      
      if (e.getID() == KeyEvent.KEY_RELEASED) {
        pressedKeys.remove(keyCode);
        KeyRelease(keyCode, e.getModifiersEx());
      }
      
      return false;
    });
  }

  // When key is pressed down.
  private static boolean KeyPressed(int keyCode, int modifiers) {
    // Handle Keys
    switch (keyCode) {
      // Space keystroke
      case KeyEvent.VK_SPACE:
        // Returns false (nothing happened) if ctrl wasn't held down during keypress.
        if (modifiers != InputEvent.CTRL_DOWN_MASK)
          return false;

        // Looks at settings to see if the selected products popup should be toggled on or shown until the key is released
        if (Settings.GetSetting("SELECTED_PRODUCTS_TOGGLE_MODE").equals("toggle"))
          return PopupManager.Toggle(Popups.SelectedProduct);
        else 
          return PopupManager.Show(Popups.SelectedProduct);

      // Shortcuts to change theme (ctrl + 0-9)
      case KeyEvent.VK_1: case KeyEvent.VK_2: case KeyEvent.VK_3: case KeyEvent.VK_4: case KeyEvent.VK_5:
      case KeyEvent.VK_6: case KeyEvent.VK_7: case KeyEvent.VK_8: case KeyEvent.VK_9: case KeyEvent.VK_0:
        if (modifiers != InputEvent.CTRL_DOWN_MASK || Main.GetCurrentPage() != Pages.HOME_PAGE)
          return false;

        int filterIndex;
        //0 button maps to 10
        if(keyCode == KeyEvent.VK_0)
          filterIndex = 10;
        else
          //The constants have the same values as '0' - '9', so subtracting 48 returns the numeric value
          filterIndex = keyCode - 48;
        
        // - 1 to get real index starting at 0 instead of 1
        FilterPanel.GetInstance().SwitchPreset(filterIndex - 1);
        return true;
        
      // Shortcut for pressing "Gem"(Save) in the filter/preset panel 
      case KeyEvent.VK_S:
        if (modifiers != InputEvent.CTRL_DOWN_MASK || Main.GetCurrentPage() != Pages.HOME_PAGE || FilterBox.GetInstance() == null)
          return false;
        
        FilterBox.GetInstance().Save();
        return true;
    }
    return false;
  }

  // On key held being release
  private static boolean KeyRelease(int keyCode, int modifiers) {
    // Handle Keys
    switch (keyCode) {
      // Space button
      case KeyEvent.VK_SPACE:

        // if toggle mode is "hold" then hide popup 
        // (as "hold" means the menu is open when the key is being held down, and closes after release).
        if (!Settings.GetSetting("SELECTED_PRODUCTS_TOGGLE_MODE").equals("toggle"))
          return PopupManager.Hide(Popups.SelectedProduct);
        return true;
    }
    return false;
  }
}
