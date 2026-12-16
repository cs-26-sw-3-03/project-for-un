import java.time.LocalDate;
import java.util.ArrayList;


public abstract class ReturnOrder {
    protected int orderId;
    protected Integer returnNum;
    protected LocalDate date;
    protected ArrayList<ReturnTransaction> transactions; 

    // new return that has not yet been saved
    public ReturnOrder(int orderId, LocalDate date) {
        this.orderId = orderId;
        this.returnNum = null;
        this.date = date;
        this.transactions = new ArrayList<>();
    }

    // a return from the database
    public ReturnOrder(int orderId, int returnNum, LocalDate date) {
        this.orderId = orderId;
        this.returnNum = returnNum;
        this.date = date;
        this.transactions = new ArrayList<>();
    }

    public int GetOrderId() {
        return orderId;
    }

    public Integer GetReturnNum() {
        return returnNum;
    }

    public LocalDate GetDate() {
        return date;
    }

    public ArrayList<ReturnTransaction> GetTransactions() {
        return transactions;
    }

    protected void SetReturnNum(int returnNum) {
        this.returnNum = returnNum;
    }

    public void SetDate(LocalDate date) {
        this.date = date;
    }

    public void AddTransaction(ReturnTransaction transaction) {
        transactions.add(transaction);
    }

    public void RemoveTransaction(ReturnTransaction transaction) {
        transactions.remove(transaction);
    }
}
