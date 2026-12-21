import java.time.LocalDate;
import java.util.ArrayList;


public abstract class ReturnOrder extends AbstractOrder<ReturnTransaction> {
    protected int orderId;
    protected Integer returnNum;

    // new return that has not yet been saved
    public ReturnOrder(int orderId, LocalDate date) {
        super(date);
        this.orderId = orderId;
        this.returnNum = null;
    }

    // a return from the database
    public ReturnOrder(int orderId, int returnNum, LocalDate date) {
        super(date);
        this.orderId = orderId;
        this.returnNum = returnNum;
    }

    public int GetOrderId() {
        return orderId;
    }

    public Integer GetReturnNum() {
        return returnNum;
    }

    protected void SetReturnNum(Integer returnNum) {
        this.returnNum = returnNum;
    }
}
