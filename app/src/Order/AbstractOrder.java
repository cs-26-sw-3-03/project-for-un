import java.time.LocalDate;
import java.util.ArrayList;


public abstract class AbstractOrder<T extends Transaction> {
    protected LocalDate date;
    protected ArrayList<T> transactions; 

    public AbstractOrder() {
        this.date = null;
        this.transactions = new ArrayList<T>();
    }
    
    public AbstractOrder(LocalDate date) {
        this.date = date;
        this.transactions = new ArrayList<T>();
    }

    public LocalDate GetDate() {
        return date;
    }

    public ArrayList<T> GetTransactions() {
        return transactions;
    }

    public void SetDate(LocalDate date) {
        this.date = date;
    }

    public void AddTransaction(T transaction) {
        transactions.add(transaction);
    }

    public void RemoveTransaction(T transaction) {
        transactions.remove(transaction);
    }
}
