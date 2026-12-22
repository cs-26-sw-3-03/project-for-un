import java.awt.*;
import javax.swing.*;
import java.util.Arrays;

public class PopupManager {
  private static boolean[] popupListActive = new boolean[Popups.values().length];

  // Returns true if succeeded and false if not
  public static boolean Show(Popups popup) {
    if (popupListActive[popup.ordinal()]) {
      System.out.println("FAILED ADDING POPUP: " + popup.toString());
      return false;
    }

    popupListActive[popup.ordinal()] = true;

    // switch on all types of popups
    switch(popup) {
      case popup.SelectedProduct:
        //adds SelectedProductsPopup to the popupPanel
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


  // Remove the popup from popupPanel and make contextPanel focus again
  public static boolean Hide(Popups popup) {
    if (!popupListActive[popup.ordinal()]) {
      System.out.println("POPUP ALREADY HIDDEN: " + popup.toString());
      return true;
    }

    Main.GetPopupPanel().removeAll();

    popupListActive[popup.ordinal()] = false;

    Main.GetPopupPanel().setVisible(false);
    Main.GetContextPanel().requestFocusInWindow();

    Main.ReloadWindow();
    return true;
  }

  // Returns true if popup is active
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
