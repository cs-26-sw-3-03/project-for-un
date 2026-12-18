import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;
import java.time.format.DateTimeFormatter;

public class SupplierOrderQuerier extends OrderQuerier<SupplierOrder> {
    public SupplierOrderQuerier() {
        super("SupplierOrder", "SupplierTransaction", "supplier_order_id");
    }

    // Gets an order from the database, including its transactions
    public SupplierOrder GetOrder(int orderId) throws SQLException {

        Querier querier = Querier.GetInstance();

        String sql = "SELECT date, finished FROM " + super.TABLE_NAME + " WHERE " + super.ORDER_ID_NAME + " = ?";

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
        ArrayList<Transaction> transactions = GetTransactions(orderId);

        for (Transaction transaction : transactions) {
            order.AddTransaction(transaction);
        }

        return order;
    }

    // gets all customer orders from db WITHOUT their transactions
    public ArrayList<SupplierOrder> GetOrders() throws SQLException {

        Querier querier = Querier.GetInstance();

        ArrayList<SupplierOrder> orders = new ArrayList<>();

        String sql = "SELECT " + super.ORDER_ID_NAME + ", date, finished FROM " + super.TABLE_NAME;

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            try (ResultSet res = querier.ExecuteQuery(stmt)) {
                
                // converts each db entry into a SupplierOrder object
                while (res.next()) {

                    int orderId = res.getInt(super.ORDER_ID_NAME);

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
}
