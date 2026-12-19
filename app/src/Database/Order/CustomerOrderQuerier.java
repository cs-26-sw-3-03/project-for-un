import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.time.format.DateTimeFormatter;

public class CustomerOrderQuerier extends OrderQuerier<CustomerOrder> {
    public CustomerOrderQuerier() {
        super("CustomerOrder", "CustomerTransaction", "customer_order_id");
    }

    protected String GetInsertSql() {
        return "INSERT INTO " + TABLE_NAME + " (date, finished) VALUES (?, ?);";
    }
    
    protected void InsertToInsertStatement(CustomerOrder order, OrderStatus status, PreparedStatement stmt) throws SQLException {
        stmt.setString(1, order.GetDate().toString());
        stmt.setBoolean(2, status == OrderStatus.COMPLETED);
    }
    
    
    protected String GetUpdateSql() {
        return "UPDATE " + TABLE_NAME + " SET date = ?, finished = ? WHERE " + ORDER_ID_NAME + " = ?;";
    }
    
    protected void InsertToUpdateStatement(CustomerOrder order, PreparedStatement stmt) throws SQLException {
        stmt.setString(1, order.GetDate() == null ? null : order.GetDate().toString());
        stmt.setString(2, order.GetDeliveryDate() == null ? null : order.GetDeliveryDate().toString());
        stmt.setInt(3, order.GetId());
    }

    // gets a customer order from the database, including its transactions
    public CustomerOrder GetOrder(int orderId) throws SQLException {

        Querier querier = Querier.GetInstance();

        String sql = "SELECT date, finished FROM " + super.TABLE_NAME + " WHERE " + super.ORDER_ID_NAME + " = ?";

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
        List<Transaction> transactions = GetTransactions(orderId);

        for (Transaction transaction : transactions) {
            order.AddTransactionFromDB(transaction);
        }

        return order;
    }

    // gets all customer orders from db WITHOUT their transactions
    public List<CustomerOrder> GetOrders() throws SQLException {

        Querier querier = Querier.GetInstance();

        ArrayList<CustomerOrder> orders = new ArrayList<>();

        String sql = "SELECT " + super.ORDER_ID_NAME + ", date, finished FROM " + super.TABLE_NAME;

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                // converts each db entry into a CustomerOrder object
                while (res.next()) {

                    int orderId = res.getInt(super.ORDER_ID_NAME);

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
    
    //Customer orders do not affect consumable count
    protected void UpdateConsumableCount(Transaction t) throws SQLException {
        return;
    }
}
