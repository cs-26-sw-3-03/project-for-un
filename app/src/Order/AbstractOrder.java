import java.time.LocalDate;
import java.util.List;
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
    
    // Some transactions are negative in the database, so it is flipped for some
    public abstract List<T> GetTransactionsToDB();

    public void SetDate(LocalDate date) {
        this.date = date;
    }

    public void AddTransaction(T transaction) {
        transactions.add(transaction);
    }
    
    // Some transactions are negative in the database, so it is flipped for some
    public abstract void AddTransactionFromDB(T transaction);

    public void RemoveTransaction(T transaction) {
        transactions.remove(transaction);
    }
}
