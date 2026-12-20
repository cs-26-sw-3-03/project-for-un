import java.awt.*;
import java.util.*;
import java.util.List;

import javax.swing.*;
import javax.swing.table.*;
public class OrderPageTableModel<O extends Order> extends AbstractTableModel {    
    protected List<O> orders;
    
    protected static final int STATUS_COLUMN = 0;
    protected static final int ID_COLUMN = 1;
    protected static final int ORDER_DATE_COLUMN = 2;
    
    protected static final int COLUMN_COUNT = 3;

    public OrderPageTableModel(List<O> orders) {
        this.orders = orders;
    }
    
    public int getRowCount() {
        return orders.size();
    }
    
    public int getColumnCount() {
        return COLUMN_COUNT;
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
            default:
                return "";
        }
    }
}
