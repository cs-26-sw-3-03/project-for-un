import java.sql.SQLException;
import java.time.LocalDate;

public class CustomerOrderPageOrderPanel extends OrderPageOrderPanel<CustomerOrder, CustomerReturnOrder> {
    public CustomerOrderPageOrderPanel(CustomerOrder order, CustomerOrderQuerier querier, CustomerReturnQuerier returnQuerier, CustomerOrderPage orderPage, Attribute priceAttribute) {
        super(order, querier, returnQuerier, orderPage, priceAttribute);
    }

    protected CustomerOrder SaveDraft() throws SQLException {
        //This order of doing stuff makes sure the potential exception happens before the reset of the draft order, so progress is not lost in that case.
                                                                         //Temp
        CustomerOrder out = super.querier.MakeOrder(super.order.clone(), OrderStatus.COMPLETED);
        super.orderPage.ResetDraftOrder();
        return out;
    }
    
    protected void OpenDraftReturn() throws SQLException {
        CustomerReturnOrder returnOrder = new CustomerReturnOrder(super.order.GetId(), LocalDate.now());
        for (Transaction t : super.order.GetTransactions()) {
            returnOrder.AddTransaction(new ReturnTransaction(t.GetIntId(), t.GetStringId(), t.GetProductName(), t.GetCount(), t.GetPrice(), 0,
                                                             t.GetCount() - super.returnQuerier.GetPreviouslyReturnedCount(super.order.GetId(), t.GetIntId(), t.GetPrice())));
        }
        super.orderPage.OpenReturn(returnOrder);
    }
}
