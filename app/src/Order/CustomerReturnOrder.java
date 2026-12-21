import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

public class CustomerReturnOrder extends ReturnOrder {

    // creates a new c return
    public CustomerReturnOrder(int orderId, LocalDate date) {
        super(orderId, date);
    }
    
    public CustomerReturnOrder(int orderId, int returnNum, LocalDate date) {
        super(orderId, returnNum, date);
    }
    
    public CustomerReturnOrder clone() {
        CustomerReturnOrder out = new CustomerReturnOrder(super.orderId, super.returnNum, super.date);
        
        for (ReturnTransaction t : super.transactions)
            out.AddTransaction(t == null ? null : t.clone());
        
        return out;
    }
    
    public List<ReturnTransaction> GetTransactionsToDB() {
        ArrayList<ReturnTransaction> out = new ArrayList<ReturnTransaction>();
        for (ReturnTransaction t : super.transactions) {
            if(t == null)
                out.add(null);
            else {
                ReturnTransaction clone = t.clone();
                clone.SetCount(clone.GetCount() * -1);
                clone.SetReturnedCount(clone.GetReturnedCount() * - 1);
                out.add(clone);
            }
        }
        return out;
    }
    
    public void AddTransactionFromDB(ReturnTransaction transaction) {
        ReturnTransaction clone = transaction.clone();
        clone.SetCount(clone.GetCount() * -1);
        clone.SetReturnedCount(clone.GetReturnedCount() * - 1);
        clone.SetRemainingCount(clone.GetRemainingCount() * -1);
        super.AddTransaction(clone);
    }
}
