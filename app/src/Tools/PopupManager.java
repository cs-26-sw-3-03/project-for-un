import java.awt.*;
import javax.swing.*;
import java.util.Arrays;

public class PopupManager {
  private static boolean[] popupListActive = new boolean[Popups.values().length];

  public static boolean Show(Popups popup) {
    if (popupListActive[popup.ordinal()]) {
      System.out.println("FAILED ADDING POPUP: " + popup.toString());
      return false;
    }

    popupListActive[popup.ordinal()] = true;

    switch(popup)
    {
      case popup.SelectedProduct:
        Main.GetPopupPanel().add(new SelectedProductsPopup());
        break;
      default:
        System.out.println("Unknown Popup: " + popup.toString());
        return false;
    }

    Main.GetPopupPanel().setVisible(true);
    Main.GetPopupPanel().requestFocusInWindow();

    Main.ReloadWindow();

    return true;
  }


  public static boolean Hide(Popups popup) {
    if (!popupListActive[popup.ordinal()]) {
      System.out.println("POPUP ALREADY HIDDEN: " + popup.toString());
      return true;
    }

    // Remove from mainPanel.contextpanel.popupPanel
    
    Main.GetPopupPanel().removeAll();

    popupListActive[popup.ordinal()] = false;

    Main.GetPopupPanel().setVisible(false);
    Main.GetContextPanel().requestFocusInWindow();

    Main.ReloadWindow();
    return true;
  }

  public static boolean Visible(Popups popup) {
    return popupListActive[popup.ordinal()];
  }

  public static boolean Toggle(Popups popup) {
    return popupListActive[popup.ordinal()] ? Hide(popup) : Show(popup);
  }

  public static void RemoveAll() {
    Arrays.fill(popupListActive, false);
    Main.GetPopupPanel().removeAll();

    Main.GetPopupPanel().setVisible(false);
    Main.GetContextPanel().requestFocusInWindow();
  }
}
