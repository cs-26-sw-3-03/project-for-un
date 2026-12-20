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
    
    protected String GetInsertSql() {
        return "INSERT INTO " + TABLE_NAME + " (date, delivery_date, finished) VALUES (?, ?, ?);";
    }
    
    protected void InsertToInsertStatement(SupplierOrder order, OrderStatus status, PreparedStatement stmt) throws SQLException {
        System.out.println("Delivery date is " + order.GetDeliveryDate());
        stmt.setString(1, order.GetDate() == null ? null : order.GetDate().toString());
        stmt.setString(2, order.GetDeliveryDate() == null ? null : order.GetDeliveryDate().toString());
        stmt.setBoolean(3, status == OrderStatus.COMPLETED);
    }
    
    protected String GetUpdateSql() {
        return "UPDATE " + TABLE_NAME + " SET date = ?, delivery_date = ?, finished = ? WHERE " + ORDER_ID_NAME + " = ?;";
    }
    
    protected void InsertToUpdateStatement(SupplierOrder order, PreparedStatement stmt) throws SQLException {
        stmt.setString(1, order.GetDate() == null ? null : order.GetDate().toString());
        stmt.setString(2, order.GetDeliveryDate() == null ? null : order.GetDeliveryDate().toString());
        stmt.setBoolean(3, order.GetStatus() == OrderStatus.COMPLETED);
        stmt.setInt(4, order.GetId());
    }

    // Gets an supplier order from the database, including its transactions
    public SupplierOrder GetOrder(int orderId) throws SQLException {

        Querier querier = Querier.GetInstance();

        String sql = "SELECT date, delivery_date, finished FROM " + super.TABLE_NAME + " WHERE " + super.ORDER_ID_NAME + " = ?";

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
                
                String deliveryDateValue = res.getString("delivery_date");
                LocalDate deliveryDate = deliveryDateValue == null ? null : LocalDate.parse(deliveryDateValue);

                boolean finished = res.getBoolean("finished");

                order = new SupplierOrder(orderId, date, deliveryDate, finished);
            }
        }

        // Gets and adds all transactions belonging to the supplier order
        List<Transaction> transactions = GetTransactions(orderId);

        for (Transaction transaction : transactions) {
            order.AddTransactionFromDB(transaction);
        }

        return order;
    }

    // gets all customer orders from db WITHOUT their transactions
    public List<SupplierOrder> GetOrders() throws SQLException {

        Querier querier = Querier.GetInstance();

        ArrayList<SupplierOrder> orders = new ArrayList<>();

        String sql = "SELECT " + super.ORDER_ID_NAME + ", date, delivery_date, finished FROM " + super.TABLE_NAME;

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            try (ResultSet res = querier.ExecuteQuery(stmt)) {
                
                // converts each db entry into a SupplierOrder object
                while (res.next()) {

                    int orderId = res.getInt(super.ORDER_ID_NAME);

                    String dateValue = res.getString("date");
                    LocalDate date = dateValue == null ? null : LocalDate.parse(dateValue);

                    String deliveryDateValue = res.getString("delivery_date");
                    LocalDate deliveryDate = deliveryDateValue == null ? null : LocalDate.parse(deliveryDateValue);

                    boolean finished = res.getBoolean("finished");

                    SupplierOrder order = new SupplierOrder(orderId, date, deliveryDate, finished);

                    orders.add(order);
                }
            }
        }

        return orders;
    }
    
    //Expects an attribute in "database mode"
    protected void UpdateConsumableCount(Transaction t) throws SQLException {
        Product p = ProductQuerier.GetProduct(t.GetIntId());
        int labelCost = p.GetInt(Attribute.LABEL_COST) * t.GetCount();
        int buttonCost = p.GetInt(Attribute.BUTTON_COST) * t.GetCount();

        String setSql = "UPDATE Supplier SET label_stock = label_stock - ? , button_stock = button_stock - ? WHERE supplier_id = 0;";
        PreparedStatement stm = Querier.GetInstance().MakePreparedStatement(setSql);
        stm.setInt(1, labelCost);
        stm.setInt(2, buttonCost);
        Querier.GetInstance().ExecuteNoCommit(stm);
    }
}
