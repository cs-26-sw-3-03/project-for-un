import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;


public class CustomerOrderPage extends OrderPage<CustomerOrder, CustomerReturnOrder> {
    CustomerOrderQuerier querier;
    CustomerReturnQuerier returnQuerier;
    
    private static CustomerOrderPage INSTANCE;
    
    public static CustomerOrderPage GetInstance() {
        if(INSTANCE == null)
            INSTANCE = new CustomerOrderPage();
        return INSTANCE;
    }
    
    private CustomerOrderPage() {
        super();
    }
    
    protected CustomerOrderQuerier GetQuerier() {
        if(querier == null)
            querier = new CustomerOrderQuerier();
        return querier;
    }
    
    protected CustomerReturnQuerier GetReturnQuerier() {
        if(returnQuerier == null)
            returnQuerier = new CustomerReturnQuerier();
        return returnQuerier;
    }
    
    protected CustomerOrder GetNewDraftOrder() {
        return new CustomerOrder();
    }
    
    protected OrderPageOrderPanel<CustomerOrder, CustomerReturnOrder> GetNewOrderPanel(CustomerOrder order) {
        return new CustomerOrderPageOrderPanel(order, GetQuerier(), GetReturnQuerier(), this, Attribute.SELL_PRICE_DKK);
    }
    
    protected OrderPageReturnPanel<CustomerReturnOrder> GetNewReturnPanel(CustomerReturnOrder returnOrder) {
        return new OrderPageReturnPanel<CustomerReturnOrder>(returnOrder, GetReturnQuerier(), this, Attribute.SELL_PRICE_DKK);
    }
    
    protected OrderPageTable<CustomerOrder> GetTable(OrderQuerier<CustomerOrder> querier, CustomerOrder draftOrder) {
        //The table that should be shown
        return new OrderPageTable<CustomerOrder>(querier, draftOrder, this) {
            //The model of the table is set by implementing this abstract method
            public OrderPageTableModel<CustomerOrder> GetTableModel(List<CustomerOrder> orders) {
                return new OrderPageTableModel<CustomerOrder>(orders);
            }
        };
    }
    
    protected CustomerOrder CloneOrder(CustomerOrder order) {
        return order == null ? null : order.clone();
    }
    
    protected CustomerReturnOrder CloneReturn(CustomerReturnOrder returnOrder) {
        return returnOrder == null ? null : returnOrder.clone();
    }
}
