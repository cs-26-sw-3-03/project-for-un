import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;


public abstract class ReturnQuerier {

    // inserts a return into the db and assigns its return num
    protected static void InsertReturn(ReturnOrder returnObject, String tableName, String orderNameId) throws SQLException {

        if (returnObject.GetDate() == null) {
            throw new IllegalStateException("a return must have a date");        
        }

        if (returnObject.GetReturnNum() != null) {
            throw new IllegalStateException("return has already been assigned a return number");
        }

        Querier querier = Querier.GetInstance();


        // inserts a return and calculates with help of COALESCE(MAX(), 0) + 1 the next number for the specific order
        String sql = "INSERT INTO " + tableName + " (" + orderNameId + ", return_num, date) " + "VALUES (?, (SELECT COALESCE(MAX(return_num), 0) + 1 FROM " + tableName + " WHERE " + orderNameId + " = ?), ?) " + "RETURNING return_num";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, returnObject.GetOrderId());
            stmt.setInt(2, returnObject.GetOrderId());
            stmt.setString(3, returnObject.GetDate().toString());

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                if (!res.next()) {
                    throw new SQLException("could not get generated return num");
                }

                // gets the generated return number and assigns it to the return object
                int returnNum = res.getInt("return_num");

                returnObject.SetReturnNum(returnNum);
            }
        }
    } 

    // gets the total number of previously returned products from a specific order
    protected static int GetPreReturnedCount(int orderId, int productId, BigDecimal price, String tableName, String orderNameId) throws SQLException {

        Querier querier = Querier.GetInstance();

        String sql = "SELECT COALESCE(SUM(count), 0) FROM " + tableName + " WHERE product_id = ? AND price = ? AND " + orderNameId + " =?";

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
    protected static void InsertReturnTransactions(ReturnOrder returnObject, String tableName, String orderNameId) throws SQLException {

        if (returnObject.GetReturnNum() == null) {
            throw new IllegalStateException("return must be inserted before its transactions");
        }

        if (returnObject.GetTransactions().isEmpty()) {
        return;
        }

        Querier querier = Querier.GetInstance();

        // validate all return transaction before inserting them
        for (ReturnTransaction returnTransaction : returnObject.GetTransactions()) {

            if (returnTransaction.GetReturnedCount() <= 0) {
                throw new IllegalArgumentException("return count must be greater than zero");
            }

            int preReturned = GetPreReturnedCount(returnObject.GetOrderId(), returnTransaction.GetIntId(), returnTransaction.GetPrice(), tableName, orderNameId);

            int remCount = returnTransaction.GetCount() - preReturned;

            if (returnTransaction.GetReturnedCount() > remCount) {
                throw new IllegalArgumentException("return count exceeds remaining quantity");
            }
        }

        StringBuilder sql = new StringBuilder("INSERT INTO " + tableName + " (" + orderNameId + ", product_id, return_num, count, price) VALUES ");
        
        boolean firstTime = true;

        for (ReturnTransaction returnTransaction : returnObject.GetTransactions()) {

            if(!firstTime) {sql.append(", ");}            
            
            sql.append("(?, ?, ?, ?, ?)");

            firstTime = false;
        }

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql.toString())) {
            
            int i = 1;

            for (ReturnTransaction returnTransaction : returnObject.GetTransactions()) {

                stmt.setInt(i++, returnObject.GetOrderId());
                stmt.setInt(i++, returnTransaction.GetIntId());
                stmt.setInt(i++, returnObject.GetReturnNum());
                stmt.setInt(i++, returnTransaction.GetReturnedCount());
                stmt.setBigDecimal(i++, returnTransaction.GetPrice());
            }
        
            querier.ExecuteNoCommit(stmt);
        }
    }

    // inserts a return order and its transactions into db
    protected static void InsertReturnOrder(ReturnOrder returnObject, String tableName, String orderNameId) throws SQLException {

        InsertReturn(returnObject, tableName, orderNameId);

        InsertReturnTransactions(returnObject, tableName, orderNameId);
    }

    // gets a return order and its transactions from the db
    protected static void GetReturnOrder(ReturnOrder returnObject, String tableName, String transactionTableName, String orderNameId) throws SQLException {

        if (returnObject.GetReturnNum() == null) {
            throw new IllegalStateException("return must have a return num");
        }

        Querier querier = Querier.GetInstance();

        String sql = "SELECT date FROM " + tableName + " WHERE " + orderNameId + " = ? AND return_num = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, returnObject.GetOrderId());
            stmt.setInt(2, returnObject.GetReturnNum());

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                if (!res.next()) {
                    throw new SQLException("return order not found");
                }

                LocalDate date = LocalDate.parse(res.getString("date"));

                returnObject.SetDate(date);
            }
        }

        // gets all transactions belonging to the return order
        GetReturnTransactions(returnObject, tableName, transactionTableName, orderNameId);
    }

    // gets all transactions belonging to a return
    protected static void GetReturnTransactions(ReturnOrder returnObject, String tableName, String transactionTableName, String orderNameId) throws SQLException {

        if (returnObject.GetReturnNum() == null) {
            throw new IllegalStateException("return must have a return num");
        }

        Querier querier = Querier.GetInstance();

        String sql = "SELECT Product.int_id, Product.string_id, Product.name, " +
                     "t.count AS original_count, " +
                     "r.count AS returned_count, r.price FROM " + tableName + " r " +
                     "JOIN Product ON r.product_id = Product.int_id " +
                     "JOIN " + transactionTableName + " t ON t." + orderNameId + " = r." + orderNameId +
                     " AND t.product_id = r.product_id " + 
                     "AND t.price = r.price " + 
                     "WHERE r." + orderNameId + " = ? AND r.return_num = ?"; 
 
        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, returnObject.GetOrderId());
            stmt.setInt(2, returnObject.GetReturnNum());

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                while (res.next()) {

                    int productId = res.getInt("int_id");
                    String stringId = res.getString("string_id");
                    String productName = res.getString("name");
                    int originalCount = res.getInt("original_count");
                    int returnedCount = res.getInt("returned_count");
                    BigDecimal price = res.getBigDecimal("price");

                    ReturnTransaction returnTransaction = new ReturnTransaction(productId, stringId, productName, originalCount, price, returnedCount);

                    returnObject.AddTransaction(returnTransaction);
                    
                }
            }
        }
    }

    // updates the date of a return order
    protected static void UpdateReturnOrder(ReturnOrder returnObject, String tableName, String orderNameId) throws SQLException {

        if (returnObject.GetReturnNum() == null) {
            throw new IllegalStateException("return must have a return num");
        }

        if (returnObject.GetDate() == null) {
            throw new IllegalStateException("a return must have a date");
        }

        Querier querier = Querier.GetInstance();

        String sql = "UPDATE " + tableName + " SET date = ? WHERE " + orderNameId + " = ? AND return_num = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setString(1, returnObject.GetDate().toString());
            stmt.setInt(2, returnObject.GetOrderId());
            stmt.setInt(3, returnObject.GetReturnNum());

            querier.ExecuteNoCommit(stmt);
        }
    }

    // updates the transactions of an existing return order by deleting the old transactions and inserting the updated ones
    protected static void UpdateReturnOrderTransactions(ReturnOrder returnObject, String tableName, String orderNameId) throws SQLException {

        if (returnObject.GetReturnNum() == null) {
            throw new IllegalStateException("return must have a return num");
        }

        Querier querier = Querier.GetInstance();

        String sql = "DELETE FROM " + tableName + " WHERE " + orderNameId + " = ? AND return_num = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {
            stmt.setInt(1, returnObject.GetOrderId());
            stmt.setInt(2, returnObject.GetReturnNum());
            querier.ExecuteNoCommit(stmt);
            }

        // inserts the updated transactions after deleting the existing ones
        InsertReturnTransactions(returnObject, tableName, orderNameId);
    }




}
        