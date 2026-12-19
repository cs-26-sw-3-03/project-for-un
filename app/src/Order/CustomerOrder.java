import java.time.LocalDate;
import java.util.*;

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
    
    public CustomerOrder clone() {
        CustomerOrder out;
        if(super.status == OrderStatus.DRAFT)
            out = new CustomerOrder(super.date);
        else
            out = new CustomerOrder(super.id, super.date, super.status == OrderStatus.COMPLETED);
        
        for (Transaction t : super.transactions)
            out.AddTransaction(t == null ? null : t.clone());
        
        return out;
    }
    
    public List<Transaction> GetTransactionsToDB() {
        ArrayList<Transaction> out = new ArrayList<Transaction>();
        for (Transaction t : super.transactions) {
            if(t == null)
                out.add(null);
            else {
                Transaction clone = t.clone();
                clone.SetCount(clone.GetCount() * -1);
                out.add(clone);
            }
        }
        return out;
    }
    
    public void AddTransactionFromDB(Transaction transaction) {
        Transaction clone = transaction.clone();
        clone.SetCount(clone.GetCount() * -1);
        super.AddTransaction(clone);
    }
}
