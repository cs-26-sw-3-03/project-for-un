import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.*;
import java.util.*;
import java.math.BigDecimal;


public class InformationPage extends JPanel {
  private static InformationPage INSTANCE;

  // Singelton Instance methods:
  public static InformationPage MakeInstance() {
    return INSTANCE = new InformationPage();
  }
  
  public static void DeleteInstance() {
    INSTANCE = null;
  }
  
  public static InformationPage GetInstance() {
    return INSTANCE;
  }

  private InformationPage() {
    setLayout(new BorderLayout());
    setBackground(CustomTheme.GetColor("primær_baggrund"));
    
    // Main panel where information is, hardcoded margin of 60 pixels around the panel.
    JPanel mainPanel = new JPanel(new GridLayout(4,2,6,6));
    mainPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));
    mainPanel.setBorder(new EmptyBorder(60,60,60,60));
    

    // Panel with button count
    JPanel buttonsPanel = new JPanel(new GridLayout(2, 1, 10, 10));
    buttonsPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    String[] buttonsCountLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUTTONSCOUNT_LABEL);
    JLabel buttonsName = standardName();
    buttonsName.setText(buttonsCountLabelText[0]);

    JLabel buttonsLabel = standardLabel();


    // Panel with labels count
    JPanel labelsPanel = new JPanel(new GridLayout(2, 1, 10, 10));
    labelsPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    String[] labelsCountLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_LABELSCOUNT_LABEL);
    JLabel labelsName = standardName();
    labelsName.setText(labelsCountLabelText[0]);

    JLabel labelsLabel = standardLabel();


    // Panel with Buy Stock
    JPanel buyStockPanel = new JPanel(new GridLayout(2, 2, 10, 10));
    buyStockPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    String[] buyEuLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUY_EU_LABEL);
    String[] buyDkLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUY_DK_LABEL);
    JLabel buyEuStockName = standardName();
    JLabel buyDkStockName = standardName();
    buyEuStockName.setText(buyEuLabelText[0]);
    buyDkStockName.setText(buyDkLabelText[0]);

    JLabel buyEuStockLabel = standardLabel();
    JLabel buyDkStockLabel = standardLabel();


    // Panel with Sell Stock
    JPanel sellStockPanel = new JPanel(new GridLayout(2, 2, 10, 10));
    sellStockPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    String[] sellDkLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_SELL_DK_LABEL);
    String[] sellEuLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_SELL_EU_LABEL);
    JLabel sellEuStockName = standardName();
    JLabel sellDkStockName = standardName();
    sellEuStockName.setText(sellEuLabelText[0]);
    sellDkStockName.setText(sellDkLabelText[0]);

    JLabel sellEuStockLabel = standardLabel();
    JLabel sellDkStockLabel = standardLabel();


    // Get and calculate inventory values from db:
    // Button count, label count, buy+sell prices in dkk+eur

    // Starts with product count from db.
    int productCount = 0;
    try {
      productCount = ProductQuerier.CountProducts();
    } catch (java.sql.SQLException sqlE) {
      sqlE.printStackTrace(System.out);
    }

    int buttonsCount = 0;
    int labelsCount = 0;
    BigDecimal inventoryBuyPriceDk  = new BigDecimal(0);
    BigDecimal inventoryBuyPriceEu  = new BigDecimal(0);
    BigDecimal inventorySellPriceDk = new BigDecimal(0);
    BigDecimal inventorySellPriceEu = new BigDecimal(0);

    // QueryConfig for which attributes wanted from db
    QueryConfig qc = new QueryConfig(0, productCount);
    qc.ShowCollection(
        new ArrayList<Attribute>(Arrays.asList(
            Attribute.COUNT, 
            Attribute.BUTTON_COST, 
            Attribute.LABEL_COST,
            Attribute.BUY_PRICE_DKK,
            Attribute.SELL_PRICE_DKK,
            Attribute.BUY_PRICE_EUR,
            Attribute.SELL_PRICE_EUR
        )));
    try {
      // Get all products from db with specified attributees.
      Product[] products = ProductQuerier.GetProducts(qc);
      for (Product p : products) {
        int count   = p.GetInt(Attribute.COUNT);
        int buttons = p.GetInt(Attribute.BUTTON_COST);
        int labels  = p.GetInt(Attribute.LABEL_COST);
        BigDecimal sellEu  = p.GetDecimal(Attribute.SELL_PRICE_EUR);
        BigDecimal sellDk  = p.GetDecimal(Attribute.SELL_PRICE_DKK);
        BigDecimal buyEu   = p.GetDecimal(Attribute.BUY_PRICE_EUR);
        BigDecimal buyDk   = p.GetDecimal(Attribute.BUY_PRICE_DKK);

        // Calculates counts+costs with count of said product multiplied with its' values.
        buttonsCount          += count * buttons;
        labelsCount           += count * labels;
        inventoryBuyPriceDk   = inventoryBuyPriceDk .add(buyDk.multiply(BigDecimal.valueOf(count)));
        inventoryBuyPriceEu   = inventoryBuyPriceEu .add(buyEu.multiply(BigDecimal.valueOf(count)));
        inventorySellPriceDk  = inventorySellPriceDk.add(sellDk.multiply(BigDecimal.valueOf(count)));
        inventorySellPriceEu  = inventorySellPriceEu.add(sellEu.multiply(BigDecimal.valueOf(count)));
      }
    } catch (java.sql.SQLException sqlE) {
      // Error handling - defaults all values to 0 and marks panels with red background.
      ErrorManager.ShowError(sqlE.getMessage());
      buttonsCount = 0;
      labelsCount = 0;
      inventoryBuyPriceDk = new BigDecimal(0);
      inventoryBuyPriceEu = new BigDecimal(0);
      inventorySellPriceDk = new BigDecimal(0);
      inventorySellPriceEu = new BigDecimal(0);
      buttonsPanel.setBackground(Color.RED);
      labelsPanel.setBackground(Color.RED);
      buyStockPanel.setBackground(Color.RED);
      sellStockPanel.setBackground(Color.RED);
      sqlE.printStackTrace(System.out);
    }
    // Puts values into the labels
    String[] buttonsLabelFailText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUTTONSCOUNT_FAIL);
    String[] labelsLabelFailText  = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_LABELSCOUNT_FAIL);
    String[] buyEuLabelFailText   = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUY_EU_FAIL);
    String[] buyDkLabelFailText   = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUY_DK_FAIL);
    String[] sellDkLabelFailText  = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_SELL_DK_FAIL);
    String[] sellEuLabelFailText  = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_SELL_EU_FAIL);
    buttonsLabel.setText(buttonsCount == 0 
        ? buttonsLabelFailText[0] : String.valueOf(buttonsCount));

    labelsLabel.setText(labelsCount == 0 
        ? labelsLabelFailText[0] : String.valueOf(labelsCount));

    buyEuStockLabel.setText(inventoryBuyPriceEu.compareTo(new BigDecimal(0)) == 0
        ? buyEuLabelFailText[0] : inventoryBuyPriceEu.toPlainString());

    buyDkStockLabel.setText(inventoryBuyPriceDk.compareTo(new BigDecimal(0)) == 0
        ? buyDkLabelFailText[0] : inventoryBuyPriceDk.toPlainString());

    sellEuStockLabel.setText(inventorySellPriceEu.compareTo(new BigDecimal(0)) == 0
        ? sellEuLabelFailText[0] : inventorySellPriceEu.toPlainString());

    sellDkStockLabel.setText(inventorySellPriceDk.compareTo(new BigDecimal(0)) == 0
        ? sellDkLabelFailText[0] : inventorySellPriceDk.toPlainString());

    buttonsPanel.add(buttonsName);
    buttonsPanel.add(buttonsLabel);

    labelsPanel.add(labelsName);
    labelsPanel.add(labelsLabel);

    buyStockPanel.add(buyEuStockName);
    buyStockPanel.add(buyDkStockName);
    buyStockPanel.add(buyEuStockLabel);
    buyStockPanel.add(buyDkStockLabel);

    sellStockPanel.add(sellEuStockName);
    sellStockPanel.add(sellDkStockName);
    sellStockPanel.add(sellEuStockLabel);
    sellStockPanel.add(sellDkStockLabel);

    mainPanel.add(buyStockPanel);
    mainPanel.add(sellStockPanel);
    mainPanel.add(buttonsPanel);
    mainPanel.add(labelsPanel);

    // Setting for marked products list popup opening mode
    JPanel toggleModesPanel = new JPanel(new GridLayout(2, 1, 10, 10));
    toggleModesPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    String[] selectedProductsPopupName = TranslateModule.GetTranslatedString(TranslateModule.Text.SETTING_SELECTED_PRODUCT_SETTING_LABELNAME);
    JLabel toggleModesName = standardName();
    toggleModesName.setText(selectedProductsPopupName[0]);

    // JComboBox (dropdown box) with initial selected value from setting (Settings.GetSetting("SELECTED_PRODUCTS_TOGGLE_MODE"))
    // With actionlistener for overwriting with other option.
    String[] toggleOptionsName = TranslateModule.GetTranslatedString(TranslateModule.Text.SETTING_SELECTED_PRODUCT_OPENING_TYPES);
    JComboBox toggleModesDropdown = new JComboBox(toggleOptionsName);
    toggleModesDropdown.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    toggleModesDropdown.setSelectedItem(Settings.GetSetting("SELECTED_PRODUCTS_TOGGLE_MODE"));
    toggleModesDropdown.addActionListener(e -> {
      String selectedItem = (String)((JComboBox)e.getSource()).getSelectedItem();
      Settings.SaveSetting("SELECTED_PRODUCTS_TOGGLE_MODE", selectedItem);
      Main.ReloadWindow();
    });

    toggleModesPanel.add(toggleModesName);
    toggleModesPanel.add(toggleModesDropdown);

    mainPanel.add(toggleModesPanel);

    // Setting for language options
    JPanel languagePanel = new JPanel(new GridLayout(2, 1, 10, 10));
    languagePanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    String[] langugagePanelText = TranslateModule.GetTranslatedString(TranslateModule.Text.SETTING_LANGUAGE_LABELNAME);
    JLabel languageName = standardName();
    languageName.setText(langugagePanelText[0]);

    // JComboBox dropdown with language options (saved in settings file)
    String[] languageOptions = TranslateModule.GetTranslatedString(TranslateModule.Text.SETTING_LANGUAGE_OPTIONS);
    JComboBox languageOptionsDropdown = new JComboBox(languageOptions);
    languageOptionsDropdown.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    languageOptionsDropdown.setSelectedItem(Settings.GetSetting("LANGUAGE"));
    languageOptionsDropdown.addActionListener(e -> {
      String selectedItem = (String)((JComboBox)e.getSource()).getSelectedItem();
      Settings.SaveSetting("LANGUAGE", selectedItem);
      TranslateModule.SetLanguage(TranslateModule.Language.valueOf(selectedItem));
      PageButtons.RefreshText();
      PageSwitcher.switchPage(Pages.INFORMATION);
      Main.ReloadWindow();
    });

    languagePanel.add(languageName);
    languagePanel.add(languageOptionsDropdown);

    mainPanel.add(languagePanel);

    add(mainPanel);
  }

  private JLabel standardName() {
    JLabel someName= new JLabel();
    someName.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    someName.setBackground(CustomTheme.GetColor("accent_farve"));
    someName.setOpaque(true);
    someName.setFont(new Font("Times New Roman", Font.PLAIN, 24));
    return someName;
  }
  
  private JLabel standardLabel() {
    JLabel someLabel= new JLabel();
    someLabel.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    someLabel.setOpaque(true);
    return someLabel;
  }
}
