import java.sql.SQLException;

public class SupplierOrderPageTopPanel extends OrderPageTopPanel<SupplierOrder> {
    public SupplierOrderPageTopPanel(SupplierOrder order, SupplierOrderQuerier querier, SupplierOrderPage orderPage, Attribute priceAttribute) {
        super(order, querier, orderPage, priceAttribute);
    }
    
    public SupplierOrder SaveDraft() throws SQLException {
        SupplierOrder out = super.querier.MakeOrder(super.order.clone(), OrderStatus.ONGOING);
        super.orderPage.ResetDraftOrder();
        return out;
    }
}
