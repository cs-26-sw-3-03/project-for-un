import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;


public class SupplierOrderPage extends OrderPage<SupplierOrder, SupplierReturnOrder> {
    SupplierOrderQuerier querier;
    SupplierReturnQuerier returnQuerier;
    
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
    
    protected SupplierReturnQuerier GetReturnQuerier() {
        if(returnQuerier == null)
            returnQuerier = new SupplierReturnQuerier();
        return returnQuerier;
    }
    
    protected SupplierOrder GetNewDraftOrder() {
        return new SupplierOrder();
    }
    
    protected OrderPageOrderPanel<SupplierOrder, SupplierReturnOrder> GetNewOrderPanel(SupplierOrder order) {
        return new SupplierOrderPageOrderPanel(order, GetQuerier(), GetReturnQuerier(), this, Attribute.SELL_PRICE_DKK);
    }
    
    protected OrderPageReturnPanel<SupplierReturnOrder> GetNewReturnPanel(SupplierReturnOrder returnOrder) {
        return new OrderPageReturnPanel<SupplierReturnOrder>(returnOrder, GetReturnQuerier(), this, Attribute.SELL_PRICE_DKK);
    }
    
    protected OrderPageTable<SupplierOrder> GetTable(OrderQuerier<SupplierOrder> querier, SupplierOrder draftOrder) {
        //The table that should be shown
        return new OrderPageTable<SupplierOrder>(querier, draftOrder, this) {
            //The model of the table is set by implementing this abstract method
            public SupplierOrderPageTableModel GetTableModel(List<SupplierOrder> orders) {
                return new SupplierOrderPageTableModel(orders);
            }
        };
    }
    
    protected SupplierOrder CloneOrder(SupplierOrder order) {
        return order == null ? null : order.clone();
    }
    
    protected SupplierReturnOrder CloneReturn(SupplierReturnOrder returnOrder) {
        return returnOrder == null ? null : returnOrder.clone();
    }
}
