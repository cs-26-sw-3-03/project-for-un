import java.time.LocalDate;

public class SupplierReturnOrder extends ReturnOrder {

    public SupplierReturnOrder(int orderId, LocalDate date) {
        super(orderId, date);
    }
    
    public SupplierReturnOrder(int orderId, int returnNum, LocalDate date) {
        super(orderId, returnNum, date);
    }
    
    public SupplierReturnOrder clone() {
        SupplierReturnOrder out = new SupplierReturnOrder(super.orderId, super.returnNum, super.date);
        
        for (ReturnTransaction t : super.transactions)
            out.AddTransaction(t == null ? null : t.clone());
        
        return out;
    }
}
