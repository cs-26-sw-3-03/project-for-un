import javax.swing.*;
import java.awt.event.*;
import javax.swing.table.*;
import java.util.*;
import java.math.BigDecimal;


public class HomePageTable extends JTable {
    private static HomePageTable INSTANCE;
    //Currently the dimenstions of the application are set as static values.
    //If there in the future was a want to make these dynamically changeable during use,
    //then this should be changed.

    static final int ROW_HEIGHT = 30;
    //Columns like details and highlight
    static final int LEFT_COL_COUNT = 1;
    static final int RIGHT_COL_COUNT = 1;
    static final int DETAILS_COL_WIDTH = 70;
    static final int HIGHLIGHT_COL_WIDTH = 100;
    
    private TableHeaderRenderer[] headerRenderers;


    public static HomePageTable MakeInstance() {
        return INSTANCE = new HomePageTable();
    }
    
    public static void DeleteInstance() {
        INSTANCE = null;
    }
    
    public static HomePageTable GetInstance() {
        return INSTANCE;
    }
    
    public static HomePageTable MakeOrGetInstance() {
        if(INSTANCE == null)
            INSTANCE = new HomePageTable();
        return INSTANCE;
    }

    private HomePageTable() {   
        int rowCount = 0;
        try {
            rowCount = ProductQuerier.CountProducts();
        } catch (java.sql.SQLException e) {
            System.out.println(e);
            String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.HOMEPAGE_PRODUCTCOUNT_FAIL);
            ErrorManager.ShowError(errorMessage[0]);
        }


        // Getting products from db
        QueryConfig config = FilterManager.GetInstance().GetCurrentPreset();
        List<Attribute> attributeList = config.GetShowList();
        
         ArrayList<Product> products = new ArrayList<Product>();
        try {
            products = ProductQuerier.GetProducts(config);
        } catch (java.sql.SQLException e) {
            System.out.println(e);
            String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.HOMEPAGE_GETPRODUCTS_FAIL);
            ErrorManager.ShowError(errorMessage[0]);
        }
        
        
        rowCount = 0;
        for (Product p : products) {
            if (p == null) continue;
            rowCount++;
        }
        
        Integer[] selects = new Integer[products.size()];
        
        final ArrayList<Product> fProducts = products;
        final int fRowCount = rowCount;
        DefaultTableModel dataModel = new DefaultTableModel() {
            public int getColumnCount() {return LEFT_COL_COUNT + attributeList.size() + RIGHT_COL_COUNT;}
            public int getRowCount() {return fRowCount;}
            
            public boolean isCellEditable(int row, int col) {
                if(col == 0 || col == LEFT_COL_COUNT + attributeList.size())
                    return true;
                Attribute a = (attributeList.get(col - LEFT_COL_COUNT));
                if(a == null || a.equals(Attribute.ID) || AttributeDescriber.TypeOf(attributeList.get(col - LEFT_COL_COUNT)).equals(Type.IMAGE))
                    return false;
                return true;
            }
            
            public String getColumnName(int col) {
                String[] constantColumnNames = TranslateModule.GetTranslatedString(TranslateModule.Text.HOMEPAGE_CONSTANTCOLUMN_HEADER);
                if(col == 0)
                    return constantColumnNames[0];
                if(col == LEFT_COL_COUNT + attributeList.size() )
                    return constantColumnNames[1];
                Attribute a = attributeList.get(col - LEFT_COL_COUNT);
                return a == null ? "" : AttributeDescriber.NameOf(a);
            }
            
            public Class getColumnClass(int col) {
                if(col == 0) //Highlight
                    return String.class;
                if(col > attributeList.size()) //Details
                    return Integer.class; //IntId
                if(attributeList.get(col - LEFT_COL_COUNT) == null)
                    return String.class;
                if(AttributeDescriber.TypeOf(attributeList.get(col - LEFT_COL_COUNT)) == Type.BOOL)
                    return Boolean.class;
                if(AttributeDescriber.TypeOf(attributeList.get(col - LEFT_COL_COUNT)) == Type.IMAGE)
                    return Integer.class; //temp
                return String.class;
            }
            
            public Object getValueAt(int row, int col) {
                if(col == 0)
                    return selects[row];
                if(col > attributeList.size())
                    return fProducts.get(row).GetId();
                return fProducts.get(row).GetObject(attributeList.get(col - LEFT_COL_COUNT));
            }
            
            public void setValueAt(Object value, int row, int col) {
                if(col == 0) { //Highlight
                    selects[row] = value == null ? null : (Integer) value;
                    return;
                }
                if(col > attributeList.size()) //Details
                    return;
                
                Attribute a = attributeList.get(col - LEFT_COL_COUNT);
                Product p = fProducts.get(row);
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
        super(dataModel);
        
        
        TableColumn highlightColumn = getColumnModel().getColumn(0);
        TableColumn detailsColumn = getColumnModel().getColumn(LEFT_COL_COUNT + attributeList.size());
        
        headerRenderers = new TableHeaderRenderer[dataModel.getColumnCount()];
        
        TableHighlight tableHighlight = new TableHighlight();
        highlightColumn.setCellRenderer(tableHighlight);
        highlightColumn.setCellEditor(tableHighlight);
        TableHeaderRenderer highlightHeaderRenderer = new TableHeaderRenderer(null);
        highlightColumn.setHeaderRenderer(highlightHeaderRenderer);
        headerRenderers[0] = highlightHeaderRenderer;
        highlightColumn.setMaxWidth(HIGHLIGHT_COL_WIDTH);
        
        TableButton tableDetails = new TableButton("...", "primær", (e, table, row, column) -> {
            Integer id = (Integer) table.getValueAt(row, column);
            PageSwitcher.switchPage(Pages.PRODUCT_DETAILS, id);
        });
        detailsColumn.setCellRenderer(tableDetails);
        detailsColumn.setCellEditor(tableDetails);
        TableHeaderRenderer detailsHeaderRenderer = new TableHeaderRenderer(null);
        detailsColumn.setHeaderRenderer(detailsHeaderRenderer);
        headerRenderers[headerRenderers.length - 1] = detailsHeaderRenderer;
        detailsColumn.setMaxWidth(DETAILS_COL_WIDTH);
        
        for(int i = LEFT_COL_COUNT; i <= attributeList.size(); i++) {
            TableHeaderRenderer headerRenderer = new TableHeaderRenderer(attributeList.get(i - LEFT_COL_COUNT));
            getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
            headerRenderers[i] = headerRenderer;
        }
        
        setRowHeight(ROW_HEIGHT);
        
        
        
        
        
        JTableHeader tableHeader = getTableHeader();
        tableHeader.setReorderingAllowed(false);
        tableHeader.addMouseListener(new MouseListener() {
            public void mouseEntered(MouseEvent e) {}

            public void mouseExited(MouseEvent e) {
                int columnIndex = columnAtPoint(e.getPoint());
                if(columnIndex != -1 && headerRenderers[columnIndex].MouseExit());
                    tableHeader.repaint();
            }

            public void mousePressed(MouseEvent e) {
                int columnIndex = columnAtPoint(e.getPoint());
                if(columnIndex != -1 && headerRenderers[columnIndex].MousePress());
                    tableHeader.repaint();
            }

            public void mouseReleased(MouseEvent e) {
                int columnIndex = columnAtPoint(e.getPoint());
                if(columnIndex != -1 && headerRenderers[columnIndex].MouseRelease());
                    tableHeader.repaint();
            }

            public void mouseClicked(MouseEvent e) {
                int columnIndex = columnAtPoint(e.getPoint());
                if(columnIndex < LEFT_COL_COUNT || columnIndex >= LEFT_COL_COUNT + getColumnCount())
                    return;
                QueryConfig config = FilterManager.GetInstance().GetCurrentPreset();
                FilterBox filterBox = FilterBox.GetInstance();
                
                if(filterBox == null || filterBox.GetSelectedAttribute() == null) {
                    Attribute columnAttribute = config.GetShow(columnIndex - LEFT_COL_COUNT);
                    if(config.HasSorting(columnAttribute))
                        config.SetOnlySort(columnAttribute, !config.IsAscending(columnAttribute));
                    else
                        config.SetOnlySort(columnAttribute, true);
                    HomePage.GetInstance().ReloadTablePanel();
                }
                else if(filterBox.GetSelectedAttribute() != null) {
                    FilterManager.GetInstance().GetCurrentPreset().ShowAt(columnIndex - LEFT_COL_COUNT, filterBox.GetSelectedAttribute());
                    filterBox.StopAttributeHighlight();
                    HomePage.GetInstance().ReloadTablePanel();
                }
            }
        });
        
        tableHeader.addMouseMotionListener(new MouseMotionListener() {
            private int previousColumnIndex = -1;
            
            public void mouseDragged(MouseEvent e) {mouseMoved(e);}
            public void mouseMoved(MouseEvent e) {
                boolean changeMade = false;
                
                int columnIndex = columnAtPoint(e.getPoint());
                if(columnIndex != previousColumnIndex && previousColumnIndex != -1)
                    changeMade = headerRenderers[previousColumnIndex].MouseExit();
                previousColumnIndex = columnIndex;
                
                changeMade = changeMade || columnIndex == -1 || headerRenderers[columnIndex].MouseEnter();
                
                if(changeMade)
                    tableHeader.repaint();
            }
        });
    }
}
