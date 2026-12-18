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
      JPanel subPanel = new JPanel(new GridLayout(1, 2, 10, 10));
      JLabel aName = new JLabel(AttributeDescriber.DkNameOf(attribute) + (AttributeDescriber.Required(attribute) ? " *" : ""));
      aName.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
      aName.setBackground(CustomTheme.GetColor("accent_farve"));
      aName.setOpaque(true);
      aName.setFont(new Font("Times New Roman", Font.PLAIN, 24));

      JTextField field = new JTextField();
      JCheckBox checkBox = new JCheckBox();
      field.setBorder(BorderFactory.createMatteBorder(2,2,2,2,Color.GRAY));
      field.setOpaque(true);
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
      field.setFont(new Font("Times New Roman", Font.PLAIN, 24));

      subPanel.add(aName);
      attributeObjects.put(attribute, isText ? field : checkBox);
      subPanel.add(isText ? field : checkBox);
      tempPanel.add(subPanel);
    }

    JLabel confirm = new JLabel("Lav Produkt");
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
            ErrorManager.ShowError("Alle påkrævede attributter er ikke udfyldt.");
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
