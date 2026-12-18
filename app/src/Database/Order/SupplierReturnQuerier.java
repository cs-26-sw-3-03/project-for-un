import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class SupplierReturnQuerier extends ReturnQuerier<SupplierReturnOrder> {
    public SupplierReturnQuerier() {
        super();
        this.SetTableName("SupplierOrderReturn");
        this.SetOrderNameId("supplier_order_id");
        this.SetTransactionTableName("SupplierTransaction");
    }

    // gets a specific supplier return including its transactions
    public SupplierReturnOrder GetReturnOrder(int orderId, int returnNum) throws SQLException {
        SupplierReturnOrder returnOrder = new SupplierReturnOrder(orderId, returnNum, null);

        boolean found = GetReturnOrderHelper(returnOrder);

        if (!found)
            return null;

        return returnOrder;
    }

    // gets all returns belonging to a specific supplier order
    public ArrayList<SupplierReturnOrder> GetReturnOrders(int orderId) throws SQLException {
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
}
