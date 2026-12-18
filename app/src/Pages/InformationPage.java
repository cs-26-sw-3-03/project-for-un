import javax.swing.*;
import java.util.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.border.*;
import java.math.BigDecimal;


public class InformationPage extends JPanel {
  private static InformationPage INSTANCE;

  public static InformationPage MakeInstance() {
    return INSTANCE = new InformationPage();
  }
  
  public static void DeleteInstance() {
    INSTANCE = null;
  }
  
  public static InformationPage GetInstance() {
    return INSTANCE;
  }

  public InformationPage() {
    setLayout(new BorderLayout());
    setBackground(CustomTheme.GetColor("primær_baggrund"));
    
    JPanel mainPanel = new JPanel(new GridLayout(4,2,6,6));
    mainPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));
    mainPanel.setBorder(new javax.swing.border.EmptyBorder(60,60,60,60));
    

    JPanel popupPanel = new JPanel(new GridLayout(2, 1, 10, 10));
    popupPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    JLabel popupName = standardName();
    popupName.setText("Produkter Popup Aktiverings Mode");

    JComboBox toggleModesDropdown = new JComboBox(new String[] {"Skift", "Hold"} );
    toggleModesDropdown.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
    toggleModesDropdown.setSelectedItem(Settings.GetSetting("SELECTED_PRODUCTS_TOGGLE_MODE"));
    toggleModesDropdown.addActionListener(e -> {
      String selectedItem = (String)((JComboBox)e.getSource()).getSelectedItem();
      Settings.SaveSetting("SELECTED_PRODUCTS_TOGGLE_MODE", selectedItem);
      Main.window.revalidate();
      Main.window.repaint();
    });

    popupPanel.add(popupName);
    popupPanel.add(toggleModesDropdown);

    mainPanel.add(popupPanel);

    // Panel with button count
    JPanel buttonsPanel = new JPanel(new GridLayout(2, 1, 10, 10));
    buttonsPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    JLabel buttonsName = standardName();
    buttonsName.setText("Total mængde af knapper:");

    JLabel buttonsLabel = standardLabel();


    // Panel with button count
    JPanel labelsPanel = new JPanel(new GridLayout(2, 1, 10, 10));
    labelsPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    JLabel labelsName = standardName();
    labelsName.setText("Total mængde af etiketter:");

    JLabel labelsLabel = standardLabel();


    // Panel with Buy Stock
    JPanel buyStockPanel = new JPanel(new GridLayout(2, 2, 10, 10));
    buyStockPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    JLabel buyEuStockName = standardName();
    JLabel buyDkStockName = standardName();
    buyEuStockName.setText("Total lager Værdi (Købspris), EUR:");
    buyDkStockName.setText("Total lager Værdi (Købspris), DKK:");

    JLabel buyEuStockLabel = standardLabel();
    JLabel buyDkStockLabel = standardLabel();


    // Panel with Sell Stock
    JPanel sellStockPanel = new JPanel(new GridLayout(2, 2, 10, 10));
    sellStockPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));

    JLabel sellEuStockName = standardName();
    JLabel sellDkStockName = standardName();
    sellEuStockName.setText("Total lager Værdi (Salgspris), EUR:");
    sellDkStockName.setText("Total lager Værdi (Salgspris), DKK:");

    JLabel sellEuStockLabel = standardLabel();
    JLabel sellDkStockLabel = standardLabel();


    // Get Buttons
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
      Product[] products = ProductQuerier.GetProducts(qc);
      for (Product p : products) {
        int count   = p.GetInt(Attribute.COUNT);
        int buttons = p.GetInt(Attribute.BUTTON_COST);
        int labels  = p.GetInt(Attribute.LABEL_COST);
        BigDecimal sellEu  = p.GetDecimal(Attribute.SELL_PRICE_EUR);
        BigDecimal sellDk  = p.GetDecimal(Attribute.SELL_PRICE_DKK);
        BigDecimal buyEu   = p.GetDecimal(Attribute.BUY_PRICE_EUR);
        BigDecimal buyDk   = p.GetDecimal(Attribute.BUY_PRICE_DKK);

        buttonsCount          += count * buttons;
        labelsCount           += count * labels;
        inventoryBuyPriceDk   = inventoryBuyPriceDk .add(buyDk.multiply(BigDecimal.valueOf(count)));
        inventoryBuyPriceEu   = inventoryBuyPriceEu .add(buyEu.multiply(BigDecimal.valueOf(count)));
        inventorySellPriceDk  = inventorySellPriceDk.add(sellDk.multiply(BigDecimal.valueOf(count)));
        inventorySellPriceEu  = inventorySellPriceEu.add(sellEu.multiply(BigDecimal.valueOf(count)));
        System.out.println(inventoryBuyPriceDk.toString() + ", " + inventoryBuyPriceEu.toString());
        System.out.println(inventorySellPriceDk.toString() + ", " + inventorySellPriceEu.toString());
      }
    } catch (java.sql.SQLException sqlE) {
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
    buttonsLabel.setText(buttonsCount == 0 
        ? "Ingen produkter kræver knapper eller fejl i optælling af databasen" : String.valueOf(buttonsCount));

    labelsLabel.setText(labelsCount == 0 
        ? "Ingen produkter kræver etiketter eller fejl i optælling af databasen" : String.valueOf(labelsCount));

    buyEuStockLabel.setText(inventoryBuyPriceEu.compareTo(new BigDecimal(0)) == 0
        ? "Ingen produkter med købspris eller fejl i optælling af databasen" : inventoryBuyPriceEu.toPlainString());

    buyDkStockLabel.setText(inventoryBuyPriceDk.compareTo(new BigDecimal(0)) == 0
        ? "Ingen produkter med købspris eller fejl i optælling af databasen" : inventoryBuyPriceDk.toPlainString());

    sellEuStockLabel.setText(inventorySellPriceEu.compareTo(new BigDecimal(0)) == 0
        ? "Ingen produkter med salgspris eller fejl i optælling af databasen" : inventorySellPriceEu.toPlainString());

    sellDkStockLabel.setText(inventorySellPriceDk.compareTo(new BigDecimal(0)) == 0
        ? "Ingen produkter med salgspris eller fejl i optælling af databasen" : inventorySellPriceDk.toPlainString());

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

    mainPanel.add(buttonsPanel);
    mainPanel.add(labelsPanel);
    mainPanel.add(buyStockPanel);
    mainPanel.add(sellStockPanel);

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
