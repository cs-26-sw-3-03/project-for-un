import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;




public class CustomerOrderQuerier extends OrderQuerier {


    // Creates a customer order in the database with the specffied status
    public static CustomerOrder MakeCustomerOrder(CustomerOrder order, OrderStatus status) throws SQLException {

        if (order.GetStatus() != OrderStatus.DRAFT || order.GetId() != null) {
            throw new IllegalStateException("Only draft orders can be created");
        }

        if (status != OrderStatus.ONGOING && status != OrderStatus.COMPLETED) {
            throw new IllegalArgumentException("Invalid order status");
        }
        Querier querier = Querier.GetInstance();

        String sql = "INSERT INTO CustomerOrder (date, finished) VALUES (?, ?)";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql, true)) {

            stmt.setString(1, order.GetDate().toString());
            stmt.setBoolean(2, status == OrderStatus.COMPLETED);

            querier.ExecuteNoCommit(stmt);

            // Gets the automatically generated customer order ID
            try (ResultSet keys = stmt.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new SQLException("Could not get customer order ID");
                }

                int generatedId = keys.getInt(1);

                // sets the generated Id and updates the order status
                if (status == OrderStatus.ONGOING) {
                    order.SetOngoing(generatedId);
                } else {
                    order.SetDone(generatedId);
                }

                // Inserts the transactions using the order ID
                InsertTransactions(order, "CustomerTransaction", "customer_order_id");

                querier.Commit();
            }
        }
        
        return order;
    }

    // Gets all transactions belonging to a specific customer order
    public static ArrayList<Transaction> GetCustomerTransactions(int orderId) throws SQLException {
        return GetTransactions(orderId, "CustomerTransaction", "customer_order_id");
    }

    // gets a customer order from the database, including its transactions
    public static CustomerOrder GetCustomerOrder(int orderId) throws SQLException {

        Querier querier = Querier.GetInstance();

        String sql = "SELECT date, finished FROM CustomerOrder WHERE customer_order_id = ?";

        CustomerOrder order;

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, orderId);

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                //returns null if no customer order with the given id exists
                if (!res.next()) {
                    return null;
                }

                String dateValue = res.getString("date");
                LocalDate date = dateValue == null ? null : LocalDate.parse(dateValue);

                boolean finished = res.getBoolean("finished");

                order = new CustomerOrder(orderId, date, finished);
            }
        } 

        // Gets and adds all transactions belonging to the customer order
        ArrayList<Transaction> transactions = GetCustomerTransactions(orderId);

        for (Transaction transaction : transactions) {
            order.AddTransaction(transaction);
        }

        return order;
    }

    // gets all customer orders from db WITHOUT their transactions
    public static ArrayList<CustomerOrder> GetCustomerOrders() throws SQLException {

        Querier querier = Querier.GetInstance();

        ArrayList<CustomerOrder> orders = new ArrayList<>();

        String sql = "SELECT customer_order_id, date, finished FROM CustomerOrder";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                // converts each db entry into a CustomerOrder object
                while (res.next()) {

                    int orderId = res.getInt("customer_order_id");

                    String dateValue = res.getString("date");
                    LocalDate date = dateValue == null ? null : LocalDate.parse(dateValue);

                    boolean finished = res.getBoolean("finished");

                    CustomerOrder order = new CustomerOrder(orderId, date, finished);

                    orders.add(order);
                }
            }
        }

        return orders;
    }

    // deletes a specific transaction from a customer order
    public static void DeleteCustomerTransaction(int orderId, Transaction transaction) throws SQLException {
        DeleteTransaction(orderId, transaction, "CustomerTransaction", "customer_order_id");
    }


    public static void DeleteCustomerOrder(int orderId) throws SQLException {
        DeleteOrder(orderId, "CustomerOrder", "customer_order_id");
    }

    public static void UpdateCustomerOrder(CustomerOrder order) throws SQLException {
        UpdateOrder(order, "CustomerOrder", "customer_order_id");
    }


}