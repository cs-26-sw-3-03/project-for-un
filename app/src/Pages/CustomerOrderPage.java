import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;


public class CustomerOrderPage extends OrderPage<CustomerOrder> {
    CustomerOrderQuerier querier;
    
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
    
    protected CustomerOrder GetNewDraftOrder() {
        return new CustomerOrder();
    }
    
    protected OrderPageTopPanel<CustomerOrder> GetNewTopPanel(CustomerOrder order) {
        return new CustomerOrderPageOrderPanel(order, GetQuerier(), this, Attribute.SELL_PRICE_DKK);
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
}
