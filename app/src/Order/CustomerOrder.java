import java.time.LocalDate;

public class CustomerOrder extends Order {
    
    public CustomerOrder() {
        super();
    }

    public CustomerOrder(int id) {
        super(id, OrderStatus.COMPLETED);
    }

    public CustomerOrder(LocalDate date) {
        super(date);
    }

    public CustomerOrder(int id, LocalDate date) {
        super(id, OrderStatus.COMPLETED, date);
    }

    public CustomerOrder(int id, LocalDate date, boolean finished) {
        super(id, finished ? OrderStatus.COMPLETED : OrderStatus.ONGOING, date);
    }
}
