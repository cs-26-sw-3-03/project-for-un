import java.time.LocalDate;

public class CustomerReturnOrder extends ReturnOrder {

    // creates a new c return
    public CustomerReturnOrder(int orderId, LocalDate date) {
        super(orderId, date);
    }
    
    public CustomerReturnOrder(int orderId, int returnNum, LocalDate date) {
        super(orderId, returnNum, date);
    }
}
