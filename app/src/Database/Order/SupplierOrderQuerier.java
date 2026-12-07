import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class SupplierOrderQuerier extends OrderQuerier {

    // Creates a supplier order in the database, gets the generated order ID and inserts the order's transactions
    public static SupplierOrder MakeSupplierOrder(SupplierOrder order) throws SQLException {

        if (order.GetStatus() != OrderStatus.DRAFT || order.GetId() != null) {
            throw new IllegalStateException("only draft orders can be create");
        }

        Querier querier = Querier.GetInstance();

        String sql = "INSERT INTO SupplierOrder (date, finished) VALUES (?, ?)";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql, true)) {

            stmt.setString(1, order.GetDate().toString());
            stmt.setBoolean(2, false);

            querier.ExecuteNoCommit(stmt);

            // Here gets the auto generated supplier order ID
            try (ResultSet keys = stmt.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException("Could not get supplier order ID");
                }

                int generatedId = keys.getInt(1);

                order.SetOngoing(generatedId);

                // Inserts the transactions using the generated order Id
                InsertTransactions(order, "SupplierTransaction", "supplier_order_id");

                querier.Commit();
            }
        }      

        return order;
    }

    // Gets all transactions belonging to a specific supplier order
    public static ArrayList<Transaction> GetSupplierTransactions(int orderId) throws SQLException {
        return GetTransactions(orderId, "SupplierTransaction", "supplier_order_id");
    }

    // Gets a supplier order from the database, including its transactions
    public static SupplierOrder GetSupplierOrder(int orderId) throws SQLException {

        Querier querier = Querier.GetInstance();

        String sql = "SELECT date, finished FROM SupplierOrder WHERE supplier_order_id = ?";

        SupplierOrder order;

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, orderId);

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                // Returns null if no supplier order with the given Id exists
                if (!res.next()) {
                    return null;
                }

                String dateValue = res.getString("date");
                LocalDate date = dateValue == null ? null : LocalDate.parse(dateValue);

                boolean finished = res.getBoolean("finished");

                order = new SupplierOrder(orderId, date, finished);
            }
        }

        // Gets and adds all transactions belonging to the supplier order
        ArrayList<Transaction> transactions = GetSupplierTransactions(orderId);

        for (Transaction transaction : transactions) {
            order.AddTransaction(transaction);
        }

        return order;
    }


    public static ArrayList<SupplierOrder> GetSupplierOrders() throws SQLException {

        Querier querier = Querier.GetInstance();

        ArrayList<SupplierOrder> orders = new ArrayList<>();

        String sql = "SELECT supplier_order_id, date, finished FROM SupplierOrder";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            try (ResultSet res = querier.ExecuteQuery(stmt)) {
                
                // converts each db entry into a SupplierOrder object
                while (res.next()) {

                    int orderId = res.getInt("supplier_order_id");

                    String dateValue = res.getString("date");
                    LocalDate date = dateValue == null ? null : LocalDate.parse(dateValue);

                    boolean finished = res.getBoolean("finished");

                    SupplierOrder order = new SupplierOrder(orderId, date, finished);

                    orders.add(order);
                }
            }
        }

        return orders;
    }

    // delete a specific transaction from a supplier order
    public static void DeleteSupplierTransaction(int orderId, Transaction transaction) throws SQLException {
        DeleteTransaction(orderId, transaction, "SupplierTransaction", "supplier_order_id");
    }

    public static void DeleteSupplierOrder(int orderId) throws SQLException {
        DeleteOrder(orderId, "SupplierOrder", "supplier_order_id");
    }

    public static void UpdateSupplierOrder(SupplierOrder order) throws SQLException {
        UpdateOrder(order, "SupplierOrder", "supplier_order_id");
    }
}
