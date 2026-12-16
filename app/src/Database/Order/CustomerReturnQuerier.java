import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class CustomerReturnQuerier extends ReturnQuerier<CustomerReturnOrder> {
    public CustomerReturnQuerier() {
        super();
        this.tableName = "CustomerOrderReturn";
        this.orderNameId = "customer_order_id";
        this.transactionTableName = "CustomerTransaction";
    }

    // gets a specific customer return including its transactions
    public CustomerReturnOrder GetReturnOrder(int orderId, int returnNum) throws SQLException {
        CustomerReturnOrder returnOrder = new CustomerReturnOrder(orderId, returnNum, null);

        boolean found = GetReturnOrderHelper(returnOrder);

        if (!found)
            return null;

        return returnOrder;
    }

    // gets all returns belonging to a specific customer order
    public List<CustomerReturnOrder> GetReturnOrders(int orderId) throws SQLException {
        ArrayList<CustomerReturnOrder> returns = new ArrayList<>();
        Querier querier = Querier.GetInstance();

        String sql = "SELECT return_num, date FROM CustomerOrderReturn WHERE customer_order_id = ?";
        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {
            stmt.setInt(1, orderId);

            try (ResultSet res = querier.ExecuteQuery(stmt)) {
                while (res.next()) {
                    int returnNum = res.getInt("return_num");
                    LocalDate date = LocalDate.parse(res.getString("date"));

                    CustomerReturnOrder returnOrder = new CustomerReturnOrder(orderId, returnNum, date);

                    returns.add(returnOrder);
                }
            }
        }

        return returns;
    }
}
