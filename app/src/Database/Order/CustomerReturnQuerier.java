import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class CustomerReturnQuerier extends ReturnQuerier {

    // creates a customer return and inserts its transactions
    public static CustomerReturn MakeCustomerReturn(CustomerReturn returnObject) throws SQLException {

        Querier querier = Querier.GetInstance();

        try {
            InsertReturnOrder(returnObject, "CustomerOrderReturn", "customer_order_id");

            querier.Commit();
            
            return returnObject;
        }
        catch (SQLExeption | RuntimeException e) {
            querier.Rollback();
            throw e;
        }
    }

    // gets a specific customer return including its transactions
    public static CustomerReturn GetCustomerReturn(int orderId, int returnNum) throws SQLException {

        CustomerReturn returnObject = new CustomerReturn(orderId, returnNum, null);

        GetReturnOrder(returnObject, "CustomerOrderReturn", "CustomerTransaction", "customer_order_id");

        return returnObject;
    }

    // gets all returns belonging to a specific customer order
    public static ArrayList<CustomerReturn> GetCustomerReturns(int orderId) throws SQLException {

        ArrayList<CustomerReturn> returns = new ArrayList<>();

        Querier querier = Querier.GetInstance();

        String sql = "SELECT return_num, date FROM CustomerOrderReturn WHERE customer_order_id = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, orderId);

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                while (res.next()) {

                    int returnNum = res.getInt("return_num");
                    LocalDate date = LocalDate.parse(res.getString("date"));

                    CustomerReturn returnObject = new CustomerReturn(orderId, returnNum, date);

                    returns.add(returnObject);
                }
            }
        }

        return returns;
    }

    // updates the date of an existing customer return
    public static void UpdateCustomerReturn(CustomerReturn returnObject) throws SQLException {

        Querier querier = Querier.GetInstance();

        try {
            UpdateReturnOrder(returnObject, "CustomerOrderReturn", "customer_order_id");

            querier.Commit();
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            throw e;
        }
    }

    // updates the transactions of an existing customer return
    public static void UpdateCustomerReturnTransactions(CustomerReturn returnObject) throws SQLException {

        Querier querier = Querier.GetInstance();

        try {
            UpdateReturnOrderTransactions(returnObject, "CustomerReturn", "customer_order_id");

            querier.Commit();
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            throw e;
        }
    }
}
