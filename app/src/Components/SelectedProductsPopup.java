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
  final static int PRODUCT_TEXTFIELD_COLUMNS = 10;
  final static int PRODUCT_AMOUNT_TEXTFIELD_COLUMNS = 2;
  final static int PRODUCT_TO_AMOUNT_DISTANCE = 5;
  final static int FONT_SIZE = 30;
  final static int ROW_AMOUNT = 5;
  final static ImageIcon INCREASE = new ImageIcon("Images/Increase.png");
  final static ImageIcon DECREASE = new ImageIcon("Images/Decrease.png");
  final static Font PRODUCT_FONT = new Font("times new roman", Font.PLAIN, FONT_SIZE);
  final static Font BUTTON_FONT = new Font("Calibri", Font.BOLD, FONT_SIZE/2);
  final static int PRODUCTS_MARGIN = INCREASE.getIconHeight() + DECREASE.getIconHeight() + 10;
  final static int PRODUCT_WIDTH = PRODUCT_TEXTFIELD_COLUMNS * FONT_SIZE; //eyeballing :) //width *should* work based on font size and textfield column amount, hopefully.
  final static Dimension PRODUCT_BUTTON_DIMENSION = new Dimension(FONT_SIZE, FONT_SIZE/2 + 5); //unbelievably sketchy, but who cares :)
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

    JPanel buttonPanel = CreateButtonPanel();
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

    for(int i = 0; i < amount; i += ROW_AMOUNT) {

      productsArr[i] = new JTextField(productIds[i], PRODUCT_TEXTFIELD_COLUMNS);

      productsArr[i].setEditable(false);
      productsArr[i].setFont(PRODUCT_FONT);

      productsLayout.putConstraint(SpringLayout.WEST, productsArr[i], FIRST_PRODUCT_X_AXIS + offset, SpringLayout.WEST, productsPanel);
      productsLayout.putConstraint(SpringLayout.NORTH, productsArr[i], FIRST_PRODUCT_Y_AXIS, SpringLayout.NORTH, productsPanel);

      productsPanel.add(productsArr[i]);
         
      int lastProductInColumn; //makes sure that the correct amount of labels are created, and that there are no more than five rows at a time
      if (amount - i < ROW_AMOUNT) {
        lastProductInColumn = amount - i;
      } else {
        lastProductInColumn = ROW_AMOUNT;
      }

      for (int row = 1; row < lastProductInColumn; row++) {
      
        productsArr[i + row] = new JTextField(productIds[i + row], PRODUCT_TEXTFIELD_COLUMNS);
      
        productsArr[i + row].setEditable(false);
        productsArr[i + row].setFont(PRODUCT_FONT);

        productsLayout.putConstraint(SpringLayout.WEST, productsArr[i + row], FIRST_PRODUCT_X_AXIS + offset, SpringLayout.WEST, productsPanel);
        productsLayout.putConstraint(SpringLayout.NORTH, productsArr[i + row], PRODUCTS_MARGIN, SpringLayout.SOUTH, productsArr[i + row-1]);
      
        productsPanel.add(productsArr[i + row]);
      }
      offset += PRODUCT_WIDTH; //next column
    }
    CreateProductButtons(productsPanel, productsLayout, productsArr);
    CreateProductAmounts(productsPanel, productsLayout, productsArr);
    
  }

  private void CreateProductButtons(JPanel productsPanel, SpringLayout productsLayout, JTextField[] productsArr){
  
    for(int number = 0; number < productsArr.length; number++){
      final int i = number;// used to make number effectively final. needed for line 12 and line 30 of this function
      JButton removeProductButton = new JButton("X");
      removeProductButton.setForeground(Color.RED);
      removeProductButton.setFont(BUTTON_FONT);
      removeProductButton.setPreferredSize(PRODUCT_BUTTON_DIMENSION);
      removeProductButton.setMargin(new Insets(0,0,0,0));
      
      productsLayout.putConstraint(SpringLayout.WEST, removeProductButton, 0, SpringLayout.WEST, productsArr[number]);
      productsLayout.putConstraint(SpringLayout.SOUTH, removeProductButton, 0, SpringLayout.NORTH, productsArr[number]); // the 0 is used to keep the button,
                                                                                                                         // paralel with the textfield for the id.
      removeProductButton.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
          HighlightManager.RemoveProduct(productsArr[i].getText());

          PopupManager.Hide(Popups.SelectedProduct);

          if(Main.currentPage == Pages.HOME_PAGE) PageSwitcher.switchPage(Main.currentPage);  //reloads homepage to avoid highlighted products being 
                                                                                              //different in Homepage compared to the popup.
          PopupManager.Show(Popups.SelectedProduct);
          }
      });

      JButton detailProductButton = new JButton("#");
      detailProductButton.setForeground(Color.BLACK);
      detailProductButton.setFont(BUTTON_FONT);
      detailProductButton.setPreferredSize(PRODUCT_BUTTON_DIMENSION);
      detailProductButton.setMargin(new Insets(0,0,0,0));
      
      productsLayout.putConstraint(SpringLayout.WEST, detailProductButton, 3, SpringLayout.EAST, removeProductButton);
      productsLayout.putConstraint(SpringLayout.SOUTH, detailProductButton, 0, SpringLayout.NORTH, productsArr[number]); // the 0 is used to keep the button,
                                                                                                                         // paralel with the textfield for the id.
      detailProductButton.addMouseListener(new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
          String stringId = productsArr[i].getText().toString();
          int intId = IdLinker.idMap.get(stringId);

          PopupManager.Hide(Popups.SelectedProduct);

          PageSwitcher.switchPage(Pages.PRODUCT_DETAILS, intId);
        }
      });
      
      productsPanel.add(removeProductButton);
      productsPanel.add(detailProductButton);
    }
  }

  /* CreateProductAmounts
  Takes the Jpanel, Layout and products as inputs.
  Gives each product a IntTextField showing the current amount, and icons to decrease/increase it.
  */
  private void CreateProductAmounts(JPanel productsPanel, SpringLayout productsLayout, JTextField[] productsArr){
        
    for(int number = 0; number < productsArr.length; number++){
      final int i = number; //same number as number, used to make number effectively final

        //Amount textfield
      IntTextField productsAmount = new IntTextField("0"); 

      productsAmount.setColumns(PRODUCT_AMOUNT_TEXTFIELD_COLUMNS);
      productsAmount.setText(Integer.toString(HighlightManager.GetAmount(productsArr[number].getText())));
      productsAmount.setFont(PRODUCT_FONT);

      productsAmount.addKeyListener(new KeyAdapter() {
        public void keyReleased(KeyEvent e) {
          HighlightManager.AddProduct(productsArr[i].getText(), Integer.parseInt(productsAmount.getText()));
        }
      });

      productsLayout.putConstraint(SpringLayout.WEST, productsAmount, PRODUCT_TO_AMOUNT_DISTANCE, SpringLayout.EAST, productsArr[number]);
      productsLayout.putConstraint(SpringLayout.NORTH, productsAmount, 0, SpringLayout.NORTH, productsArr[number]); // the 0 is used to keep the textfield for the amount,
                                                                                                                               // paralel with the textfield for the id.
        //Increase icon
      JLabel productsAmountIncrease = new JLabel(INCREASE); 

      productsLayout.putConstraint(SpringLayout.WEST, productsAmountIncrease, PRODUCT_TO_AMOUNT_DISTANCE, SpringLayout.EAST, productsArr[number]);
      productsLayout.putConstraint(SpringLayout.SOUTH, productsAmountIncrease, 2, SpringLayout.NORTH, productsAmount); 
                                                                      
      productsAmountIncrease.addMouseListener(new MouseAdapter() {
      public void mouseClicked(MouseEvent e) {
          IncreaseProductCount(productsAmount, productsArr[i]);
        }
      });

        //Decrease icon
      JLabel productsAmountDecrease = new JLabel(DECREASE); 

      productsLayout.putConstraint(SpringLayout.WEST, productsAmountDecrease, PRODUCT_TO_AMOUNT_DISTANCE, SpringLayout.EAST, productsArr[number]);
      productsLayout.putConstraint(SpringLayout.NORTH, productsAmountDecrease, 2, SpringLayout.SOUTH, productsAmount); 
      
      productsAmountDecrease.addMouseListener(new MouseAdapter() {
      
        public void mouseClicked(MouseEvent e) {
          DecreaseProductCount(productsAmount, productsArr[i]);
        }

      });

      productsPanel.add(productsAmount);
      productsPanel.add(productsAmountIncrease);
      productsPanel.add(productsAmountDecrease);

    }

      // does not work, array seems to not like to work when longer than 1 entry.
      /*
      Double x = productsAmountArr[HighlightManager.Size() - 1].getBounds(new Rectangle()).getX();
      Double width = productsAmountArr[HighlightManager.Size() - 1].getBounds(new Rectangle()).getWidth();
      Double totalWidth = x + width;
      */
      //currently eyeballing the width and height of the scrollable, better solutions welcome :)
      int width = ((productsArr.length/ROW_AMOUNT) + 1) * PRODUCT_WIDTH + FIRST_PRODUCT_X_AXIS;
      int height = 730; //currently magic numbers, all dynamic functions tried returns bad numbers. so this is a "lappe løsning".

      productsPanel.setPreferredSize(new Dimension(width, height));

           
  }

  private void IncreaseProductCount(IntTextField productsAmount, JTextField productsArr){
    int count = Integer.parseInt(productsAmount.getText());
    count++;
    HighlightManager.AddProduct(productsArr.getText(), count);
    productsAmount.setText(Integer.toString(HighlightManager.GetAmount(productsArr.getText())));
  }

  private void DecreaseProductCount(IntTextField productsAmount, JTextField productsArr){
    int count = Integer.parseInt(productsAmount.getText());
    if (count > 0) count--;
    HighlightManager.AddProduct(productsArr.getText(), count);
    productsAmount.setText(Integer.toString(HighlightManager.GetAmount(productsArr.getText())));
  }

  private JPanel CreateButtonPanel(){
    JPanel buttonPanel = new JPanel();

    JButton returnButton = new JButton("Tilbage");
    returnButton.addMouseListener(new MouseAdapter() {
      
      public void mouseClicked(MouseEvent e) {
        PopupManager.Hide(Popups.SelectedProduct);
      }

    });

    JButton costumerButton = new JButton("Tilføj til kunde ordre");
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

    JButton supplierButton = new JButton("Tilføj til fabriks ordre");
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