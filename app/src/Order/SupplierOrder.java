import java.time.LocalDate;
import java.util.*;

public class SupplierOrder extends Order {
    private LocalDate deliveryDate;


    public SupplierOrder() {
        super();
        this.deliveryDate = null;
    }

    public SupplierOrder(LocalDate date) {
        super(date);
        this.deliveryDate = null;
    }

    public SupplierOrder(LocalDate date, LocalDate deliveryDate) {
        super(date);
        this.deliveryDate = deliveryDate;
    }

    public SupplierOrder(int id, LocalDate date, boolean finished) {
        super(id, finished ? OrderStatus.COMPLETED : OrderStatus.ONGOING, date);
        this.deliveryDate = null;
    }

    public SupplierOrder(int id, LocalDate date, LocalDate deliveryDate, boolean finished) {
        super(id, finished ? OrderStatus.COMPLETED : OrderStatus.ONGOING, date);
        this.deliveryDate = deliveryDate;
    }
    
    public LocalDate GetDeliveryDate() {
        return this.deliveryDate;
    }
    
    public void SetDeliveryDate(LocalDate deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public SupplierOrder clone() {
        SupplierOrder out;
        if(super.status == OrderStatus.DRAFT)
            out = new SupplierOrder(super.date, this.deliveryDate);
        else
            out = new SupplierOrder(super.id, super.date, this.deliveryDate, super.status == OrderStatus.COMPLETED);
        
        for (Transaction t : super.transactions)
            out.AddTransaction(t == null ? null : t.clone());
        
        return out;
    }
    
    public List<Transaction> GetTransactionsToDB() {
        ArrayList<Transaction> out = new ArrayList<Transaction>();
        for (Transaction t : super.transactions) {
            //Clones to mimic the behaviout of CustomerOrder that makes a clone and modifies it.
            out.add(t == null ? null : t.clone());
        }
        return out;
    }
    
    public void AddTransactionFromDB(Transaction transaction) {
        //Clones to mimic the behaviout of CustomerOrder that makes a clone and modifies it.
        super.AddTransaction(transaction.clone());
    }
}
