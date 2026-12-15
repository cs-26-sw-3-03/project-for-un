import java.time.LocalDate;

public class SupplierReturn extends ReturnOrder {

    public SupplierReturn(int orderId, LocalDate date) {
        super(orderId, date);
    }
    
    public SupplierReturn(int orderId, int returnNum, LocalDate date) {
        super(orderId, returnNum, date);
    }
}
