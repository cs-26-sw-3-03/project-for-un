import java.awt.*;
import javax.swing.*;
import javax.swing.SpringLayout;
import java.awt.Font;
import java.awt.event.*;
import java.lang.Object.*;
import java.util.*;

public class SelectedProductsPopup extends JPanel {
  
  final static int FIRST_PRODUCT_X_AXIS = 50;
  final static int FIRST_PRODUCT_Y_AXIS = 60;
  final static int PRODUCT_TEXTFIELD_COLUMNS = 15;
  final static int PRODUCT_AMOUNT_TEXTFIELD_COLUMNS = 2;
  final static int PRODUCT_TO_AMOUNT_DISTANCE = 5;
  final static int FONT_SIZE = 30;
  final static ImageIcon INCREASE = new ImageIcon("Images/Increase.png");
  final static ImageIcon DECREASE = new ImageIcon("Images/Decrease.png");
  final static Font FONT = new Font("times new roman", Font.PLAIN, FONT_SIZE);
  final static int PRODUCTS_MARGIN = INCREASE.getIconHeight() + DECREASE.getIconHeight() + 10;
  final static int PRODUCT_WIDTH = 450; //eyeballing :)
  final static Color BACKGROUND_COLOR = new Color(0,0,0,120); // seethrough background that has a grey-ish tint, thereby 
                                                              // making what is behind the backgound slightly greyed out
  public SelectedProductsPopup() {  
    setBackground(BACKGROUND_COLOR);
    setLayout(new BorderLayout());

    SpringLayout productsLayout = new SpringLayout();
    JPanel productsPanel = new JPanel(); 

    productsPanel.setLayout(productsLayout);
    productsPanel.setBackground(BACKGROUND_COLOR);

    CreateProductLabels(productsPanel, productsLayout, HighlightManager.Size());

    JScrollPane scrollPane = new JScrollPane(productsPanel);
    scrollPane.getViewport().setBackground(BACKGROUND_COLOR);
    scrollPane.setBackground(new Color(0,0,0,0)); //has to be completely invisible

    JPanel buttonPanel = CreateButtons();
    buttonPanel.setBackground(BACKGROUND_COLOR);
    
    add(scrollPane, BorderLayout.CENTER);
    add(buttonPanel, BorderLayout.SOUTH);

  }

  private void CreateProductLabels(JPanel productsPanel, SpringLayout productsLayout, Integer amount){

    if(amount < 1) { // i.e. no products selected
      JLabel warningText = new JLabel();
      warningText.setText("Add products using the 'highlight button' buttons on the left side of the home page");
      warningText.setFont(new Font("times new roman", Font.BOLD, FONT_SIZE));
      warningText.setForeground(Color.WHITE);

      productsLayout.putConstraint(SpringLayout.WEST, warningText, FIRST_PRODUCT_X_AXIS, SpringLayout.WEST, productsPanel);
      productsLayout.putConstraint(SpringLayout.NORTH, warningText, FIRST_PRODUCT_Y_AXIS, SpringLayout.NORTH, productsPanel);

      productsPanel.setLayout(new BorderLayout());
      productsPanel.add(warningText, BorderLayout.NORTH);
      return;
    }

    JTextField[] productsArr = new JTextField[amount];
    String[] productIds = HighlightManager.GetProducts();
    
    int offset = 0;

    for(int number = 0; number < amount; number += 5) {

      productsArr[number] = new JTextField(productIds[number], PRODUCT_TEXTFIELD_COLUMNS);

      productsArr[number].setEditable(false);
      productsArr[number].setFont(FONT);

      productsLayout.putConstraint(SpringLayout.WEST, productsArr[number], FIRST_PRODUCT_X_AXIS + offset, SpringLayout.WEST, productsPanel);
      productsLayout.putConstraint(SpringLayout.NORTH, productsArr[number], FIRST_PRODUCT_Y_AXIS, SpringLayout.NORTH, productsPanel);

      productsPanel.add(productsArr[number]);
         
      int i; //makes sure that the correct amount of labels are created, and that there are no more than five rows at a time
      if (amount - number < 5) {
        i = amount - number;
      } else {
        i = 5;
      }

      for (int row = 1; row < i; row++) {
      
        productsArr[number + row] = new JTextField(productIds[number + row], PRODUCT_TEXTFIELD_COLUMNS);
      
        productsArr[number + row].setEditable(false);
        productsArr[number + row].setFont(FONT);

        productsLayout.putConstraint(SpringLayout.WEST, productsArr[number + row], FIRST_PRODUCT_X_AXIS + offset, SpringLayout.WEST, productsPanel);
        productsLayout.putConstraint(SpringLayout.NORTH, productsArr[number + row], PRODUCTS_MARGIN, SpringLayout.SOUTH, productsArr[number + row-1]);
      
        productsPanel.add(productsArr[number + row]);
      }
      offset += PRODUCT_WIDTH; //next column
    }
    CreateProductButtons(productsPanel, productsLayout, productsArr, amount);
    CreateProductAmounts(productsPanel, productsLayout, productsArr, amount);
    
  }

  private void CreateProductButtons(JPanel productsPanel, SpringLayout productsLayout, JTextField[] productsArr, Integer amount){
  
    JButton[] removeProductButtonArr = new JButton[amount];

    for(int number = 0; number < amount; number++){
      final int i = number;// used to make number effectively final. needed for line 14 of this function/class/whatever
      removeProductButtonArr[number] = new JButton("X");
      removeProductButtonArr[number].setForeground(Color.RED);
      
      productsLayout.putConstraint(SpringLayout.WEST, removeProductButtonArr[number], 0, SpringLayout.WEST, productsArr[number]);
      productsLayout.putConstraint(SpringLayout.SOUTH, removeProductButtonArr[number], 0, SpringLayout.NORTH, productsArr[number]); // the 0 is used to keep the button,
                                                                                                                                    // paralel with the textfield for the id.
      removeProductButtonArr[number].addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
          HighlightManager.RemoveProduct(productsArr[i].getText());

          PopupManager.Hide(Popups.SelectedProduct);

          PageSwitcher.switchPage(Main.currentPage);

          PopupManager.Show(Popups.SelectedProduct);
          }
      });

      productsPanel.add(removeProductButtonArr[number]);
    }

    JButton[] detailProductButtonArr = new JButton[amount];

    for(int number = 0; number < amount; number++){
      final int i = number;// used to make number effectively final. needed for line 14 of this function/class/whatever
      detailProductButtonArr[number] = new JButton("#");
      detailProductButtonArr[number].setForeground(Color.BLACK);
      
      productsLayout.putConstraint(SpringLayout.WEST, detailProductButtonArr[number], 3, SpringLayout.EAST, removeProductButtonArr[number]);
      productsLayout.putConstraint(SpringLayout.SOUTH, detailProductButtonArr[number], 0, SpringLayout.NORTH, productsArr[number]); // the 0 is used to keep the button,
                                                                                                                                    // paralel with the textfield for the id.
      detailProductButtonArr[number].addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
          String stringId = productsArr[i].getText().toString();
          int intId = IdLinker.idMap.get(stringId);

          PopupManager.Hide(Popups.SelectedProduct);

          PageSwitcher.switchPage(Pages.PRODUCT_DETAILS, intId);
        }
      });

      productsPanel.add(detailProductButtonArr[number]);
    }
  }

  private void CreateProductAmounts(JPanel productsPanel, SpringLayout productsLayout, JTextField[] productsArr, Integer amount){

    JLabel[] productsAmountIncreaseArr = new JLabel[amount];    //  A
    IntTextField[] productsAmountArr = new IntTextField[amount];// [ ] //visualisation
    JLabel[] productsAmountDecreaseArr = new JLabel[amount];    //  V
        
    for(int number = 0; number < amount; number++){
      final int n = number; //same number as number, used to make number effectively final

      productsAmountArr[number] = new IntTextField("0"); 

      productsAmountArr[number].setColumns(PRODUCT_AMOUNT_TEXTFIELD_COLUMNS);
      productsAmountArr[number].setText(Integer.toString(HighlightManager.GetAmount(productsArr[number].getText())));
      productsAmountArr[number].setFont(FONT);

      productsAmountArr[number].addKeyListener(new KeyAdapter() {
        public void keyReleased(KeyEvent e) {
          HighlightManager.AddProduct(productsArr[n].getText(), Integer.parseInt(productsAmountArr[n].getText()));
        }
      });

      productsLayout.putConstraint(SpringLayout.WEST, productsAmountArr[number], PRODUCT_TO_AMOUNT_DISTANCE, SpringLayout.EAST, productsArr[number]);
      productsLayout.putConstraint(SpringLayout.NORTH, productsAmountArr[number], 0, SpringLayout.NORTH, productsArr[number]); // the 0 is used to keep the textfield for the amount,
                                                                                                                               // paralel with the textfield for the id.
      productsAmountIncreaseArr[number] = new JLabel(INCREASE); 

      productsLayout.putConstraint(SpringLayout.WEST, productsAmountIncreaseArr[number], PRODUCT_TO_AMOUNT_DISTANCE, SpringLayout.EAST, productsArr[number]);
      productsLayout.putConstraint(SpringLayout.SOUTH, productsAmountIncreaseArr[number], 2, SpringLayout.NORTH, productsAmountArr[number]); 
                                                                      
      productsAmountIncreaseArr[number].addMouseListener(new MouseAdapter() {
      public void mouseClicked(MouseEvent e) {
          IncreaseFunction(productsAmountArr[n], productsArr[n]);
        }
      });

      productsAmountDecreaseArr[number] = new JLabel(DECREASE); 

      productsLayout.putConstraint(SpringLayout.WEST, productsAmountDecreaseArr[number], PRODUCT_TO_AMOUNT_DISTANCE, SpringLayout.EAST, productsArr[number]);
      productsLayout.putConstraint(SpringLayout.NORTH, productsAmountDecreaseArr[number], 2, SpringLayout.SOUTH, productsAmountArr[number]); 
      
      productsAmountDecreaseArr[number].addMouseListener(new MouseAdapter() {
      
        public void mouseClicked(MouseEvent e) {
          DecreaseFunction(productsAmountArr[n], productsArr[n]);
        }

      });
      productsPanel.add(productsAmountArr[number]);
      productsPanel.add(productsAmountIncreaseArr[number]);
      productsPanel.add(productsAmountDecreaseArr[number]);

    }

      // does not work, array seems to not like to work when longer than 1 entry.
      /*
      Double x = productsAmountArr[HighlightManager.Size() - 1].getBounds(new Rectangle()).getX();
      Double width = productsAmountArr[HighlightManager.Size() - 1].getBounds(new Rectangle()).getWidth();
      Double totalWidth = x + width;
      */
      //currently eyeballing the width and height of the scrollable, better solutions welcome :)
      int width = ((amount/5) + 1) * PRODUCT_WIDTH + FIRST_PRODUCT_X_AXIS;
      int height = 730; //currently magic numbers, all dynamic functions tried returns bad numbers. so this is a "lappe løsning".

      productsPanel.setPreferredSize(new Dimension(width, height));

           
  }

  private void IncreaseFunction(IntTextField productsAmountArr, JTextField productsArr){
    Integer text = Integer.parseInt(productsAmountArr.getText());
    text++;
    HighlightManager.AddProduct(productsArr.getText(), text);
    productsAmountArr.setText(Integer.toString(HighlightManager.GetAmount(productsArr.getText())));
  }

  private void DecreaseFunction(IntTextField productsAmountArr, JTextField productsArr){
    Integer text = Integer.parseInt(productsAmountArr.getText());
    if (text > 0) text--;
    HighlightManager.AddProduct(productsArr.getText(), text);
    productsAmountArr.setText(Integer.toString(HighlightManager.GetAmount(productsArr.getText())));
  }

  private JPanel CreateButtons(){
    JPanel buttonPanel = new JPanel();

    JButton returnButton = new JButton("Return");
    returnButton.addMouseListener(new MouseAdapter() {
      
      public void mouseClicked(MouseEvent e) {
        PopupManager.Hide(Popups.SelectedProduct);
      }

    });

    JButton costumerButton = new JButton("Add to customer order");
    costumerButton.addMouseListener(new MouseAdapter() {
      
      public void mouseClicked(MouseEvent e) {

        //Add highighlighted products and amounts to new/ongoing customer order
        HashMap<Integer, Integer> productsAmountMap = new HashMap<Integer, Integer>();
        String[] stringIds= HighlightManager.GetProducts();
        for(int i = 0; i < stringIds.length; i++){
          productsAmountMap.put(
            HighlightManager.ToIntId(stringIds[i]), 
            HighlightManager.GetAmount(stringIds[i])
          );
        }
        //UpdateOngoingCustomerOrderFunction(hashMap);

        PageSwitcher.switchPage(Pages.CUSTOMER_ORDERS);
      }

    });

    JButton supplierButton = new JButton("Add to supplier order");
    supplierButton.addMouseListener(new MouseAdapter() {
      
      public void mouseClicked(MouseEvent e) {

        //Add highighlighted products and amounts to new/ongoing supplier order
        HashMap<Integer, Integer> productsAmountMap = new HashMap<Integer, Integer>();
        String[] stringIds= HighlightManager.GetProducts();
        for(int i = 0; i < stringIds.length; i++){
          productsAmountMap.put(
            HighlightManager.ToIntId(stringIds[i]), 
            HighlightManager.GetAmount(stringIds[i])
          );
        }
        //UpdateOngoingSupplierOrderFunction(productsAmountMap);

        PageSwitcher.switchPage(Pages.SUPPLIER_ORDERS);
      }

    });

    buttonPanel.add(costumerButton);
    buttonPanel.add(returnButton);
    buttonPanel.add(supplierButton);

    return buttonPanel;
  }

}
