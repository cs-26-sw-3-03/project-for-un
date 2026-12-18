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
    
    protected CustomerOrderQuerier GetQuerier() {
        if(querier == null)
            querier = new CustomerOrderQuerier();
        return querier;
    }
    protected CustomerOrder GetNewDraftOrder() {
        return new CustomerOrder();
    }
    protected CustomerOrderPageTopPanel GetNewTopPanel(CustomerOrder order) {
        return new CustomerOrderPageTopPanel(order, GetQuerier(), this, Attribute.SELL_PRICE_DKK);
    }
    
    protected CustomerOrder CloneOrder(CustomerOrder order) {
        return order == null ? null : order.clone();
    }

    public CustomerOrderPage() {
    }
}
