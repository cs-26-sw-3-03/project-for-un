import java.sql.SQLException;

public class CustomerOrderPageTopPanel extends OrderPageTopPanel<CustomerOrder> {
    public CustomerOrderPageTopPanel(CustomerOrder order, CustomerOrderQuerier querier, CustomerOrderPage orderPage, Attribute priceAttribute) {
        super(order, querier, orderPage, priceAttribute);
    }

    public CustomerOrder SaveDraft() throws SQLException {
                                              //Temp
        return super.querier.MakeOrder(super.order, OrderStatus.COMPLETED);
    }
}
