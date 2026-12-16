import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class SupplierReturnQuerier extends ReturnQuerier{


    // creates a supplier return and inserts its transactions
    public static SupplierReturnOrder MakeSupplierReturnOrder(SupplierReturnOrder returnOrder) throws SQLException {

        Querier querier = Querier.GetInstance();

        try {
            InsertReturnOrder(returnOrder, "SupplierOrderReturn", "supplier_order_id");

            querier.Commit();

            return returnOrder;
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            throw e;
        }
    }

    // gets a specific supplier return including its transactions
    public static SupplierReturnOrder GetSupplierReturnOrder(int orderId, int returnNum) throws SQLException {

        SupplierReturnOrder returnOrder = new SupplierReturnOrder(orderId, returnNum, null);

        boolean found = GetReturnOrder(returnOrder, "SupplierOrderReturn", "SupplierTransaction", "supplier_order_id");

        if (!found) {
            return null;
        }

        return returnOrder;
    }

    public static ArrayList<SupplierReturnOrder> GetSupplierReturnOrders(int orderId) throws SQLException {

        ArrayList<SupplierReturnOrder> returns = new ArrayList<>();

        Querier querier = Querier.GetInstance();

        String sql = "SELECT return_num, date FROM SupplierOrderReturn WHERE supplier_order_id = ?";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, orderId);
        
            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                while (res.next()) {

                    int returnNum = res.getInt("return_num");
                    LocalDate date = LocalDate.parse(res.getString("date"));

                    SupplierReturnOrder returnOrder = new SupplierReturnOrder(orderId, returnNum, date);

                    returns.add(returnOrder);
                }
            }
        }

        return returns;
    }

    // updates the date of an existing supplier return
    public static void UpdateSupplierReturnOrder(SupplierReturnOrder returnOrder) throws SQLException {

        Querier querier = Querier.GetInstance();

        try {
            UpdateReturnOrder(returnOrder, "SupplierOrderReturn", "supplier_order_id");

            querier.Commit();
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            throw e;
        }
    }

    // updates transactions for an existing supplier return
    public static void UpdateSupplierReturnTransactions(SupplierReturnOrder returnOrder) throws SQLException {

        Querier querier = Querier.GetInstance();

        try {
            UpdateReturnOrderTransactions(returnOrder, "SupplierReturn", "supplier_order_id");

            querier.Commit();
        }
        catch (SQLException | RuntimeException e) {
            querier.Rollback();
            throw e;
        }
    }

    public static void DeleteSupplierReturnOrder(SupplierReturnOrder returnOrder) throws SQLException {

        DeleteReturnOrder(returnOrder, "SupplierOrderReturn", "supplier_order_id");

        Querier.GetInstance().Commit();
    }
}
