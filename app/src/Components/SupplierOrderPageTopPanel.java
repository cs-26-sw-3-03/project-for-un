import java.sql.SQLException;

public class SupplierOrderPageTopPanel extends OrderPageTopPanel<SupplierOrder> {
    public SupplierOrderPageTopPanel(SupplierOrder order, SupplierOrderQuerier querier, SupplierOrderPage orderPage, Attribute priceAttribute) {
        super(order, querier, orderPage, priceAttribute);
    }
    
    public SupplierOrder SaveDraft() throws SQLException {
        //This order of doing stuff makes sure the potential exception happens before the reset of the draft order, so progress is not lost in that case.
        SupplierOrder out = super.querier.MakeOrder(super.order.clone(), OrderStatus.ONGOING);
        super.orderPage.ResetDraftOrder();
        return out;
    }
}
