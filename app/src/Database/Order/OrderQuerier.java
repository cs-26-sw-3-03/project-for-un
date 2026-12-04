import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// Provides database operations for customer and supplier orders
public abstract class OrderQuerier {
    
    // This clsas groups transactions with the same product ID and price
    protected static class TransactionKey {
        private final int productId;
        private final BigDecimal price;

        public TransactionKey(int productId, BigDecimal price) {
            this.productId = productId;
            this.price = price;
        }

        // this metheod equals() compares the product Id and price,
        // using compareTo() so that fx the price 50.0 and 50.00 are considered equal 
        @Override 
        public boolean equals(Object obj) { 
            if (this == obj) return true;
            if (!(obj instanceof TransactionKey)) return false;

            TransactionKey other = (TransactionKey) obj;

            return productId == other.productId && price.compareTo(other.price) == 0;
        }

        // Uses 31 as a prime number multiplier to help distribute hash value, while
        // stripTrailingZeros() ensures that prices 50.0 and 50.00 has the same hash value
        @Override 
        public int hashCode() {
            return 31 * productId + price.stripTrailingZeros().hashCode();
        }
    }

    //Inserts an order's transcation into the database, transactions with the same product id and price are grouped together
    // and their quantities are added to a single database entry
    protected static void InsertTransactions(int orderId, Order order, String tableName, String orderNameId) throws SQLException {

        Querier querier = Querier.GetInstance();

        // Here maps each unique product and price combination to its totaly quantity
        HashMap<TransactionKey, Integer> groupedTransactions = new HashMap<>();

        for (Transaction transaction : order.GetTransactions()) {

            TransactionKey key = new TransactionKey(transaction.GetIntId(), transaction.GetPrice());

            // Adds the transaction quantity to an existing key or creates a new entry
            groupedTransactions.merge(key, transaction.GetCount(), Integer::sum);
        }

        int transactionCount = groupedTransactions.size();

        if (transactionCount == 0) {
            return;
        }

        StringBuilder sql = new StringBuilder(
            "INSERT INTO " + tableName + " (" + orderNameId + ", product_id, count, price) VALUES "
        );

        for (int i = 0; i < transactionCount; i++) {
            if (i > 0) {
                sql.append(", ");
            }

            sql.append("(?, ?, ?, ?)");
        }

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql.toString())) {

            int parameterIndex = 1;

            for (Map.Entry<TransactionKey, Integer> entry : groupedTransactions.entrySet()) {

                TransactionKey key = entry.getKey();
                int totalCount = entry.getValue();

                stmt.setInt(parameterIndex++, orderId);
                stmt.setInt(parameterIndex++, key.productId);
                stmt.setInt(parameterIndex++, totalCount);
                stmt.setBigDecimal(parameterIndex++, key.price);
            }

            querier.Execute(stmt);
         }
    }

    // Get transaction details and product information for a specific order
    // Each returned row is then converted into a transaction object
    protected static ArrayList<Transaction> GetTransactions(int orderId, String tableName, String orderNameId) throws SQLException {
        
        Querier querier = Querier.GetInstance();

        ArrayList<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT t.product_id, t.count, t.price, p.string_id, p.name FROM " + tableName + " t JOIN Product p ON t.product_id = p.int_id WHERE t." + orderNameId + " = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, orderId);

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                while (res.next()) {
                    
                    Transaction transaction = new Transaction(
                        res.getInt("product_id"),
                        res.getString("string_id"),
                        res.getString("name"),
                        res.getInt("count"),
                        res.getBigDecimal("price")
                    );

                    transactions.add(transaction);
                }
            }
        }

        return transactions;
    }

    // deletes a specific transaction from an order
    protected static void DeleteTransaction(int orderId, Transaction transaction, String tableName, String orderNameId) throws SQLException {

        Querier querier = Querier.GetInstance();

        String sql = "DELETE FROM " + tableName + " WHERE " + orderNameId + " = ? AND product_id = ? AND price = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, orderId);
            stmt.setInt(2, transaction.GetIntId());
            stmt.setBigDecimal(3, transaction.GetPrice());

            querier.Execute(stmt);
        }
    }

    // deletes an order from db using its ID
    protected static void DeleteOrder(int orderId, String tableName, String orderNameId) throws SQLException {

        Querier querier = Querier.GetInstance();

        String sql = "DELETE FROM " + tableName + " WHERE " + orderNameId + " = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, orderId);

            querier.Execute(stmt);
        }
    }

    // updates an orders date and status in db
    protected static void UpdateOrder(Order order, String tableName, String orderNameId) throws SQLException {

    
        if (order.GetId() == null) {throw new IllegalStateException("can not update an order without an ID");}

        if (order.GetDate() == null) {throw new IllegalArgumentException("order date can not bee null");}

        if (order.GetStatus() != OrderStatus.ONGOING && order.GetStatus() != OrderStatus.COMPLETED) {
            throw new IllegalStateException("only ongoing or completed orders can be updated");
        }

        Querier querier = Querier.GetInstance();

        String sql = "UPDATE " + tableName + " SET date = ?, finished = ? WHERE " + orderNameId + " = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setString(1, order.GetDate().toString());
            stmt.setBoolean(2, order.GetStatus() == OrderStatus.COMPLETED);
            stmt.setInt(3, order.GetId());

            querier.Execute(stmt);
        }
    }

    // updates an orders transactions by replacing the existing ones (NOT DONE)
    protected static void UpdateOrderTransactions(Order order, String tableName, String orderNameId) throws SQLException {

        if (order.GetId() == null) {
            throw new IllegalStateException("can not update transactions for an order without an ID");
        }

        if (order.GetStatus() == OrderStatus.DRAFT) {
            throw new IllegalStateException("can not update transactions for a draft order");
        }

        Querier querier = Querier.GetInstance();

        String sql = "DELETE FROM " + tableName + " WHERE " + orderNameId + " = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, order.GetId());

            querier.Execute(stmt);
        }

        InsertTransactions(order.GetId(), order, tableName, orderNameId);


    }
}