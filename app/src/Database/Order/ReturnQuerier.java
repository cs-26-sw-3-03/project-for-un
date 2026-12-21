import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public abstract class ReturnQuerier<R extends ReturnOrder> {
    protected final String TABLE_NAME;
    protected final String RETURN_TRANSACTION_TABLE_NAME;
    protected final String TRANSACTION_TABLE_NAME;
    protected final String ORDER_ID_NAME;

    public ReturnQuerier(String tableName, String transactionTableName, String returnTransactionTableName, String orderIdName) {
        this.TABLE_NAME = tableName;
        this.RETURN_TRANSACTION_TABLE_NAME = returnTransactionTableName;
        this.TRANSACTION_TABLE_NAME = transactionTableName;
        this.ORDER_ID_NAME = orderIdName;
    }

    // inserts a return into the db and assigns its return num
    private void InsertReturnOrderAttributes(R returnOrder) throws SQLException {

        if (returnOrder.GetDate() == null) {
            throw new IllegalStateException("a return must have a date");        
        }

        if (returnOrder.GetReturnNum() != null) {
            throw new IllegalStateException("return has already been assigned a return number");
        }

        Querier querier = Querier.GetInstance();


        // inserts a return and calculates with help of COALESCE(MAX(), 0) + 1 the next number for the specific order
        // COALESCE replaces NULL with 0 if no previous returns exists, and then adds 1
        String sql = "INSERT INTO " + TABLE_NAME + " (" + ORDER_ID_NAME + ", return_num, date) " + "VALUES (?, (SELECT COALESCE(MAX(return_num), 0) + 1 FROM " + TABLE_NAME + " WHERE " + ORDER_ID_NAME + " = ?), ?) " + "RETURNING return_num";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, returnOrder.GetOrderId());
            stmt.setInt(2, returnOrder.GetOrderId());
            stmt.setString(3, returnOrder.GetDate().toString());

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                if (!res.next()) {
                    throw new SQLException("could not get generated return num");
                }

                // gets the generated return number and assigns it to the return object
                int returnNum = res.getInt("return_num");

                returnOrder.SetReturnNum(returnNum);
            }
        }
    } 

    // gets the total number of previously returned products from a specific order
    public int GetPreviouslyReturnedCount(int orderId, int productId, BigDecimal price) throws SQLException {
        Querier querier = Querier.GetInstance();

        String sql = "SELECT COALESCE(SUM(count), 0) FROM " + RETURN_TRANSACTION_TABLE_NAME + " WHERE product_id = ? AND price = ? AND " + ORDER_ID_NAME + " =?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {
            stmt.setInt(1, productId);
            stmt.setBigDecimal(2, price);
            stmt.setInt(3, orderId);

            try (ResultSet res = querier.ExecuteQuery(stmt)) {
                res.next();
                return res.getInt(1);
            }
        }
    }

    // inserts the returned transactions into the db after confirming the return count
    private void InsertReturnTransactions(R returnOrder) throws SQLException {

        if (returnOrder.GetReturnNum() == null)
            throw new IllegalStateException("return must be inserted before its transactions");

        if (returnOrder.GetTransactions().isEmpty())
            return;

        Querier querier = Querier.GetInstance();

        // storess the trasnactions that actullay need to be returned
        ArrayList<ReturnTransaction> transactionsToInsert = new ArrayList<>();
        
        //Some transactions are flipped in the database. DBTransactions are added directly to the database, while the regular ones are all positive and for logic checks
        List<ReturnTransaction> allOrderTransactions = returnOrder.GetTransactions();
        List<ReturnTransaction> allOrderDBTransactions = returnOrder.GetTransactionsToDB();

        // validate all return transaction before inserting them
        for (int i = 0; i < allOrderTransactions.size(); i++) {
            ReturnTransaction returnTransaction = allOrderTransactions.get(i);
            ReturnTransaction DBReturnTransaction = allOrderDBTransactions.get(i);
            
            if (returnTransaction.GetReturnedCount() < 0)
                throw new IllegalArgumentException("return count cannot be negative");

            int previouslyReturned = GetPreviouslyReturnedCount(returnOrder.GetOrderId(), returnTransaction.GetIntId(), returnTransaction.GetPrice());
            int remainingCount = DBReturnTransaction.GetCount() - previouslyReturned;
            if (returnTransaction.GetReturnedCount() > Math.abs(remainingCount))
                throw new IllegalArgumentException("return count exceeds remaining quantity: " + returnTransaction.GetReturnedCount() + " > " + Math.abs(remainingCount));

            transactionsToInsert.add(DBReturnTransaction);
        }

        // nothing needs to be inserted if all return counts are zero
        if (transactionsToInsert.isEmpty()) {
            return;
        }

        StringBuilder sql = new StringBuilder("INSERT INTO " + RETURN_TRANSACTION_TABLE_NAME + " (" + ORDER_ID_NAME + ", product_id, return_num, count, price) VALUES ");
        
        boolean firstTime = true;

        for (ReturnTransaction returnTransaction : transactionsToInsert) {

            if(!firstTime) sql.append(", ");           
            
            sql.append("(?, ?, ?, ?, ?)");

            firstTime = false;
        }

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql.toString())) {
            int i = 1;
            for (ReturnTransaction returnTransaction : transactionsToInsert) {
                stmt.setInt(i++, returnOrder.GetOrderId());
                stmt.setInt(i++, returnTransaction.GetIntId());
                stmt.setInt(i++, returnOrder.GetReturnNum());
                stmt.setInt(i++, returnTransaction.GetReturnedCount());
                stmt.setBigDecimal(i++, returnTransaction.GetPrice());
            }
        
            querier.ExecuteNoCommit(stmt);
        }
    }

     // Creates a return order in the database, gets the generated return num and inserts the return order's transactions
    public void MakeReturnOrder(R returnOrder) throws SQLException {
        Querier querier = Querier.GetInstance();
        if (returnOrder.GetReturnNum() != null)
            throw new IllegalStateException("new return must not have a return num");

        try {
            InsertReturnOrderAttributes(returnOrder);
            InsertReturnTransactions(returnOrder);
            querier.Commit();
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            returnOrder.SetReturnNum(null);
            throw e;
        }
    }

    // gets a return order and its transactions from the db
    protected boolean GetReturnOrderHelper(R returnOrder) throws SQLException {
        if (returnOrder.GetReturnNum() == null)
            throw new IllegalStateException("return must have a return num to search for it");

        Querier querier = Querier.GetInstance();

        String sql = "SELECT date FROM " + TABLE_NAME + " WHERE " + ORDER_ID_NAME + " = ? AND return_num = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, returnOrder.GetOrderId());
            stmt.setInt(2, returnOrder.GetReturnNum());

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                if (!res.next()) {
                    return false;
                }

                LocalDate date = LocalDate.parse(res.getString("date"));
                returnOrder.SetDate(date);
            }
        }

        // gets all transactions belonging to the return order
        GetReturnTransactions(returnOrder);

        return true;
    }

    // gets all transactions belonging to a return
    private void GetReturnTransactions(R returnOrder) throws SQLException {

        if (returnOrder.GetReturnNum() == null) {
            throw new IllegalStateException("return must have a return num");
        }

        Querier querier = Querier.GetInstance();

        //Snatched from GetPreviouslyReturnedCount to make it happen in one query instead of two for performance
        String selectPreviousCountSql = "(SELECT COALESCE(SUM(count), 0) FROM " + RETURN_TRANSACTION_TABLE_NAME + " WHERE product_id = Product.int_id AND price = r.price AND " + ORDER_ID_NAME + " = ?)";

        String sql = "SELECT Product.int_id, Product.string_id, Product.name, \n" +
                     "t.count AS count, \n" +
                     "t.count - " + selectPreviousCountSql + "AS remaining_count, \n" +
                     "r.count AS returned_count, \n" +
                     "r.price AS price \n" +
                     "FROM " + RETURN_TRANSACTION_TABLE_NAME + " r \n" +
                     "JOIN Product ON r.product_id = Product.int_id \n" +
                     "JOIN " + TRANSACTION_TABLE_NAME + " t ON t." + ORDER_ID_NAME + " = r." + ORDER_ID_NAME +
                     "\n AND t.product_id = r.product_id \n" + 
                     "AND t.price = r.price \n" + 
                     "WHERE r." + ORDER_ID_NAME + " = ? AND r.return_num = ?;"; 
        
        
        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {
            stmt.setInt(1, returnOrder.GetOrderId());
            stmt.setInt(2, returnOrder.GetOrderId());
            stmt.setInt(3, returnOrder.GetReturnNum());

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                while (res.next()) {

                    int productId = res.getInt("int_id");
                    String stringId = res.getString("string_id");
                    String productName = res.getString("name");
                    int count = res.getInt("count");
                    int remainingCount = res.getInt("remaining_count");
                    int returnedCount = res.getInt("returned_count");
                    BigDecimal price = res.getBigDecimal("price");

                    ReturnTransaction returnTransaction = new ReturnTransaction(productId, stringId, productName, count, price, returnedCount, remainingCount);

                    returnOrder.AddTransactionFromDB(returnTransaction);
                    
                }
            }
        }
        
        
    }

    // updates the date of a return order
    public void UpdateReturnOrderAttributes(R returnOrder) throws SQLException {
        Querier querier = Querier.GetInstance();
        
        try {
            if (returnOrder.GetReturnNum() == null)
                throw new IllegalStateException("return must have a return num");

            if (returnOrder.GetDate() == null)
                throw new IllegalStateException("a return must have a date");

            String sql = "UPDATE " + TABLE_NAME + " SET date = ? WHERE " + ORDER_ID_NAME + " = ? AND return_num = ?";

            try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

                stmt.setString(1, returnOrder.GetDate().toString());
                stmt.setInt(2, returnOrder.GetOrderId());
                stmt.setInt(3, returnOrder.GetReturnNum());

                querier.Execute(stmt);
            }
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            throw e;
        }
    }

    // updates the transactions of an existing return order by deleting the old transactions and inserting the updated ones
    public void UpdateReturnOrderTransactions(R returnOrder) throws SQLException {
        
        Querier querier = Querier.GetInstance();
        try {
            if (returnOrder.GetReturnNum() == null) {
                throw new IllegalStateException("return must have a return num");
            }


            String sql = "DELETE FROM " + RETURN_TRANSACTION_TABLE_NAME + " WHERE " + ORDER_ID_NAME + " = ? AND return_num = ?";

            try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {
                stmt.setInt(1, returnOrder.GetOrderId());
                stmt.setInt(2, returnOrder.GetReturnNum());
                querier.ExecuteNoCommit(stmt);
                }

            // inserts the updated transactions after deleting the existing ones
            InsertReturnTransactions(returnOrder);
            querier.Commit();
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            throw e;
        }

        
    }

    public void DeleteReturnOrder(R returnOrder) throws SQLException {

        if (returnOrder.GetReturnNum() == null) {
            throw new IllegalStateException("return must have a return num");
        }

        Querier querier = Querier.GetInstance();

        String sql = "DELETE FROM " + TABLE_NAME + " WHERE " + ORDER_ID_NAME + " = ? AND return_num = ?";
        //TODO make sure product counts go up again
        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, returnOrder.GetOrderId());
            stmt.setInt(2, returnOrder.GetReturnNum());

            querier.Execute(stmt);
        }
    }
    
    
    public abstract R GetReturnOrder(int orderId, int returnNum) throws SQLException;
    public abstract List<R> GetReturnOrders(int orderId) throws SQLException;
}
        
