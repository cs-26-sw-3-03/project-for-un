import java.awt.Color;
import java.util.Dictionary;
import java.nio.file.*;
import java.util.HashMap;

public class CustomTheme {
  public static HashMap<String, HashMap<String, java.awt.Color>> themes = new HashMap<>();
  // Usage: 
  // Color primary = CustomTheme.GetColor("primær_baggrund");
  // - Se alle farver på app/settings/Temaer.json
  //
  // Example: 
  // public class foo extends JPanel {
  //
  //   public foo() {
  //     setBackground(CustomTheme.GetColor("primær_baggrund"));
  //
  //     JLabel labelButton = new JLabel("Press me!");
  //     labelButton.setBackground(CustomTheme.GetColor("normal_knap_standard"));
  //
  //     add(labelButton);
  //   }
  // }
  //
  
  // Returns the color from the current preset
  public static java.awt.Color GetColor(String color) {
    java.awt.Color c = themes.get(Settings.GetSetting("THEME")).get(color);
    if (c != null) return c;
    System.out.println("Cannot get color " + color + " from theme " + Settings.GetSetting("THEME"));
    return null;
  }

  // Reads the file in resourcees/Temaer.txt which is a custom json-inspired format that is easy to parse
  public static void ReadThemesFromThemefile() {
    // First tries to get file
    String data = "";
    Path path = Path.of("resources/Temaer.txt");
    if (!Files.exists(path)) return;

    try {
      // try to read the file and write the file into the string 'data'
      data = new String(Files.readString(path));
    } catch (java.io.IOException e) {
      ErrorManager.ShowError("Temaer.txt kunne ikke findes");
      e.printStackTrace();
      return;
    }

    // remove "pretty-fying" characters
    data = data.replace(" ", "");
    data = data.replace("\n", "");
    data = data.replace("\r", "");
    data = data.replace(":", "");
    data = data.replace(",", "");
    data = data.replace("\"\"", "\"");

    // Splits into seperate themes
    String[] dataPiece = data.split("[{//}]");
    int i = 0;
    String themeName = "";
    // Loops over each theme
    for (String wholeThemeString: dataPiece) {
      // Differentiate between themeName and themeMap
      // Basically just switching between reading themeName and themeMap between each iteration
      if (i++%2==0) {
        themeName = wholeThemeString.replace("\"","");
        continue;
      }
      HashMap<String, java.awt.Color> colorMap = new HashMap<>();

      // Remove unnecessary " 's which is "clamping" around the entire datapiece 
      wholeThemeString = wholeThemeString.substring(1, wholeThemeString.length()-1);
      String[] themePieces = wholeThemeString.split("[\"]");

      int j = 0;
      String colorName = "";
      for (String colorPiece: themePieces) {
        // Differentiate between colorName and colorValue, same principle as last modulo operation
        if (j++%2==0) {
          colorName = colorPiece;
          continue;
        }
        // colorPiece here is color value, decoding from hex to java.awt.Color
        colorMap.put(colorName, Color.decode(colorPiece));
      }

      // put themeNames with their respective colormap into the themes hashMap
      themes.put(themeName, colorMap);
    }
  }
}

