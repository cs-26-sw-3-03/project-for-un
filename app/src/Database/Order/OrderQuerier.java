import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

// Provides database operations for customer and supplier orders
public abstract class OrderQuerier<O extends Order> {
    protected final String TABLE_NAME;
    protected final String TRANSACTION_TABLE_NAME;
    protected final String ORDER_ID_NAME;
    
    
    protected OrderQuerier(String tableName, String transactionTableName, String orderIdName) {
        this.TABLE_NAME = tableName;
        this.TRANSACTION_TABLE_NAME = transactionTableName;
        this.ORDER_ID_NAME = orderIdName;
    }
    
    // This clsas groups transactions with the same product ID and price
    private static class TransactionKey {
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
    private void InsertTransactions(O order) throws SQLException {

        Querier querier = Querier.GetInstance();

        // Here maps each unique product and price combination to its totaly quantity
        HashMap<TransactionKey, Integer> groupedTransactions = new HashMap<>();

        for (Transaction transaction : order.GetTransactions()) {
            if(transaction == null)
                continue;

            TransactionKey key = new TransactionKey(transaction.GetIntId(), transaction.GetPrice());

            // Adds the transaction quantity to an existing key or creates a new entry
            groupedTransactions.merge(key, transaction.GetCount(), Integer::sum);
        }

        int transactionCount = groupedTransactions.size();

        if (transactionCount == 0)
            return;

        StringBuilder sql = new StringBuilder(
            "INSERT INTO " + TRANSACTION_TABLE_NAME + " (" + ORDER_ID_NAME + ", product_id, count, price) VALUES "
        );
        
        for (int i = 0; i < transactionCount; i++) {
            if (i > 0) {
                sql.append(", ");
            }

            sql.append("(?, ?, ?, ?)");
        }
        sql.append(";");

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql.toString())) {
            int parameterIndex = 1;

            for (Map.Entry<TransactionKey, Integer> entry : groupedTransactions.entrySet()) {
                TransactionKey key = entry.getKey();
                int totalCount = entry.getValue();

                stmt.setInt(parameterIndex++, order.GetId());
                stmt.setInt(parameterIndex++, key.productId);
                stmt.setInt(parameterIndex++, totalCount);
                stmt.setBigDecimal(parameterIndex++, key.price);
            }

            querier.ExecuteNoCommit(stmt);
        }
        catch(SQLException e) {
            querier.Rollback();
            throw e;
        }
    }

    // Get transaction details and product information for a specific order
    // Each returned row is then converted into a transaction object
    protected ArrayList<Transaction> GetTransactions(int orderId) throws SQLException {
        Querier querier = Querier.GetInstance();

        ArrayList<Transaction> transactions = new ArrayList<>();

        String sql = "SELECT t.product_id, t.count, t.price, p.string_id, p.name FROM " + TRANSACTION_TABLE_NAME + " t JOIN Product p ON t.product_id = p.int_id WHERE t." + ORDER_ID_NAME + " = ?";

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
    public void DeleteTransaction(int orderId, Transaction transaction) throws SQLException {
  
        transaction.SetCount(-transaction.GetCount());
        UpdateProductCount(transaction);


        Querier querier = Querier.GetInstance();

        String sql = "DELETE FROM " + TRANSACTION_TABLE_NAME + " WHERE " + ORDER_ID_NAME + " = ? AND product_id = ? AND price = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, orderId);
            stmt.setInt(2, transaction.GetIntId());
            stmt.setBigDecimal(3, transaction.GetPrice());

            querier.Execute(stmt);
        }
        catch(SQLException e) {
            querier.Rollback();
            throw e;
        }
    }

    // deletes an order from db using its ID
    public void DeleteOrder(int orderId) throws SQLException {

        for (Transaction t : GetOrder(orderId).GetTransactions()) {
            DeleteTransaction(orderId, t);
        }

        Querier querier = Querier.GetInstance();

        String sql = "DELETE FROM " + TABLE_NAME + " WHERE " + ORDER_ID_NAME + " = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, orderId);

            querier.Execute(stmt);
        }
        catch(SQLException e) {
            querier.Rollback();
            throw e;
        }
    }

    // updates an orders date and status in db
    public void UpdateOrder(O order) throws SQLException {
        if (order.GetId() == null) {throw new IllegalStateException("can not update an order without an ID");}

        if (order.GetStatus() != OrderStatus.ONGOING && order.GetStatus() != OrderStatus.COMPLETED) {
            throw new IllegalStateException("only ongoing or completed orders can be updated");
        }

        Querier querier = Querier.GetInstance();

        String sql = "UPDATE " + TABLE_NAME + " SET date = ?, finished = ? WHERE " + ORDER_ID_NAME + " = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setString(1, order.GetDate() == null ? null : order.GetDate().toString());
            stmt.setBoolean(2, order.GetStatus() == OrderStatus.COMPLETED);
            stmt.setInt(3, order.GetId());

            querier.Execute(stmt);
        }
        catch(SQLException e) {
            querier.Rollback();
            throw e;
        }

        // Update stock count of products, labels and buttons
        ArrayList<Transaction> orderTransactions = order.GetTransactions();
        for (Transaction t : orderTransactions) {
            try {
              UpdateProductCount(t);
              UpdateConsumableCount(t);
            } catch (SQLException sqlE) {
              // e.printStackTrace();
              querier.Rollback();
              throw sqlE;
            }
        }
    }

    protected void UpdateProductCount(Transaction t) throws SQLException {
        Set<Attribute> attributeSet = new HashSet<Attribute>(Arrays.asList(Attribute.COUNT));
        Product p = ProductQuerier.GetProduct(t.GetIntId(), attributeSet);

        AttributeValueMap map = new AttributeValueMap();
        map.Put(Attribute.COUNT, p.GetInt(Attribute.COUNT) + t.GetCount());
        
        ProductQuerier.SetAttributes(t.GetIntId(), map);
    }

    protected void UpdateConsumableCount(Transaction t) throws SQLException {
        Product p = ProductQuerier.GetProduct(t.GetIntId());
        int labelCost = p.GetInt(Attribute.LABEL_COST) * t.GetCount();
        int buttonCost = p.GetInt(Attribute.BUTTON_COST) * t.GetCount();

        String setSql = "UPDATE Supplier SET label_stock = label_stock + ? , button_stock = button_stock + ? WHERE supplier_id = 0;";
        PreparedStatement stm = Querier.GetInstance().MakePreparedStatement(setSql);
        stm.setInt(1, labelCost);
        stm.setInt(2, buttonCost);
        Querier.GetInstance().ExecuteNoCommit(stm);
    }

    // updates an orders transactions by replacing the existing ones (NOT DONE)
    public void UpdateOrderTransactions(O order) throws SQLException {
        if (order.GetId() == null) {
            throw new IllegalStateException("can not update transactions for an order without an ID");
        }

        if (order.GetStatus() == OrderStatus.DRAFT) {
            throw new IllegalStateException("can not update transactions for a draft order");
        }

        Querier querier = Querier.GetInstance();

        String sql = "DELETE FROM " + TRANSACTION_TABLE_NAME + " WHERE " + ORDER_ID_NAME + " = ?";
        
        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {
            stmt.setInt(1, order.GetId());
            querier.ExecuteNoCommit(stmt);
        }
        catch(SQLException e) {
            querier.Rollback();
            throw e;
        }
        
        InsertTransactions(order);

        querier.Commit();
    }
    
    
    // Creates an order in the database, gets the generated order ID and inserts the order's transactions
    public O MakeOrder(O order, OrderStatus status) throws SQLException {

        if (order.GetStatus() != OrderStatus.DRAFT || order.GetId() != null) {
            throw new IllegalStateException("only draft orders can be created");
        }

        Querier querier = Querier.GetInstance();

        String sql = "INSERT INTO " + TABLE_NAME + " (date, finished) VALUES (?, ?)";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql, true)) {

            stmt.setString(1, order.GetDate().toString());
            stmt.setBoolean(2, status == OrderStatus.COMPLETED);

            try {
                querier.ExecuteNoCommit(stmt);
            }
            catch(SQLException e) {
                querier.Rollback();
                throw e;
            }

            // Here gets the auto generated order ID
            try (ResultSet keys = stmt.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException("Could not get " + ORDER_ID_NAME);
                }

                int generatedId = keys.getInt(1);

                // sets the generated Id and updates the order status
                if (status == OrderStatus.ONGOING)
                    order.SetOngoing(generatedId);
                else
                    order.SetDone(generatedId);

                // Inserts the transactions using the generated order Id
                InsertTransactions(order);

                querier.Commit();
            }
        }      

        // Update stock count of products, labels and buttons
        ArrayList<Transaction> orderTransactions = order.GetTransactions();
        for (Transaction t : orderTransactions) {
            try {
                UpdateProductCount(t);
                UpdateConsumableCount(t);
            } catch (SQLException sqlE) {
                // e.printStackTrace();
                querier.Rollback();
                throw sqlE;
            }
        }

        return order;
    }
    
    public abstract O GetOrder(int orderId) throws SQLException;
    
    public abstract ArrayList<O> GetOrders() throws SQLException;
}
