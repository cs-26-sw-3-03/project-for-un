import java.time.LocalDate;

public class SupplierReturn extends Return {

    public SupplierReturn(int orderId, LocalDate date) {
        super(orderId, date);
    }
    
    public SupplierReturn(int orderId, Integer returnNum, Localdate date) {
        super(orderId, returnNum, date);
    }
}
