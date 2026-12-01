import java.time.LocalDate;
import java.util.ArrayList;

public abstract class Order {
    protected Integer id;
    protected ArrayList<Transaction> transactions;
    protected OrderStatus status;
    protected LocalDate date;


    public Order() {
        this.id = null;
        this.transactions = new ArrayList<>();
        this.status = OrderStatus.DRAFT;
        this.date = null;
    }

    public Order(Integer id, OrderStatus status) {
        this.id = id;
        this.transactions = new ArrayList<>();
        this.status = status;
        this.date = null;
    }

    public Order(LocalDate date) {
        this.id = null;
        this.transactions = new ArrayList<>();
        this.status = OrderStatus.DRAFT;
        this.date = date;
    }

    public Order(Integer id, OrderStatus status, LocalDate date) {
        this.id = id;
        this.transactions = new ArrayList<>();
        this.status = status;
        this.date = date;
    }

    public Integer GetId() {
        return id;
    }
    
    public ArrayList<Transaction> GetTransactions() {
        return transactions;
    }

    public OrderStatus GetStatus() {
        return status;
    }

    public LocalDate GetDate() {
        return date;
    }

    // Sets the order id and changes its status to ONGOING
    protected void SetOngoing(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("order ID can not be null");
        }

        if (this.status != OrderStatus.DRAFT || this.id != null) {
            throw new IllegalStateException("Only draft orders can be set to ongoing");
        }

        this.id = id;
        this.status = OrderStatus.ONGOING;
    }

    // Same here but changes its status to COMPLETED
    protected void SetDone(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Order ID can not be null");
        }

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

    public void SetDate(LocalDate date) {
        this.date = date;
    }

    public void AddTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public void RemoveTransaction(Transaction transaction) {
        transactions.remove(transaction);
    }
}
