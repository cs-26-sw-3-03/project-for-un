import java.time.LocalDate;

public class CustomerReturn extends ReturnOrder {

    // creates a new c return
    public CustomerReturn(int orderId, LocalDate date) {
        super(orderId, date);
    }
    
    public CustomerReturn(int orderId, int returnNum, LocalDate date) {
        super(orderId, returnNum, date);
    }
}
