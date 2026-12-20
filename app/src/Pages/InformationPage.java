import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.GridBagLayout;
import java.awt.GridBagConstraints;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.*;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.lang.Throwable;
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
    

    // Panel with Buy Stock
    JPanel buyStockPanel = new JPanel(new GridLayout(2, 2, 10, 10));
    buyStockPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    // Panel with Sell Stock
    JPanel sellStockPanel = new JPanel(new GridLayout(2, 2, 10, 10));
    sellStockPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    // Panel with button count
    JPanel buttonsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
    buttonsPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    // Panel with labels count
    JPanel labelsPanel = new JPanel(new GridLayout(2, 2, 10, 10));
    labelsPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));


    // Get and calculate inventory values from db:
    // buy+sell prices in dkk+eur
    BigDecimal inventoryBuyPriceDk  = new BigDecimal(0);
    BigDecimal inventoryBuyPriceEu  = new BigDecimal(0);
    BigDecimal inventorySellPriceDk = new BigDecimal(0);
    BigDecimal inventorySellPriceEu = new BigDecimal(0);
    Boolean pricesFailed = false;

    // QueryConfig for which attributes wanted from db
    QueryConfig qc = new QueryConfig();
    qc.ShowCollection(
        new ArrayList<Attribute>(Arrays.asList(
            Attribute.COUNT, 
            Attribute.BUY_PRICE_DKK,
            Attribute.SELL_PRICE_DKK,
            Attribute.BUY_PRICE_EUR,
            Attribute.SELL_PRICE_EUR
        )));
    try {
      // Get all products from db with specified attributees.
      List<Product> products = ProductQuerier.GetProducts(qc);
      for (Product p : products) {
        int count   = p.GetInt(Attribute.COUNT);
        BigDecimal sellEu  = p.GetDecimal(Attribute.SELL_PRICE_EUR);
        BigDecimal sellDk  = p.GetDecimal(Attribute.SELL_PRICE_DKK);
        BigDecimal buyEu   = p.GetDecimal(Attribute.BUY_PRICE_EUR);
        BigDecimal buyDk   = p.GetDecimal(Attribute.BUY_PRICE_DKK);

        // Calculates counts+costs with count of said product multiplied with its' values.
        inventoryBuyPriceDk   = inventoryBuyPriceDk .add(buyDk.multiply(BigDecimal.valueOf(count)));
        inventoryBuyPriceEu   = inventoryBuyPriceEu .add(buyEu.multiply(BigDecimal.valueOf(count)));
        inventorySellPriceDk  = inventorySellPriceDk.add(sellDk.multiply(BigDecimal.valueOf(count)));
        inventorySellPriceEu  = inventorySellPriceEu.add(sellEu.multiply(BigDecimal.valueOf(count)));
      }
    } catch (java.sql.SQLException sqlE) {
      // Error handling - defaults all values to 0 and marks panels with red background.
      ErrorManager.ShowError(sqlE.getMessage());
      inventoryBuyPriceDk = new BigDecimal(0);
      inventoryBuyPriceEu = new BigDecimal(0);
      inventorySellPriceDk = new BigDecimal(0);
      inventorySellPriceEu = new BigDecimal(0);
      buttonsPanel.setBackground(Color.RED);
      labelsPanel.setBackground(Color.RED);
      buyStockPanel.setBackground(Color.RED);
      sellStockPanel.setBackground(Color.RED);
      sqlE.printStackTrace(System.out);
      pricesFailed = true;
    }
    // Puts values into the labels


    // BUY PANELS
    // HEADERS
    JLabel buyEuStockName = standardName();
    JLabel buyDkStockName = standardName();

    String[] buyEuLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUY_EU_LABEL);
    String[] buyDkLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUY_DK_LABEL);
    buyEuStockName.setText(buyEuLabelText[0]);
    buyDkStockName.setText(buyDkLabelText[0]);

    // VALUES
    JLabel buyEuStockLabel = standardLabel();
    JLabel buyDkStockLabel = standardLabel();
    buyEuStockLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));
    buyDkStockLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));


    // INSERTING VALUES
    String[] buyEuLabelFailText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUY_EU_FAIL);
    String[] buyDkLabelFailText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUY_DK_FAIL);

    buyEuStockLabel.setText(pricesFailed ? buyEuLabelFailText[0]
        : inventoryBuyPriceEu.compareTo(new BigDecimal(0)) == 0 ? buyEuLabelFailText[1] : inventoryBuyPriceEu.toPlainString());
    buyDkStockLabel.setText(pricesFailed ? buyDkLabelFailText[0]
        : inventoryBuyPriceDk.compareTo(new BigDecimal(0)) == 0 ? buyDkLabelFailText[1] : inventoryBuyPriceDk.toPlainString());

    // SWINGIN'
    buyStockPanel.add(buyEuStockName);
    buyStockPanel.add(buyDkStockName);
    buyStockPanel.add(buyEuStockLabel);
    buyStockPanel.add(buyDkStockLabel);

    mainPanel.add(buyStockPanel);


    // SELL PANELS
    // HEADERS
    JLabel sellEuStockName = standardName();
    JLabel sellDkStockName = standardName();

    String[] sellDkLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_SELL_DK_LABEL);
    String[] sellEuLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_SELL_EU_LABEL);
    sellEuStockName.setText(sellEuLabelText[0]);
    sellDkStockName.setText(sellDkLabelText[0]);

    // VALUES
    JLabel sellEuStockLabel = standardLabel();
    JLabel sellDkStockLabel = standardLabel();
    sellEuStockLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));
    sellDkStockLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));

    String[] sellDkLabelFailText  = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_SELL_DK_FAIL);
    String[] sellEuLabelFailText  = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_SELL_EU_FAIL);
    sellEuStockLabel.setText(pricesFailed ? sellEuLabelFailText[0]
        : inventorySellPriceEu.compareTo(new BigDecimal(0)) == 0 ? sellEuLabelFailText[1] : inventorySellPriceEu.toPlainString());
    sellDkStockLabel.setText(pricesFailed ? sellDkLabelFailText[0]
        : inventorySellPriceDk.compareTo(new BigDecimal(0)) == 0 ? sellDkLabelFailText[1] : inventorySellPriceDk.toPlainString());

    // SWINGIN'
    sellStockPanel.add(sellEuStockName);
    sellStockPanel.add(sellDkStockName);
    sellStockPanel.add(sellEuStockLabel);
    sellStockPanel.add(sellDkStockLabel);

    mainPanel.add(sellStockPanel);


    // Buttons & label stock panels
    //
    // |--------------------------------|
    // |   BUTTON/LABEL STOCK           |
    // |--------------------------------|
    // |         |         |  ________  |
    // | Amount  | Reset   | Add amount |
    // |--------------------------------|

    int labelsCount = 0;
    int buttonsCount = 0;
    Boolean consumableCountError = false;
    try {
      String sql = "SELECT label_stock AS labelsCount, button_stock AS buttonsCount FROM Supplier WHERE supplier_id=0;";
      ResultSet res = Querier.GetInstance().ExecuteQuery(sql);
      while (res.next()) {
        labelsCount = res.getInt("labelsCount");
        buttonsCount = res.getInt("buttonsCount");
      }
    } catch (java.sql.SQLException sqlE) {
      ErrorManager.ShowError(sqlE.getMessage());
      consumableCountError = true;
    }


    // HEADER
    JLabel buttonsName = standardName();
    String[] buttonsCountLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUTTONSCOUNT_LABEL);
    buttonsName.setText(buttonsCountLabelText[0]);
    
    // VALUES
    JPanel buttonsSubPanel = new JPanel(new GridBagLayout());
    buttonsSubPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));
    GridBagConstraints buttonsGbc = new GridBagConstraints();
    // PANEL 1: AMOUNT
    JLabel buttonsLabel = dualLineStandardLabel();
    buttonsLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));
    String[] buttonsLabelFailText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUTTONSCOUNT_FAIL);
    buttonsLabel.setText(consumableCountError ? buttonsLabelFailText[0] : String.valueOf(buttonsCount));

    // PANEL 2: ADD AMOUNT
    JPanel buttonsAddPanel = new JPanel(new GridLayout(2,1,6,6));
    JTextField buttonsAddField = new IntTextField("0");
    buttonsAddField.setFont(new Font("Times New Roman", Font.BOLD, 18));
    buttonsAddField.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));

    String[] buttonsAddText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUTTONSADD_BUTTON);
    JLabel buttonsAddButton = new JLabel(buttonsAddText[0], SwingConstants.CENTER);
    buttonsAddButton.setFont(new Font("Times New Roman", Font.BOLD, 18));
    buttonsAddButton.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    buttonsAddButton.setOpaque(false);
    buttonsAddButton.addMouseListener(new ButtonListener(buttonsAddButton, "primær", e -> {
      String value = buttonsAddField.getText();
      if (value.equals("0")) return;
      int buttonAmount = 0;
      try {
        buttonAmount = Integer.parseInt(value);
      } catch (java.lang.NumberFormatException numE) {
        ErrorManager.ShowError(numE.getMessage());
      }
      buttonsAddField.setText("0");

      try {
        String setSql = "UPDATE Supplier SET button_stock = button_stock + ? WHERE supplier_id = 0;";
        PreparedStatement stm = Querier.GetInstance().MakePreparedStatement(setSql);
        stm.setInt(1, buttonAmount);
        Querier.GetInstance().Execute(stm);
      } catch (java.sql.SQLException sqlE) {
        // ErrorManager.ShowError(sqlE.getMessage());
        JOptionPane.showMessageDialog(null, sqlE.getMessage(), "Error Window", JOptionPane.ERROR_MESSAGE);
      }
      PageSwitcher.switchPage(Pages.INFORMATION);
    }));

    buttonsAddPanel.add(buttonsAddField);
    buttonsAddPanel.add(buttonsAddButton);

    String[] buttonsResetText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUTTONSRESET_BUTTON);
    JLabel buttonsResetButton = new JLabel(buttonsResetText[0], SwingConstants.CENTER);
    buttonsResetButton.setFont(new Font("Times New Roman", Font.BOLD, 18));
    buttonsResetButton.setOpaque(false);
    buttonsResetButton.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    buttonsResetButton.addMouseListener(new ButtonListener(buttonsResetButton, "primær", e -> {
      String[] buttonsResetConfirmText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_BUTTONSCOUNT_RESET_OPTIONS);
      UIManager.put("OptionPane.yesButtonText", buttonsResetConfirmText[0]); // Yes option
      UIManager.put("OptionPane.noButtonText", buttonsResetConfirmText[1]); // No option
      int choice = JOptionPane.showConfirmDialog(this, buttonsResetConfirmText[2], buttonsResetConfirmText[3], JOptionPane.YES_NO_OPTION);

      if (choice != JOptionPane.YES_OPTION) 
        return;
      try {
        String setSql = "UPDATE Supplier SET button_stock = ? WHERE supplier_id = 0;";
        PreparedStatement stm = Querier.GetInstance().MakePreparedStatement(setSql);
        stm.setInt(1, 0);
        Querier.GetInstance().Execute(stm);
      } catch (java.sql.SQLException sqlE) {
        // ErrorManager.ShowError(sqlE.getMessage());
        JOptionPane.showMessageDialog(null, sqlE.getMessage(), "Error Window", JOptionPane.ERROR_MESSAGE);
      }
      PageSwitcher.switchPage(Pages.INFORMATION);
    }));

    // GridBagConstraints settings
    buttonsGbc.gridy = 0;
    buttonsGbc.weighty = 1;
    buttonsGbc.insets = new Insets(2,2,2,2);
    buttonsGbc.fill = GridBagConstraints.BOTH;

    buttonsLabel.setPreferredSize(new Dimension(0,0));
    buttonsAddPanel.setPreferredSize(new Dimension(0,0));
    buttonsResetButton.setPreferredSize(new Dimension(0,0));

    // SWINGIN'
    buttonsGbc.gridx = 0;
    buttonsGbc.weightx = 0.3;
    buttonsSubPanel.add(buttonsLabel, buttonsGbc);

    buttonsGbc.gridx = 1;
    buttonsGbc.weightx = 0.4;
    buttonsSubPanel.add(buttonsAddPanel, buttonsGbc);

    buttonsGbc.gridx = 2;
    buttonsGbc.weightx = 0.3;
    buttonsSubPanel.add(buttonsResetButton, buttonsGbc);

    buttonsPanel.add(buttonsName);
    buttonsPanel.add(buttonsSubPanel);

    mainPanel.add(buttonsPanel);

    // LABELS PANEL
    // HEADER
    JLabel labelsName = standardName();
    String[] labelsCountLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_LABELSCOUNT_LABEL);
    labelsName.setText(labelsCountLabelText[0]);
    
    // VALUES
    JPanel labelsSubPanel = new JPanel(new GridBagLayout());
    labelsSubPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));
    GridBagConstraints labelsGbc = new GridBagConstraints();
    // PANEL 1: AMOUNT
    JLabel labelsLabel = dualLineStandardLabel();
    labelsLabel.setFont(new Font("Times New Roman", Font.BOLD, 18));

    String[] labelsLabelFailText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_LABELSCOUNT_FAIL);
    labelsLabel.setText(consumableCountError ? labelsLabelFailText[0] : String.valueOf(labelsCount));

    // PANEL 2: ADD AMOUNT
    JPanel labelsAddPanel = new JPanel(new GridLayout(2,1,6,6));
    JTextField labelsAddField = new IntTextField("0");
    labelsAddField.setFont(new Font("Times New Roman", Font.BOLD, 18));
    labelsAddField.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));

    String[] labelsAddText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_LABELSADD_BUTTON);
    JLabel labelsAddButton = new JLabel(labelsAddText[0], SwingConstants.CENTER);
    labelsAddButton.setFont(new Font("Times New Roman", Font.BOLD, 18));
    labelsAddButton.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    labelsAddButton.setOpaque(false);
    labelsAddButton.addMouseListener(new ButtonListener(labelsAddButton, "primær", e -> {
      String value = labelsAddField.getText();
      if (value.equals("0")) return;
      int labelAmount = 0;
      try {
        labelAmount = Integer.parseInt(value);
      } catch (java.lang.NumberFormatException numE) {
        ErrorManager.ShowError(numE.getMessage());
      }
      labelsAddField.setText("0");

      try {
      String[] labelsResetConfirmText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_LABELSCOUNT_RESET_OPTIONS);
      UIManager.put("OptionPane.yesButtonText", labelsResetConfirmText[0]); // Yes option
      UIManager.put("OptionPane.noButtonText", labelsResetConfirmText[1]); // No option
      int choice = JOptionPane.showConfirmDialog(this, labelsResetConfirmText[2], labelsResetConfirmText[3], JOptionPane.YES_NO_OPTION);

      if (choice != JOptionPane.YES_OPTION) 
        return;
        String setSql = "UPDATE Supplier SET label_stock = label_stock + ? WHERE supplier_id = 0;";
        PreparedStatement stm = Querier.GetInstance().MakePreparedStatement(setSql);
        stm.setInt(1, labelAmount);
        Querier.GetInstance().Execute(stm);
      } catch (java.sql.SQLException sqlE) {
        // ErrorManager.ShowError(sqlE.getMessage());
        JOptionPane.showMessageDialog(null, sqlE.getMessage(), "Error Window", JOptionPane.ERROR_MESSAGE);
      }
      PageSwitcher.switchPage(Pages.INFORMATION);
    }));

    labelsAddPanel.add(labelsAddField);
    labelsAddPanel.add(labelsAddButton);

    String[] labelsResetText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_LABELSRESET_BUTTON);
    JLabel labelsResetButton = new JLabel(labelsResetText[0], SwingConstants.CENTER);
    labelsResetButton.setFont(new Font("Times New Roman", Font.BOLD, 18));
    labelsResetButton.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    labelsResetButton.setOpaque(false);
    labelsResetButton.addMouseListener(new ButtonListener(labelsResetButton, "primær", e -> {
      try {
        String[] labelsResetConfirmText = TranslateModule.GetTranslatedString(TranslateModule.Text.INFORMATION_LABELSCOUNT_RESET_OPTIONS);
        UIManager.put("OptionPane.yesButtonText", labelsResetConfirmText[0]); // Yes option
        UIManager.put("OptionPane.noButtonText", labelsResetConfirmText[1]); // No option
        int choice = JOptionPane.showConfirmDialog(this, labelsResetConfirmText[2], labelsResetConfirmText[3], JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) 
          return;
        String setSql = "UPDATE Supplier SET label_stock = ? WHERE supplier_id = 0;";
        PreparedStatement stm = Querier.GetInstance().MakePreparedStatement(setSql);
        stm.setInt(1, 0);
        Querier.GetInstance().Execute(stm);
      } catch (java.sql.SQLException sqlE) {
        // ErrorManager.ShowError(sqlE.getMessage());
        JOptionPane.showMessageDialog(null, sqlE.getMessage(), "Error Window", JOptionPane.ERROR_MESSAGE);
      }
      PageSwitcher.switchPage(Pages.INFORMATION);
    }));

    // GridBagConstraints settings
    labelsGbc.gridy = 0;
    labelsGbc.weighty = 1.0;
    labelsGbc.insets = new Insets(2,2,2,2);
    labelsGbc.fill = GridBagConstraints.BOTH;

    labelsLabel.setPreferredSize(new Dimension(0,0));
    labelsAddPanel.setPreferredSize(new Dimension(0,0));
    labelsResetButton.setPreferredSize(new Dimension(0,0));

    // SWINGIN'
    labelsGbc.gridx = 0;
    labelsGbc.weightx = 0.3;
    labelsSubPanel.add(labelsLabel, labelsGbc);

    labelsGbc.gridx = 1;
    labelsGbc.weightx = 0.4;
    labelsSubPanel.add(labelsAddPanel, labelsGbc);

    labelsGbc.gridx = 2;
    labelsGbc.weightx = 0.3;
    labelsSubPanel.add(labelsResetButton, labelsGbc);

    labelsPanel.add(labelsName);
    labelsPanel.add(labelsSubPanel);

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
    toggleModesDropdown.setFont(new Font("Times New Roman", Font.BOLD, 18));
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
    languageOptionsDropdown.setFont(new Font("Times New Roman", Font.BOLD, 18));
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
    JLabel someName = new JLabel();
    someName.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    someName.setBackground(CustomTheme.GetColor("accent_farve"));
    someName.setOpaque(true);
    someName.setFont(new Font("Times New Roman", Font.PLAIN, 24));
    return someName;
  }
  
  private JLabel standardLabel() {
    JLabel someLabel = new JLabel();
    someLabel.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    someLabel.setOpaque(true);
    return someLabel;
  }
  private JLabel dualLineStandardLabel() {
    JLabel someLabel = new JLabel("", SwingConstants.CENTER);
    someLabel.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    someLabel.setOpaque(true);
    return someLabel;
  }
}
