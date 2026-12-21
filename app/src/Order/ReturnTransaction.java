import java.math.BigDecimal;

public class ReturnTransaction extends Transaction {
    private int returnedCount;
    private int remainingCount;

    // a return transaction using the existing transaction attributes and extra for return
    public ReturnTransaction(int intId, String stringId, String productName, int count, BigDecimal price, int returnedCount, int remainingCount) {
        super(intId, stringId, productName, count, price);
        this.returnedCount = returnedCount;
        this.remainingCount = remainingCount;
    }

    public int GetReturnedCount() {
        return returnedCount;
    }

    public void SetReturnedCount(int returnedCount) {
        this.returnedCount = returnedCount;
    }
    
    public int GetRemainingCount() {
        return remainingCount;
    }

    public void SetRemainingCount(int remainingCount) {
        this.remainingCount = remainingCount;
    }

    public ReturnTransaction clone() {
        return new ReturnTransaction(super.intId, super.stringId, super.productName, super.count, super.price, returnedCount, remainingCount);
    }
}
