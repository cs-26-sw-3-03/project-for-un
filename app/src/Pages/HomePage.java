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
  private final int SCROLL_UNIT_AMOUNT = 12;

  private HomePage() {
    setBackground(CustomTheme.GetColor("primær_baggrund"));
    setLayout(new BorderLayout());

//  tree visualisation of HomePage panels:
//                        -> searchPanel
//         -> headerPanel -> filterPanel
// HomePage
//        L-> mainPanel -> tableScrollPane -> tablePanel -> table
//                     L-> tableHeader

    headerPanel = new JPanel(new BorderLayout());
    mainPanel = new JPanel(new BorderLayout());
      
    tablePanel = new JPanel(new BorderLayout());
    JScrollPane tableScrollpane = new JScrollPane(tablePanel);
    
          //dataTable//
    
    ReloadTablePanel();
    tableScrollPane = new JScrollPane(tablePanel);
    tableScrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_UNIT_AMOUNT);
    
    mainPanel.add(tableScrollPane, BorderLayout.CENTER);
    
    
          //Header panel//
    ReloadFilterPanel();
    
    add(mainPanel, BorderLayout.CENTER);
    add(headerPanel, BorderLayout.NORTH);
  }
  
  public void OpenTablePanel() {
    if(HomePageTable.GetInstance() != null)
      tablePanel.remove(HomePageTable.GetInstance());
    tablePanel.add(HomePageTable.MakeOrGetInstance(), BorderLayout.CENTER);
    Main.window.revalidate();
    Main.window.repaint();
  }
  
  public void ReloadTablePanel() {
    if(HomePageTable.GetInstance() != null) {
      tablePanel.remove(HomePageTable.GetInstance());    
      Component header = ((BorderLayout)mainPanel.getLayout()).getLayoutComponent(BorderLayout.NORTH);
      if (header != null) {
        mainPanel.remove(header);
      }
    }
    tablePanel.add(HomePageTable.MakeInstance(), BorderLayout.CENTER);
    mainPanel.add(HomePageTable.GetInstance().getTableHeader(), BorderLayout.NORTH);
    Main.window.revalidate();
    Main.window.repaint();
  }
  
  public void ReloadTableHeader() {
    if(HomePageTable.GetInstance() != null) {
      Component header = ((BorderLayout)mainPanel.getLayout()).getLayoutComponent(BorderLayout.NORTH);
      if (header != null) {
        mainPanel.remove(header);
      }
      mainPanel.add(HomePageTable.GetInstance().getTableHeader(), BorderLayout.NORTH);
      Main.window.revalidate();
      Main.window.repaint();
    }
  }
  
  
  public void OpenFilterPanel() {
    if(FilterPanel.GetInstance() != null) {
      headerPanel.remove(FilterPanel.GetInstance());
      Component header = ((BorderLayout)mainPanel.getLayout()).getLayoutComponent(BorderLayout.NORTH);
      if (header != null) {
        mainPanel.remove(header);
      }
    }
    headerPanel.add(FilterPanel.MakeOrGetInstance(), BorderLayout.NORTH);
    mainPanel.add(HomePageTable.GetInstance().getTableHeader(), BorderLayout.NORTH);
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
