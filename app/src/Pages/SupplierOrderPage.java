import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;


public class SupplierOrderPage extends OrderPage<SupplierOrder> {
    SupplierOrderQuerier querier;
    
    private static SupplierOrderPage INSTANCE;
    
    public static SupplierOrderPage GetInstance() {
        if(INSTANCE == null)
            INSTANCE = new SupplierOrderPage();
        return INSTANCE;
    }
    
    private SupplierOrderPage() {
        super();
    }
    
    protected SupplierOrderQuerier GetQuerier() {
        if(querier == null)
            querier = new SupplierOrderQuerier();
        return querier;
    }
    
    protected SupplierOrder GetNewDraftOrder() {
        return new SupplierOrder();
    }
    
    protected SupplierOrderPageTopPanel GetNewTopPanel(SupplierOrder order) {
        return new SupplierOrderPageTopPanel(order, GetQuerier(), this, Attribute.SELL_PRICE_DKK);
    }
    
    protected OrderPageTable<SupplierOrder> GetTable(OrderQuerier<SupplierOrder> querier, SupplierOrder draftOrder) {
        //The table has an abstract method that is implemented here, that requests what the table model for the table should be.
        return new OrderPageTable<SupplierOrder>(querier, draftOrder, this) {
        
            public SupplierOrderPageTableModel GetTableModel(List<SupplierOrder> orders) {
            
                return new SupplierOrderPageTableModel(orders);
            }
        };
    }
    
    protected SupplierOrder CloneOrder(SupplierOrder order) {
        return order == null ? null : order.clone();
    }
}
