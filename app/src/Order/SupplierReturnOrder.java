import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SupplierReturnOrder extends ReturnOrder {

    public SupplierReturnOrder(int orderId, LocalDate date) {
        super(orderId, date);
    }
    
    public SupplierReturnOrder(int orderId, int returnNum, LocalDate date) {
        super(orderId, returnNum, date);
    }
    
    public SupplierReturnOrder clone() {
        SupplierReturnOrder out = new SupplierReturnOrder(super.orderId, super.returnNum, super.date);
        
        for (ReturnTransaction t : super.transactions)
            out.AddTransaction(t == null ? null : t.clone());
        
        return out;
    }
    
    public List<ReturnTransaction> GetTransactionsToDB() {
        ArrayList<ReturnTransaction> out = new ArrayList<ReturnTransaction>();
        for (ReturnTransaction t : super.transactions) {
            //Clones to mimic the behaviout of CustomerReturnOrder that makes a clone and modifies it.
            out.add(t == null ? null : t.clone());
        }
        return out;
    }
    
    public void AddTransactionFromDB(ReturnTransaction transaction) {
        //Clones to mimic the behaviout of CustomerReturnOrder that makes a clone and modifies it.
        super.AddTransaction(transaction.clone());
    }
}
