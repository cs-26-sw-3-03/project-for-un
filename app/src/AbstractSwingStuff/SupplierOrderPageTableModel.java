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
public class SupplierOrderPageTableModel extends OrderPageTableModel<SupplierOrder> {
    protected static final int DELIVERY_DATE_COLUMN = 3;

    public SupplierOrderPageTableModel(List<SupplierOrder> orders) {
            super(orders);
    }
        
    @Override
    public int getColumnCount() {
        return super.getColumnCount() + 1;
    }
    
    public Object getValueAt(int row, int column) {
        SupplierOrder o = super.orders.get(row);
        if(column == DELIVERY_DATE_COLUMN)
            return o.GetDeliveryDate() == null ? "" : o.GetDeliveryDate();
        return super.getValueAt(row, column);
    }
    
    public String getColumnName(int column) {
        String[] columnNames = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_ORDERS_COLUMN_NAMES);
        if(column == DELIVERY_DATE_COLUMN)
            return columnNames[3]; // Delivery Date
        return super.getColumnName(column);
    }
}
