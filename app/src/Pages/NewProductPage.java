import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.util.*;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;

public class NewProductPage extends JPanel {
  private static HashMap<Attribute, JComponent> attributeObjects = new HashMap<>();
  private static NewProductPage INSTANCE;

  public static NewProductPage MakeInstance() {
    return INSTANCE = new NewProductPage();
  }

  public static void DeleteInstance() {
    INSTANCE = null;
  }
  
  public static NewProductPage GetInstance() {
    return INSTANCE;
  }

  public NewProductPage() {
    setLayout(new BorderLayout());
    setBackground(CustomTheme.GetColor("primær_baggrund"));
    
    JPanel tempPanel = new JPanel(new GridLayout(10, 4, 6, 6));
    tempPanel.setBackground(CustomTheme.GetColor("primær_baggrund"));
    tempPanel.setBorder(new javax.swing.border.EmptyBorder(60,60,60,60));

    for (Attribute attribute : Attribute.values()) {
      if(attribute == Attribute.HIDDEN || AttributeDescriber.Generated(attribute))
        continue;
      JPanel subPanel = new JPanel(new GridBagLayout());
      GridBagConstraints gbc = new GridBagConstraints();
      JLabel aName = new JLabel("  " + AttributeDescriber.NameOf(attribute) + (AttributeDescriber.Required(attribute) ? " *" : ""));
      aName.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
      aName.setBackground(CustomTheme.GetColor("accent_farve"));
      aName.setOpaque(true);
      aName.setFont(new Font("Times New Roman", Font.PLAIN, 24));

      JTextField field = new JTextField();
      JCheckBox checkBox = new JCheckBox();
      checkBox.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
      checkBox.setOpaque(true);

      Boolean isText = true;

      Object content;
      Type attributeType = AttributeDescriber.TypeOf(attribute);
      switch(attributeType) {
        case Type.STRING:
          field = new JTextField();
          break;
        case Type.INT:
          field = new IntTextField("0");
          break;
        case Type.DECIMAL:
          field = new FloatTextField("0");
          break;
        case Type.BOOL:
          isText = false;
          checkBox = new JCheckBox();
          checkBox.setSelected(false);
          break;
        case null:
          throw new NullPointerException("Attribute type is null");
        default:
          throw new IllegalArgumentException("Attribute type doesnt match string/int/decimal/bool");
      }


      if(AttributeDescriber.Generated(attribute))
        field.setEditable(false);

      field.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
      field.setOpaque(true);
      field.setFont(new Font("Times New Roman", Font.PLAIN, 24));

      aName.setPreferredSize(new Dimension(0, 0));
      field.setPreferredSize(new Dimension(0, 0));
      checkBox.setPreferredSize(new Dimension(0, 0));
      
      gbc.gridy = 0;
      gbc.weighty = 1.0;
      gbc.fill = GridBagConstraints.BOTH;

      gbc.gridx = 0;
      gbc.weightx = 0.3;
      subPanel.add(aName, gbc);

      gbc.gridx = 1;
      gbc.weightx = 0.7;
      subPanel.add(isText ? field : checkBox, gbc);
      attributeObjects.put(attribute, isText ? field : checkBox);

      tempPanel.add(subPanel);
    }

    String[] newProductConfirmLabelText = LanguageModel.GetProductPagesName(LanguageModel.Translated.NEWPRODUCT_CONFIRM_LABELTEXT);
    JLabel confirm = new JLabel(newProductConfirmLabelText[0]);
    confirm.setFont(new Font("Times New Roman", Font.PLAIN, 24));

    confirm.addMouseListener(new ButtonListener(confirm, (e) -> {
      AttributeValueMap attributeValueMap = new AttributeValueMap();
      // Spoink
      for (Attribute attribute : Attribute.values()) {
        if(attribute == Attribute.HIDDEN || AttributeDescriber.Generated(attribute))
          continue;
        JComponent obj = attributeObjects.get(attribute);

        String objText = null;
        if (AttributeDescriber.TypeOf(attribute) != Type.BOOL) {
          objText = ((JTextComponent)obj).getText();

          if (objText.equals("") && AttributeDescriber.Required(attribute)) {
            confirm.setBackground(Color.RED);
            confirm.setBorder(BorderFactory.createMatteBorder(4,4,4,4,Color.RED));
            String[] createProductFailText = LanguageModel.GetProductPagesName(LanguageModel.Translated.NEWPRODUCT_CREATEPRODUCT_FAILTEXT);
            ErrorManager.ShowError(createProductFailText[0]);
            return;
          }
        }

        Object value;
        switch(AttributeDescriber.TypeOf(attribute)) {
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
            value = (Boolean)((AbstractButton)obj).isSelected();
            break;
          
          case Type.IMAGE:
            value = null;
            break;
          
          case null:
            throw new NullPointerException();
        }
        attributeValueMap.Put(attribute, value);
      }
      attributeValueMap.Put(Attribute.HIDDEN, false);
      
      Product product;
      confirm.setBackground(CustomTheme.GetColor("primær_knap_standard"));
      confirm.setBorder(null);
      try {
        product = ProductQuerier.MakeProduct(attributeValueMap);
      } catch (IllegalArgumentException argE) {
        // Error
        confirm.setBackground(Color.RED);
        confirm.setBorder(BorderFactory.createMatteBorder(4,4,4,4,Color.RED));
        ErrorManager.ShowError(argE.getMessage());
        return;
      } catch (java.sql.SQLException sqlE) {
        ErrorManager.ShowError(sqlE.getMessage());
        confirm.setBackground(Color.RED);
        confirm.setBorder(BorderFactory.createMatteBorder(4,4,4,4,Color.RED));
        sqlE.printStackTrace(System.out);
        return;
      }
      System.out.println(product);
      PageSwitcher.switchPage(Pages.HOME_PAGE);
    }));
    tempPanel.add(confirm);

    add(tempPanel);
  }
}
