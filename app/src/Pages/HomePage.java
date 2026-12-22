import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.table.*;
import java.util.*;
import java.math.BigDecimal;


public class HomePage extends JPanel {
  private static HomePage INSTANCE;
  
  private JPanel headerPanel;
  private JPanel mainPanel;
  
  private JPanel searchPanel;
  private JPanel tableHeaderPanel; //Top part of table with attribute names
  private JPanel tablePanel;
  private JScrollPane tableScrollPane;
  private JPanel highlightPanel;
  private JPanel detailPanel;
  
  
  // Singleton Instance methods:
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
  private final int SCROLL_UNIT_AMOUNT = 12;

  private HomePage() {
    setBackground(CustomTheme.GetColor("primær_baggrund"));
    setLayout(new BorderLayout());

//  tree visualisation of HomePage panels:
//                        -> searchPanel
//         -> headerPanel -> filterPanel
// HomePage
//        L-> mainPanel -> tableScrollPane -> tablePanel -> table
//                                        L-> tableHeader

    headerPanel = new JPanel(new BorderLayout());
    mainPanel = new JPanel(new BorderLayout());
      
    tablePanel = new JPanel(new BorderLayout());
    tableScrollPane = new JScrollPane(tablePanel);
    
          //dataTable//
    
    ReloadTablePanel();
    tableScrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_UNIT_AMOUNT);
    
    mainPanel.add(tableScrollPane, BorderLayout.CENTER);
    
    
          // Header panel (panel with filters) //
    ReloadFilterPanel();
    
    add(mainPanel, BorderLayout.CENTER);
    add(headerPanel, BorderLayout.NORTH);
  }
  
  // Removes existing and adds it again unless its null, then it makes a new.
  public void OpenTablePanel() {
    if(HomePageTable.GetInstance() != null)
      tablePanel.remove(HomePageTable.GetInstance());

    tablePanel.add(HomePageTable.MakeOrGetInstance(), BorderLayout.CENTER);
    tableScrollPane.setColumnHeaderView(HomePageTable.GetInstance().getTableHeader());
    Main.ReloadWindow();
  }
  
  // Removes existing and adds a new.
  public void ReloadTablePanel() {
    if(HomePageTable.GetInstance() != null)
      tablePanel.remove(HomePageTable.GetInstance());

    tablePanel.add(HomePageTable.MakeInstance(), BorderLayout.CENTER);
    tableScrollPane.setColumnHeaderView(HomePageTable.GetInstance().getTableHeader());
    Main.ReloadWindow();
  }
  
  // Sets the header view of the scroll pane (the thing not moving when scrolling up and down) to the table header of the table.
  public void ReloadTableHeader() {
    tableScrollPane.setColumnHeaderView(HomePageTable.GetInstance().getTableHeader());
    Main.ReloadWindow();
  }
  
  
  // Removes (potential) existing FilterPanelfrom headerPanel, then makes a new instance or gets an old one (if not deleted).
  public void OpenFilterPanel() {
    if(FilterPanel.GetInstance() != null)
      headerPanel.remove(FilterPanel.GetInstance());

    headerPanel.add(FilterPanel.MakeOrGetInstance(), BorderLayout.NORTH);
    Main.ReloadWindow();
  }
  
  // Removes (potential) existing FilterPanel from headerPanel, then adds it again (New instance)
  public void ReloadFilterPanel() {
    if(FilterPanel.GetInstance() != null)
      headerPanel.remove(FilterPanel.GetInstance());

    headerPanel.add(FilterPanel.MakeInstance(), BorderLayout.NORTH);
    Main.ReloadWindow();
  }
  
  public void RemoveFilterPanel() {
    if(FilterPanel.GetInstance() != null) {
      headerPanel.remove(FilterPanel.GetInstance());
      FilterPanel.DeleteInstance();
      Main.ReloadWindow();
    }
  }
  
  // shenanigans - 
  public void ToggleFilterPanel() {
    if(FilterPanel.GetInstance() != null)
      RemoveFilterPanel();
    else
      ReloadFilterPanel();
  }
}
