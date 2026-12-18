import java.time.LocalDate;

public class SupplierOrder extends Order {

    public SupplierOrder() {
        super();
    }

    public SupplierOrder(int id, LocalDate date, boolean finished) {
        super(id, finished ? OrderStatus.COMPLETED : OrderStatus.ONGOING, date);
    }

    public SupplierOrder(LocalDate date) {
        super(date);
    }
    
    public SupplierOrder clone() {
        SupplierOrder out;
        if(super.status == OrderStatus.DRAFT)
            out = new SupplierOrder(super.date);
        else
            out = new SupplierOrder(super.id, super.date, super.status == OrderStatus.COMPLETED);
        
        for (Transaction t : super.transactions)
            out.AddTransaction(t == null ? null : t.clone());
        
        return out;
    }
}
