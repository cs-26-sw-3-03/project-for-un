import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.time.format.DateTimeFormatter;

public class CustomerOrderQuerier extends OrderQuerier<CustomerOrder> {
    public CustomerOrderQuerier() {
        super();
        this.tableName = "CustomerOrder";
        this.orderNameId = "customer_order_id";
    }

    // gets a customer order from the database, including its transactions
    public CustomerOrder GetOrder(int orderId) throws SQLException {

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
                LocalDate date = dateValue == null ? null : LocalDate.parse(dateValue, DateTimeFormatter.ofPattern("d/M/yyyy"));

                boolean finished = res.getBoolean("finished");

                order = new CustomerOrder(orderId, date, finished);
            }
        } 

        // Gets and adds all transactions belonging to the customer order
        ArrayList<Transaction> transactions = GetTransactions(orderId);

        for (Transaction transaction : transactions) {
            order.AddTransaction(transaction);
        }

        return order;
    }

    // gets all customer orders from db WITHOUT their transactions
    public ArrayList<CustomerOrder> GetOrders() throws SQLException {

        Querier querier = Querier.GetInstance();

        ArrayList<CustomerOrder> orders = new ArrayList<>();

        String sql = "SELECT customer_order_id, date, finished FROM CustomerOrder";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                // converts each db entry into a CustomerOrder object
                while (res.next()) {

                    int orderId = res.getInt("customer_order_id");

                    String dateValue = res.getString("date");
                LocalDate date = dateValue == null ? null : LocalDate.parse(dateValue, DateTimeFormatter.ofPattern("d/M/yyyy"));

                    boolean finished = res.getBoolean("finished");

                    CustomerOrder order = new CustomerOrder(orderId, date, finished);

                    orders.add(order);
                }
            }
        }

        return orders;
    }
}
