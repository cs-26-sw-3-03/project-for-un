import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.*;
public abstract class OrderPageTable() extends JTable {

    private AbstractTableModel tableModel;
    private int highlightedRow;
    private ArrayList<Order> orders;
    
    private static final int STATUS_COLUMN = 0;
    private static final int ID_COLUMN = 1;
    private static final int ORDER_DATE_COLUMN = 2;
    private static final int DELIVERY_DATE_COLUMN = 3;

    protected OrderPage(String[] newOrderColumns, String[] oldOrderColumns) {
        orders = fetchOrders()
    
        tableModel = new AbstractTableModel {
            public int getRowCount() {
                orders.length()
            }
            
            public int getColumnCount() {
                return 4;
            }
            
            public Object GetValueAt(int row, int column) {
                Order o = orders.get(row);
                switch(column) {
                    case STATUS_COLUMN:
                        return o.GetStatus();
                    case ID_COLUM:
                        return o.GetId() == null ? "" : o.GetId();
                    case ORDER_DATE_COLUMN:
                        return o.GetDate() == null ? "" : o.GetDate();
                    case DELIVERY_DATE_COLUMN:
                        return o.GetDeliveryDate() == null ? "" : o.GetDeliveryDate();
                }
            }
            
            public String getColumnName(int column) {
                switch(column) {
                    case STATUS_COLUMN:
                        return "Status";
                    case ID_COLUM:
                        return "ID";
                    case ORDER_DATE_COLUMN:
                        return "Ordredato";
                    case DELIVERY_DATE_COLUMN:
                        return "Leveringsdato";
                }
            }
        }

        super(tableModel);

        loadOldOrders();

    }
    
    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component cell = super.prepareRenderer(renderer, row, column);
        if (!isRowSelected(row)) {
            boolean isNew = row == highlightedRow;
            cell.setBackground(isNew ? new Color(200, 240, 200) : getBackground());
        }
        return cell;
    }

    protected JTable getOldOrderTable()             { return oldOrderTable; }

    protected abstract List<? extends Order> fetchOrders() throws SQLException;
}
