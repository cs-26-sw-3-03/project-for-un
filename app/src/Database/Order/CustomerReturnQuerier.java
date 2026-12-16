import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class CustomerReturnQuerier extends ReturnQuerier {

    // creates a customer return and inserts its transactions
    public static CustomerReturnOrder MakeCustomerReturnOrder(CustomerReturnOrder returnOrder) throws SQLException {

        Querier querier = Querier.GetInstance();

        try {
            InsertReturnOrder(returnOrder, "CustomerOrderReturn", "customer_order_id");

            querier.Commit();
            
            return returnOrder;
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            throw e;
        }
    }

    // gets a specific customer return including its transactions
    public static CustomerReturnOrder GetCustomerReturnOrder(int orderId, int returnNum) throws SQLException {

        CustomerReturnOrder returnOrder = new CustomerReturnOrder(orderId, returnNum, null);

        boolean found = GetReturnOrder(returnOrder, "CustomerOrderReturn", "CustomerTransaction", "customer_order_id");

        if (!found) {
            return null;
        }

        return returnOrder;
    }

    // gets all returns belonging to a specific customer order
    public static ArrayList<CustomerReturnOrder> GetCustomerReturnOrders(int orderId) throws SQLException {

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

    // updates the date of an existing customer return
    public static void UpdateCustomerReturnOrder(CustomerReturnOrder returnOrder) throws SQLException {

        Querier querier = Querier.GetInstance();

        try {
            UpdateReturnOrder(returnOrder, "CustomerOrderReturn", "customer_order_id");

            querier.Commit();
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            throw e;
        }
    }

    // updates the transactions of an existing customer return
    public static void UpdateCustomerReturnTransactions(CustomerReturnOrder returnOrder) throws SQLException {

        Querier querier = Querier.GetInstance();

        try {
            UpdateReturnOrderTransactions(returnOrder, "CustomerReturn", "customer_order_id");

            querier.Commit();
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            throw e;
        }
    }

    // deletes an exisiting customer return and its transactions
    public static void DeleteCustomerReturnOrder(CustomerReturnOrder returnOrder) throws SQLException {

        DeleteReturnOrder(returnOrder, "CustomerOrderReturn", "customer_order_id");

        Querier.GetInstance().Commit();
    }
}
