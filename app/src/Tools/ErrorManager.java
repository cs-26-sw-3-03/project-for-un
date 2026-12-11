import javax.swing.JOptionPane;

public class ErrorManager {

  public static void ShowError(String s) {
    JOptionPane.showMessageDialog(null, s, "Error Window", JOptionPane.ERROR_MESSAGE);
  }
}
