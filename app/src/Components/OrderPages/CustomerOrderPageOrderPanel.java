import java.sql.SQLException;

public class CustomerOrderPageOrderPanel extends OrderPageOrderPanel<CustomerOrder, CustomerReturnOrder> {
    public CustomerOrderPageOrderPanel(CustomerOrder order, CustomerOrderQuerier querier, CustomerOrderPage orderPage, Attribute priceAttribute) {
        super(order, querier, orderPage, priceAttribute);
    }

    public CustomerOrder SaveDraft() throws SQLException {
        //This order of doing stuff makes sure the potential exception happens before the reset of the draft order, so progress is not lost in that case.
                                                                         //Temp
        CustomerOrder out = super.querier.MakeOrder(super.order.clone(), OrderStatus.COMPLETED);
        super.orderPage.ResetDraftOrder();
        return out;
    }
}
