import java.awt.*;
import javax.swing.*;
import java.awt.BorderLayout;
import javax.swing.table.DefaultTableModel;
import java.awt.event.*;
import java.util.Arrays;
import javax.swing.table.TableColumn;
import javax.swing.BoxLayout;
import java.util.EnumSet;
import java.util.List;
import java.math.BigDecimal;


public class HomePage extends JPanel {
  static HomePage INSTANCE;
  
  //Currently the dimenstions of the application are set as static values.
  //If there in the future was a want to make these dynamically changeable during use,
  //then this should be changed.

  //Width and Height are measurred in pixels on the screen.
  static final int ROW_HEIGHT = 30; //remove
  static final int HEADER_BUTTONS_HEIGHT = 50; //remove
  static final int TABLE_BUTTONS_WIDTH = 50; //remove
  static final int SCROLLBAR_WIDTH = 10;
  static final Dimension TABLE_BUTTONS_SIZE = new Dimension(TABLE_BUTTONS_WIDTH, ROW_HEIGHT); //remove
  static final int VIEWPORT_WIDTH = ((int)Math.round(Toolkit.getDefaultToolkit().getScreenSize().getWidth())
                - TABLE_BUTTONS_WIDTH*2 //both detail and highlight button
                - SCROLLBAR_WIDTH
                );

  static final int ID_COLUMN = 0; //remove
  
  
  private JPanel headerPanel;
  private JPanel mainPanel;
  
  private JPanel searchPanel;
  private JPanel tableHeaderPanel; //Top part of table with attribute names
  private JPanel tablePanel;
  private JScrollPane tableScrollPane;
  private JPanel highlightPanel;
  private JPanel detailPanel;
  
  
  public static HomePage MakeInstance() {
    return INSTANCE = new HomePage();
  }
  
  public static void DeleteInstance() {
    INSTANCE = null;
  }
  
  public static HomePage GetInstance() {
    return INSTANCE;
  }

  private int rowCount = 20;
  private int columnCount = 7;
  private HomePage() {
    setLayout(new BorderLayout());

    //----- dataTable part -----//
        
      //initialisation//
        //variables//

            //or some amount that updates automatically when the user scrolls down.

            //panels//

//  tree visualisation of HomePage panels:
//                        -> searchPanel
//         -> headerPanel -> filterPanel
// HomePage                                              -> highlightPanel
//        L-> mainPanel -> tableScrollPane -> tablePanel -> table
//                     |                                 -> detailPanel
//                     L-> tableHeaderPanel

    headerPanel = new JPanel(new BorderLayout());

    searchPanel = new JPanel(new BorderLayout());
    tableHeaderPanel = new JPanel(new BorderLayout());


    mainPanel = new JPanel(new BorderLayout());    

    tablePanel = new JPanel(new BorderLayout());
    highlightPanel = new JPanel(new BorderLayout());
    detailPanel = new JPanel(new BorderLayout());

    JScrollPane tableScrollpane = new JScrollPane(tablePanel);
    
    JPanel highlightPanel = new JPanel(new BorderLayout());

    JPanel detailPanel = new JPanel(new BorderLayout());

          //dataTable//

    JTable table = CreateDataTable();
    CreateHighlightButtons(highlightPanel, rowCount, table);
    CreateDetailButtons(detailPanel, rowCount, table);
    
    tablePanel.add(table, BorderLayout.CENTER);
    tablePanel.add(highlightPanel, BorderLayout.WEST);
    tablePanel.add(detailPanel, BorderLayout.EAST);
    tableScrollPane = new JScrollPane(tablePanel);
    tableScrollPane.getVerticalScrollBar().setUnitIncrement(12); 
    
    
    mainPanel.add(CreateTableHeader(table), BorderLayout.NORTH);
    mainPanel.add(tableScrollPane, BorderLayout.CENTER);
    
    
          //Header panel//
    CreateSearchPanel(searchPanel);
          
    headerPanel.add(searchPanel, BorderLayout.CENTER);
    OpenFilterPanel();
    
    add(mainPanel, BorderLayout.CENTER);
    add(headerPanel, BorderLayout.NORTH);
  }
  
  private JTable CreateDataTable() {
    try {
      int productCount = ProductQuerier.CountProducts();
      rowCount = productCount;
    } catch (java.sql.SQLException e) {
      System.out.println(e);
      return null;
    }


    // Getting products from db
    QueryConfig config = FilterManager.GetInstance().GetCurrentPreset();
    List<Attribute> attributeList = Arrays.asList(
      Attribute.ID,
      Attribute.NAME,
      Attribute.SIZE,
      Attribute.COUNT,
      Attribute.SELL_PRICE,
      Attribute.BUY_PRICE,
      Attribute.COMMENTS
    );
    config.ShowCollection(attributeList);

    Product[] products;
    try {
      products = ProductQuerier.GetProducts(config);
    } catch (java.sql.SQLException e) {
      System.out.println(e);
      return null;
    }

    for (Product p : products) {
      if (p == null) continue;
      IdLinker.idMap.put(p.GetObject(Attribute.ID).toString(), p.GetId());
    }
    
    Integer[] selects = new Integer[products.length];
    
    
    DefaultTableModel dataModel = new DefaultTableModel() {
      public int getColumnCount() {return 1 + attributeList.size() + 1;}
      public int getRowCount() {return rowCount;}
      public Object getValueAt(int row, int col) {
        if(col == 0) {
          return selects[row];
        }
        if(col > attributeList.size())
          return null;
        return products[row].GetObject(attributeList.get(col - 1));
      }
      
      public boolean isCellEditable(int row, int col) {
        return col == 0 || (col != 1 + attributeList.size()
            && attributeList.get(col - 1) != Attribute.ID)
            && AttributeDescriber.TypeOf(attributeList.get(col - 1)) != Type.IMAGE;
      }
      
      public String getColumnName(int col) {
        if(col == 0)
          return "Marker";
        if(col > attributeList.size())
          return "Detaljer";
        return AttributeDescriber.DkNameOf(attributeList.get(col - 1));
      }
      
      public Class getColumnClass(int col) {
        if(col == 0) //Highlight
          return String.class;
        if(col > attributeList.size()) //Details
          return Integer.class; //Has no values
        if(AttributeDescriber.TypeOf(attributeList.get(col - 1)) == Type.IMAGE)
          return Integer.class; //temp
        return String.class;
      }
      
      public void setValueAt(Object value, int row, int col) {
        if(col == 0) {
            selects[row] = value == null ? null : (Integer) value;
            return;
        }
        if(col > attributeList.size())
          return;
        Attribute a = attributeList.get(col - 1);
        Product p = products[row];
        switch(AttributeDescriber.TypeOf(a)) {
          case Type.INT:
            try {
              p.SetAttribute(a, Integer.parseInt((String) value));
            }
            catch (NumberFormatException e) {
              //Mark box red or something;
            }
            break;
          case Type.STRING:
            p.SetAttribute(a, (String) value);
            break;
          case Type.DECIMAL:
            try {
              p.SetAttribute(a, new BigDecimal((String)value));
            }
            catch (NumberFormatException e) {
              //Mark box red or something;
            }
            break;
          case Type.BOOL:
            p.SetAttribute(a, (Boolean)value);
            break;
          case Type.IMAGE:
            throw new IllegalArgumentException("Cannot set image from home page");
          case null:
            throw new NullPointerException();
        }
      }
    };
    JTable table = new JTable(dataModel);
    
    TableColumn highlightColumn = table.getColumnModel().getColumn(0);
    TableColumn detailsColumn = table.getColumnModel().getColumn(1 + attributeList.size());
    
    highlightColumn.setCellRenderer(new TableHighlight());
    highlightColumn.setCellEditor(new TableHighlight());
    detailsColumn.setCellRenderer(new TableHighlight());
    
    table.setRowHeight(ROW_HEIGHT);

    return table;
  }


  private void CreateHighlightButtons(JPanel highlightPanel, int rowCount, JTable table){
    highlightPanel.setLayout(new BoxLayout(highlightPanel, BoxLayout.Y_AXIS));

    for(int i = 0; i < rowCount; i++){
    
      final int row = i; 
    
      JLabel highlightButton = new JLabel("", SwingConstants.CENTER);
      highlightButton.setText(HighlightManager.HighlightGetProduct(row) != null ? "[X]" : "[  ]");
      

      highlightButton.setPreferredSize(TABLE_BUTTONS_SIZE);
      highlightButton.setMaximumSize(TABLE_BUTTONS_SIZE);
      highlightButton.setSize(TABLE_BUTTONS_SIZE);

      highlightPanel.add(highlightButton);

      highlightButton.addMouseListener(new ButtonListener(highlightButton, (e) -> {
        // Add to HighlightManager
        if (HighlightManager.HighlightGetProduct(row) != null)
          HighlightManager.HighlightRemoveProduct(row);
        else
          HighlightManager.HighlightAddProduct(row, table.getValueAt(row,ID_COLUMN));

        // Set Text
        highlightButton.setText(HighlightManager.HighlightGetProduct(row) != null ? "[X]" : "[  ]");

        // Debug?!?! ₍^ ⸝⸝> ·̫ <⸝⸝ ^₎  👅👅
        HighlightManager.HighlightProductsDebug();
      }));
    }
  }

  private void CreateDetailButtons(JPanel detailPanel, int rowCount, JTable table){
    detailPanel.setLayout(new BoxLayout(detailPanel, BoxLayout.Y_AXIS));

    for(int i = 0; i < rowCount; i++){
      final int row = i;
    
      JLabel detailButton = new JLabel("#", SwingConstants.CENTER);

      detailButton.setPreferredSize(TABLE_BUTTONS_SIZE);
      detailButton.setMaximumSize(TABLE_BUTTONS_SIZE);
      detailButton.setSize(TABLE_BUTTONS_SIZE);

      detailButton.addMouseListener(new ButtonListener(detailButton, (e) -> {
        String stringId = table.getValueAt(row, 0).toString();
        int intId = IdLinker.idMap.get(stringId);

        PageSwitcher.switchPage(Pages.PRODUCT_DETAILS, intId);
      }));

      detailPanel.add(detailButton);
    }
  }

  private JPanel CreateTableHeader(JTable table) {
    JPanel tableHeaderPanel = new JPanel() ;
    tableHeaderPanel.setLayout(new BoxLayout(tableHeaderPanel, BoxLayout.X_AXIS));

    tableHeaderPanel.add(new Box(BoxLayout.X_AXIS).createHorizontalStrut(TABLE_BUTTONS_WIDTH));
  
    //placeholder for invisioned implementation//
    //will be replaced with panels including: column name and a filter arrow//

    tableHeaderPanel.add(table.getTableHeader());

    tableHeaderPanel.add(new Box(BoxLayout.X_AXIS).createHorizontalStrut(SCROLLBAR_WIDTH));
    return tableHeaderPanel;
  }

  private void CreateSearchPanel(JPanel searchPanel){ //placeholder implementation
    searchPanel.add(new TextField("test",1), BorderLayout.NORTH);
  }
  
  
    public void OpenFilterPanel() {
    if(FilterPanel.GetInstance() != null)
      headerPanel.remove(FilterPanel.GetInstance());
    headerPanel.add(FilterPanel.MakeOrGetInstance(), BorderLayout.NORTH);
    Main.window.revalidate();
    Main.window.repaint();
  }
  
  public void ReloadFilterPanel() {
    if(FilterPanel.GetInstance() != null)
      headerPanel.remove(FilterPanel.GetInstance());
    headerPanel.add(FilterPanel.MakeInstance(), BorderLayout.NORTH);
    Main.window.revalidate();
    Main.window.repaint();
  }
  
  public void RemoveFilterPanel() {
    if(FilterPanel.GetInstance() != null) {
      headerPanel.remove(FilterPanel.GetInstance());
      FilterPanel.DeleteInstance();
      Main.window.revalidate();
      Main.window.repaint();
    }
  }
  
  public void ToggleFilterPanel() {
    if(FilterPanel.GetInstance() != null)
      RemoveFilterPanel();
    else
      ReloadFilterPanel();
  }
}
