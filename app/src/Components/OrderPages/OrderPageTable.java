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
public abstract class OrderPageTable<O extends Order> extends JTable {
    private Integer highlightedRow;
    private OrderQuerier<O> querier;
    private OrderPage<O, ?> orderPage;
    private List<O> orders;
    
    private static final int STATUS_COLUMN = 0;
    private static final int ID_COLUMN = 1;
    private static final int ORDER_DATE_COLUMN = 2;
    private static final int DELIVERY_DATE_COLUMN = 3;

    public OrderPageTable(OrderQuerier<O> querier, O draftOrder, OrderPage<O, ?> orderPage) {
        super();
        this.querier = querier;
        orders = FetchOrders();
        orders.add(0, draftOrder);
        this.orderPage = orderPage;
    
        setModel(GetTableModel(orders));
        
        
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2)
                    orderPage.OpenOrder(orders.get(getSelectedRow()).GetId());
            }
        });
    }
    
    protected abstract OrderPageTableModel GetTableModel(List<O> orders);
    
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
