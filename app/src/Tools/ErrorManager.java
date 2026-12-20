import javax.swing.JOptionPane;

public class ErrorManager {

  // Just opens a new tiny warning window (like the stanard windows one) with some text
  public static void ShowError(String s) {
    JOptionPane.showMessageDialog(null, s, "Error Window", JOptionPane.ERROR_MESSAGE);
  }
}
