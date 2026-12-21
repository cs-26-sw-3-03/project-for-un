import java.time.LocalDate;
import java.util.*;

public abstract class Order extends AbstractOrder<Transaction> {
    protected Integer id;
    protected OrderStatus status;


    public Order() {
        super();
        this.id = null;
        this.status = OrderStatus.DRAFT;
    }

    public Order(int id, OrderStatus status) {
        super();
        this.id = id;
        this.status = status;
    }

    public Order(LocalDate date) {
        super(date);
        this.id = null;
        this.status = OrderStatus.DRAFT;
    }

    public Order(int id, OrderStatus status, LocalDate date) {
        super(date);
        this.id = id;
        this.status = status;
    }

    public Integer GetId() {
        return id;
    }
    
    public abstract List<Transaction> GetTransactionsToDB();

    public OrderStatus GetStatus() {
        return status;
    }

    // Sets the order id and changes its status to ONGOING
    protected void SetOngoing(int id) {
        if (this.status != OrderStatus.DRAFT || this.id != null) {
            throw new IllegalStateException("Only draft orders can be set to ongoing");
        }

        this.id = id;
        this.status = OrderStatus.ONGOING;
    }

    // Same here but changes its status to COMPLETED
    protected void SetDone(int id) {
        if (this.status != OrderStatus.DRAFT || this.id != null) {
            throw new IllegalStateException("Only draft orders can be completed");
        }

        this.id = id;
        this.status = OrderStatus.COMPLETED;
    }

    // Changes an existing order to ongoing
    public void SetOngoing() {
        if (this.id == null) {
            throw new IllegalStateException("Can not change a draft order to ongoing");
        }

        this.status = OrderStatus.ONGOING;
    }

    // changes an existing order to COMPLETED
    public void SetDone() {
        if (this.id == null) {
            throw new IllegalStateException("can not complete a draft order");
        }

        this.status = OrderStatus.COMPLETED;
    }

    public abstract void AddTransactionFromDB(Transaction transaction);
}
