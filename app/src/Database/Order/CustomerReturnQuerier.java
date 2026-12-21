import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class CustomerReturnQuerier extends ReturnQuerier<CustomerReturnOrder> {
    public CustomerReturnQuerier() {
        super("CustomerOrderReturn", "CustomerTransaction", "CustomerReturn", "customer_order_id");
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

        String sql = "SELECT return_num, date FROM " + super.TABLE_NAME + " WHERE " + super.ORDER_ID_NAME + " = ?";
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
