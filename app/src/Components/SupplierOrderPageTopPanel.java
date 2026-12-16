import java.sql.SQLException;

public class SupplierOrderPageTopPanel extends OrderPageTopPanel<SupplierOrder> {
    public SupplierOrderPageTopPanel(SupplierOrder order, SupplierOrderQuerier querier, SupplierOrderPage orderPage, Attribute priceAttribute) {
        super(order, querier, orderPage, priceAttribute);
    }
    
    public SupplierOrder SaveDraft() throws SQLException {
        return super.querier.MakeOrder(super.order, OrderStatus.ONGOING);
    }
}
