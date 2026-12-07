import java.awt.*;
import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.event.*;
import java.util.Arrays;
import javax.swing.table.*;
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
  
  //Columns like details and highlight
  static final int LEFT_COL_COUNT = 1;
  static final int RIGHT_COL_COUNT = 1;
  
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
  
  
  private TableHeaderRenderer[] headerRenderers;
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
      Attribute.COMMENTS,
      Attribute.ID,
      Attribute.COUNT
    );
    config.ShowCollection(attributeList);
    config.Sort(Attribute.COUNT, false);
    FilterManager.GetInstance().SetPreset(config);
    FilterManager.GetInstance().SavePreset();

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
      public int getColumnCount() {return LEFT_COL_COUNT + attributeList.size() + RIGHT_COL_COUNT;}
      public int getRowCount() {return rowCount;}
      
      public boolean isCellEditable(int row, int col) {
        return col == 0 || col == LEFT_COL_COUNT + attributeList.size()
            || ((attributeList.get(col - 1) != Attribute.ID)
            && AttributeDescriber.TypeOf(attributeList.get(col - LEFT_COL_COUNT)) != Type.IMAGE);
      }
      
      public String getColumnName(int col) {
        if(col == 0)
          return "Marker";
        if(col > attributeList.size())
          return "Detaljer";
        return AttributeDescriber.DkNameOf(attributeList.get(col - LEFT_COL_COUNT));
      }
      
      public Class getColumnClass(int col) {
        if(col == 0) //Highlight
          return String.class;
        if(col > attributeList.size()) //Details
          return Integer.class; //IntId
        if(AttributeDescriber.TypeOf(attributeList.get(col - LEFT_COL_COUNT)) == Type.IMAGE)
          return Integer.class; //temp
        return String.class;
      }
      
      public Object getValueAt(int row, int col) {
        if(col == 0)
          return selects[row];
        if(col > attributeList.size())
          return products[row].GetId();
        return products[row].GetObject(attributeList.get(col - LEFT_COL_COUNT));
      }
      
      public void setValueAt(Object value, int row, int col) {
        if(col == 0) { //Highlight
          selects[row] = value == null ? null : (Integer) value;
          return;
        }
        if(col > attributeList.size()) //Details
          return;
        
        Attribute a = attributeList.get(col - LEFT_COL_COUNT);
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
    TableColumn detailsColumn = table.getColumnModel().getColumn(LEFT_COL_COUNT + attributeList.size());
    
    headerRenderers = new TableHeaderRenderer[dataModel.getColumnCount()];
    
    TableHighlight tableHighlight = new TableHighlight();
    highlightColumn.setCellRenderer(tableHighlight);
    highlightColumn.setCellEditor(tableHighlight);
    TableHeaderRenderer highlightHeaderRenderer = new TableHeaderRenderer(null);
    highlightColumn.setHeaderRenderer(highlightHeaderRenderer);
    headerRenderers[0] = highlightHeaderRenderer;
    highlightColumn.setMaxWidth(100);
    
    TableDetails tableDetails = new TableDetails();
    detailsColumn.setCellRenderer(tableDetails);
    detailsColumn.setCellEditor(tableDetails);
    TableHeaderRenderer detailsHeaderRenderer = new TableHeaderRenderer(null);
    detailsColumn.setHeaderRenderer(detailsHeaderRenderer);
    headerRenderers[headerRenderers.length - 1] = detailsHeaderRenderer;
    detailsColumn.setMaxWidth(70);
    
    for(int i = 1; i <= attributeList.size(); i++) {
      TableHeaderRenderer headerRenderer = new TableHeaderRenderer(attributeList.get(i - LEFT_COL_COUNT));
      table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
      headerRenderers[i] = headerRenderer;
    }
    
    table.setRowHeight(ROW_HEIGHT);

    return table;
  }


  private JPanel CreateTableHeader(JTable table) {
    JPanel tableHeaderPanel = new JPanel(new BorderLayout());
  
    JTableHeader tableHeader = table.getTableHeader();
    tableHeader.addMouseListener(new MouseListener() {
      public void mouseEntered(MouseEvent e) {}

      public void mouseExited(MouseEvent e) {
        int columnIndex = table.columnAtPoint(e.getPoint());
        if(headerRenderers[columnIndex].MouseExit());
          tableHeader.repaint();
      }

      public void mousePressed(MouseEvent e) {
        int columnIndex = table.columnAtPoint(e.getPoint());
        if(headerRenderers[columnIndex].MousePress());
          tableHeader.repaint();
      }

      public void mouseReleased(MouseEvent e) {
        int columnIndex = table.columnAtPoint(e.getPoint());
        if(headerRenderers[columnIndex].MouseRelease());
          tableHeader.repaint();
      }

      public void mouseClicked(MouseEvent e) {
        if(FilterBox.GetInstance() == null) {
          int columnIndex = table.columnAtPoint(e.getPoint());
          if(columnIndex < LEFT_COL_COUNT || columnIndex >= LEFT_COL_COUNT + table.getColumnCount())
            return;
          QueryConfig config = FilterManager.GetInstance().GetCurrentPreset();
          Attribute columnAttribute = config.GetShow(columnIndex - LEFT_COL_COUNT);
          if(config.HasSorting(columnAttribute))
            config.Sort(columnAttribute, !config.IsAscending(columnAttribute));
          else
            config.Sort(columnAttribute, true);
        }
      }
    });
    
    tableHeader.addMouseMotionListener(new MouseMotionListener() {
      private int previousColumnIndex = -1;
      
      public void mouseDragged(MouseEvent e) {}
      public void mouseMoved(MouseEvent e) {
        if(FilterBox.GetInstance() != null) {
          boolean changeMade = false;
          
          int columnIndex = table.columnAtPoint(e.getPoint());
          if(columnIndex != previousColumnIndex && previousColumnIndex != -1)
            changeMade = headerRenderers[previousColumnIndex].MouseExit();
          previousColumnIndex = columnIndex;
          
          changeMade = changeMade || headerRenderers[columnIndex].MouseEnter();
          
          if(changeMade)
            tableHeader.repaint();
        }
      }
    });
    
    tableHeaderPanel.add(tableHeader);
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
