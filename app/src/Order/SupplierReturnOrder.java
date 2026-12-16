import java.time.LocalDate;

public class SupplierReturnOrder extends ReturnOrder {

    public SupplierReturnOrder(int orderId, LocalDate date) {
        super(orderId, date);
    }
    
    public SupplierReturnOrder(int orderId, int returnNum, LocalDate date) {
        super(orderId, returnNum, date);
    }
}
