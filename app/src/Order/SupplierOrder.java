import java.time.LocalDate;
import java.util.*;

public class SupplierOrder extends Order {

    public SupplierOrder() {
        super();
    }

    public SupplierOrder(int id, LocalDate date, boolean finished) {
        super(id, finished ? OrderStatus.COMPLETED : OrderStatus.ONGOING, date);
    }

    public SupplierOrder(LocalDate date) {
        super(date);
    }
    
    public SupplierOrder clone() {
        SupplierOrder out;
        if(super.status == OrderStatus.DRAFT)
            out = new SupplierOrder(super.date);
        else
            out = new SupplierOrder(super.id, super.date, super.status == OrderStatus.COMPLETED);
        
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
