import java.awt.*;
import java.awt.event.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;

import javax.swing.*;
import javax.swing.table.*;
public class OrderPageTable<O extends Order> extends JTable {

    private AbstractTableModel tableModel;
    
    private Integer highlightedRow;
    private OrderQuerier<O> querier;
    private OrderPage<O> orderPage;
    private List<O> orders;
    
    private static final int STATUS_COLUMN = 0;
    private static final int ID_COLUMN = 1;
    private static final int ORDER_DATE_COLUMN = 2;
    private static final int DELIVERY_DATE_COLUMN = 3;

    public OrderPageTable(OrderQuerier<O> querier, O draftOrder, OrderPage<O> orderPage) {
        super();
        this.querier = querier;
        orders = FetchOrders();
        orders.add(0, draftOrder);
        this.orderPage = orderPage;
    
        AbstractTableModel tableModel = new AbstractTableModel() {
            public int getRowCount() {
                return orders.size();
            }
            
            public int getColumnCount() {
                return 4;
            }
            
            public Object getValueAt(int row, int column) {
                O o = orders.get(row);
                switch(column) {
                    case STATUS_COLUMN:
                        return o.GetStatus();
                    case ID_COLUMN:
                        return o.GetId() == null ? "" : o.GetId();
                    case ORDER_DATE_COLUMN:
                        return o.GetDate() == null ? "" : o.GetDate();
                    case DELIVERY_DATE_COLUMN:
                        return null; //o.GetDeliveryDate() == null ? "" : o.GetDeliveryDate();
                    default:
                        return null;
                }
            }
            
            public String getColumnName(int column) {
                String[] columnNames = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_ORDERS_COLUMN_NAMES);
                switch(column) {
                    case STATUS_COLUMN:
                        return columnNames[0]; // status
                    case ID_COLUMN:
                        return columnNames[1]; // ID
                    case ORDER_DATE_COLUMN:
                        return columnNames[2]; // Order Date
                    case DELIVERY_DATE_COLUMN:
                        return columnNames[3]; // Delivery Date
                    default:
                        return "";
                }
            }
        };

        setModel(tableModel);
        this.tableModel = tableModel;
        
        
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2)
                    orderPage.OpenOrder(orders.get(getSelectedRow()).GetId());
            }
        });
    }
    
    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component cell = super.prepareRenderer(renderer, row, column);
        if (!isRowSelected(row)) {
            boolean isNew = highlightedRow != null && row == highlightedRow;
            cell.setBackground(isNew ? new Color(200, 240, 200) : getBackground());
        }
        return cell;
    }

    private List<O> FetchOrders() {
        try {
            return querier.GetOrders();        
        }
        catch (SQLException e) {
            //Warn
            e.printStackTrace();
            return new ArrayList<O>();
        }
    }
    
    public void HighlightRow(Integer row) {
        highlightedRow = row;
    }
}
