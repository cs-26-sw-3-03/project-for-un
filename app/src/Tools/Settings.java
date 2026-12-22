import java.nio.file.*;
import java.util.HashMap;
import java.util.Dictionary;

public class Settings {
  private static HashMap<String, String> settings = new HashMap<>();

  // Current Settings:
  // THEME - standard 
  //    (future implementation)
  //
  // SELECTED_PRODUCTS_TOGGLE_MODE - toggle / hold, 
  //    whether to hold key down to show selected products popup, or toggle on/off after a keystroke
  //
  // Usage: Settings.GetSetting("SETTING_NAME");
  // 
  // Example:
  //    public static java.awt.Color GetColor(String color) {
  //      return java.awt.Color c = themes.get(Settings.GetSetting("THEME")).get(color);
  //    }


  public static String GetSetting(String key) {
    return settings.get(key);
  }

  public static void GetSettingsFromSettingsfile() {
    // Finds file with settings data
    String data = "";
    Path path = Path.of("resources/indstillinger.txt");
    if (!Files.exists(path)) return;
    try {
      // Reads file into string
      data = new String(Files.readString(path));
    } catch (java.io.IOException e) {
      ErrorManager.ShowError("indstillinger.txt kunne ikke findes");
      e.printStackTrace();
      return;
    }
    // Replace pretty formatting characters
    data = data.replace("\n", "");
    data = data.replace("\r", "");
    data = data.replace("\"", "");
    data = data.replace(" ", "");

    // Split data string by each setting (delimiter is a comma)
    // eg. SETTING1:value1,SETTING2:value2
    String[] dataPiece = data.split("[,]");
    for (String wholeSetting : dataPiece) {
      int i = 0;
      String settingName = "";

      // Loop over each setting (SETTING_NAME:value)
      for (String settingPart : wholeSetting.split("[:]")) {
        // Differentiate between the name of the setting and the value of the setting
        if (i++%2==0) {
          settingName = settingPart;
          continue;
        }
        // SettingPart here is the value of the setting
        settings.put(settingName, settingPart);
      }
    }
  }

  // overrides the value of a specific setting in the file
  public static void SaveSetting(String settingToChange, String value) {
    String settingBefore = settings.get(settingToChange);
    // If setting doesn't exist
    if (settingBefore == null)
      return;

    settings.put(settingToChange, value);

    // Gets setting file
    String data = "";
    Path path = Path.of("resources/indstillinger.txt");
    if (!Files.exists(path)) return;
    
    try {
      // Reads setting file into string 'data'
      data = new String(Files.readString(path));
    } catch (java.io.IOException e) {
      ErrorManager.ShowError("indstillinger.txt kunne ikke findes");
      e.printStackTrace();
      return;
    }

    // Replaces old value with new value (might need to add another check in the future for the right settingName)
    data = data.replace(settingBefore, value);

    // Writes new settings string back to file
    try {
      Files.write(path, data.getBytes());
    } catch (java.io.IOException e) {
      ErrorManager.ShowError("Kunne ikke gemme indstillinger");
      e.printStackTrace();
      return;
    }
  }
}
