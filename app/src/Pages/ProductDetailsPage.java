import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.util.*;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;

public class ProductDetailsPage extends JPanel {
  private static HashMap<Attribute, JComponent> attributeObjects = new HashMap<>();
  private static int int_id;
  private static ProductDetailsPage INSTANCE;

  public static ProductDetailsPage MakeInstance() {
    return INSTANCE = new ProductDetailsPage();
  }
  
  public static void DeleteInstance() {
    INSTANCE = null;
  }
  
  public static ProductDetailsPage GetInstance() {
    return INSTANCE;
  }

  public static void SetIntId(int id) {
    int_id = id;
  }

  public ProductDetailsPage() {
    setLayout(new BorderLayout());
    setBackground(CustomTheme.GetColor("primær_baggrund"));

    if (int_id == 0) {
      String[] noSelectedProductFailText = TranslateModule.GetTranslatedString(TranslateModule.Text.PRODUCTDETAILS_NO_SELECTED_PRODUCTS_FAIL);
      JLabel info = new JLabel(noSelectedProductFailText[0], SwingConstants.CENTER);
      info.setFont(new Font("Times New Roman", Font.BOLD, 36));
      add(info);
      return;
    }

    HashMap<Attribute, Object> attributeMap = new HashMap<>();


    // Get Product from db
    Product product;
    try {
      product = ProductQuerier.GetProduct(int_id);
    } catch(java.sql.SQLException e) {
      System.out.println(e);
      return;
    }

    // Fill attributeMap with attribute values of the product
    for (Attribute attribute : Attribute.values()) {
      Object value = product.GetObject(attribute);
      attributeMap.put(attribute, value);
    }

    JPanel tempPanel = new JPanel(new GridLayout(10, 4, 6, 6));
    tempPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));
    tempPanel.setBorder(new javax.swing.border.EmptyBorder(60,60,60,60));

    for (Attribute attribute : Attribute.values()) {
      JPanel subPanel = new JPanel(new GridBagLayout());
      GridBagConstraints gbc = new GridBagConstraints();
      JLabel aName = new JLabel("  " + AttributeDescriber.NameOf(attribute) + (AttributeDescriber.Required(attribute) ? " *" : ""));
      aName.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
      aName.setBackground(CustomTheme.GetColor("accent_farve"));
      aName.setOpaque(true);
      aName.setFont(new Font("Times New Roman", Font.PLAIN, 24));

      JTextField field = new JTextField();
      JCheckBox checkBox = new JCheckBox();

      Boolean isText = true;

      Object content;
      Type attributeType = AttributeDescriber.TypeOf(attribute);
      switch(attributeType) {
        case Type.STRING: case Type.INT: case Type.DECIMAL:
          content = attributeMap.get(attribute);

          if (attributeType == Type.STRING) {
            field = new JTextField();
            field.setText(content == null ? "" : content.toString());
            break;
          }
          field = (attributeType == Type.INT ? new IntTextField("0") : new FloatTextField("0"));
          field.setText(content == null ? "" : content.toString());
          break;

        case Type.BOOL:
          isText = false;
          Boolean boolContent = (Boolean)attributeMap.get(attribute);
          checkBox.setSelected(boolContent == null ? false : boolContent);
          break;

        case null:
          throw new NullPointerException("Attribute type is null");
        default:
          throw new IllegalArgumentException("Attribute type doesnt match string/int/decimal/bool");
      }
      
      checkBox.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
      checkBox.setOpaque(true);

      aName.setPreferredSize(new Dimension(0, 0));
      field.setPreferredSize(new Dimension(0, 0));
      checkBox.setPreferredSize(new Dimension(0, 0));

      if (field != null) {
        field.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
        field.setOpaque(true);
        field.setFont(new Font("Times New Roman", Font.PLAIN, 24));
        field.setPreferredSize(new Dimension(0, 0));

        //Will behave incorrectly if generated boolean attribute is added.
        if(AttributeDescriber.Generated(attribute))
          field.setEditable(false);
      }

      
      gbc.gridy = 0;
      gbc.weighty = 1.0;
      gbc.fill = GridBagConstraints.BOTH;


      gbc.gridx = 0;
      gbc.weightx = 0.3;
      subPanel.add(aName, gbc);

      gbc.gridx = 1;
      gbc.weightx = 0.7;
      subPanel.add(isText ? field : checkBox, gbc);
      tempPanel.add(subPanel);

      attributeObjects.put(attribute, isText ? field : checkBox);
    }

    String[] deleteLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.PRODUCTDETAILS_REMOVE_LABEL);
    JLabel delete = new JLabel(deleteLabelText[0]);
    delete.setFont(new Font("Times New Roman", Font.PLAIN, 24));
    delete.setBackground(CustomTheme.GetColor("primær_knap_inaktiv"));
    delete.setOpaque(true);

    if (product.GetBool(Attribute.HIDDEN)) {
      delete.setForeground(Color.RED);
      delete.addMouseListener(new ButtonListener(delete, (e) -> {
        String[] deleteOptionPaneTexts = TranslateModule.GetTranslatedString(TranslateModule.Text.PRODUCTDETAILS_REMOVE_OPTIONPANE_OPTIONS);
        UIManager.put("OptionPane.yesButtonText", deleteOptionPaneTexts[0]); // Yes option
        UIManager.put("OptionPane.noButtonText", deleteOptionPaneTexts[1]); // No option
        if (JOptionPane.showConfirmDialog(null, 
              deleteOptionPaneTexts[2], // Text
              deleteOptionPaneTexts[3], // Window name
              JOptionPane.YES_NO_OPTION
        ) == JOptionPane.YES_OPTION) {
          try {
            ProductQuerier.DeleteProduct(int_id);
          } catch (java.sql.SQLException sqlE) {
            ErrorManager.ShowError(sqlE.getMessage());
            delete.setBackground(Color.RED);
            delete.setBorder(BorderFactory.createMatteBorder(4,4,4,4,Color.RED));
            sqlE.printStackTrace(System.out);
            return;
          }
          PageSwitcher.switchPage(Pages.HOME_PAGE, 0);
        }
      }));
    }
    tempPanel.add(delete);

    String[] confirmLabelText = TranslateModule.GetTranslatedString(TranslateModule.Text.PRODUCTDETAILS_CONFIRM_LABEL);
    JLabel confirm = new JLabel(confirmLabelText[0]);
    confirm.setFont(new Font("Times New Roman", Font.PLAIN, 24));

    // Handle updating db with new details
    confirm.addMouseListener(new ButtonListener(confirm, (e) -> {
      AttributeValueMap attributeValueMap = new AttributeValueMap();
      // Spoink
      for (Attribute attribute : Attribute.values()) {
        JComponent obj = attributeObjects.get(attribute);

        Object productValue = product.GetObject(attribute);

        String objText = null;
        final Type type = AttributeDescriber.TypeOf(attribute);
        if (type != Type.BOOL) {
          objText = ((JTextComponent)obj).getText();

          if (objText.equals("") && AttributeDescriber.Required(attribute)) {
            confirm.setBackground(Color.RED);
            confirm.setBorder(BorderFactory.createMatteBorder(4,4,4,4,Color.RED));
            String[] updateProductFailText = TranslateModule.GetTranslatedString(TranslateModule.Text.PRODUCTDETAILS_UPDATEPRODUCT_FAIL);
            ErrorManager.ShowError(updateProductFailText[0]);
            return;
          }
        }

        Object value;
        switch(type) {
          case Type.STRING:
            value = objText;
            break;

          case Type.INT:
            value = Integer.parseInt(objText);
            break;

          case Type.DECIMAL:
            value = new BigDecimal(objText);
            break;

          case Type.BOOL:
            value = ((AbstractButton)obj).isSelected();
            break;
            
          case Type.IMAGE:
            value = null;
            break;
          
          case null:
            throw new NullPointerException();
        }
        
        if ((productValue == null && value != null) || !productValue.equals(value))
          attributeValueMap.Put(attribute, value);
        
        confirm.setBackground(CustomTheme.GetColor("primær_knap_standard"));
        confirm.setBorder(null);
      }
      try {
        ProductQuerier.SetAttributes(int_id, attributeValueMap);
      } catch (java.sql.SQLException sqlE) {
        ErrorManager.ShowError(sqlE.getMessage());
        confirm.setBackground(Color.RED);
        confirm.setBorder(BorderFactory.createMatteBorder(4,4,4,4,Color.RED));
        sqlE.printStackTrace(System.out);
        return;
        }
      PageSwitcher.switchPage(Pages.PRODUCT_DETAILS);
    }));
    tempPanel.add(confirm);

    add(tempPanel);
  }
}
