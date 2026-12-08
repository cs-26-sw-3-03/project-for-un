import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class ReturnQuerier {

    // inserts a return into the db and assigns its return num
    protected static void InsertReturn(Return returnObject, String tableName, String orderNameId) throws SQLException {

        if (returnObject.GetDate() == null) {
            throw new IllegalStateException("a return must have a date");        
        }

        if (returnObject.GetReturnNum() != null) {
            throw new IllegalStateException("return has already been assigned a return number");
        }

        Querier querier = Querier.GetInstance();


        // Inserts a return and calculates with help of COALESCE(MAX(), 0) + 1 the next number for the specific order
        String sql = "INSERT INTO " + tableName + " (" + orderNameId + ", return_num, date) " + "VALUES (?, (SELECT COALESCE(MAX(return_num), 0) + 1 FROM " + tableName + " WHERE " + orderNameId + " = ?), ?) " + "RETURNING return_num";

        try (PreparedStatement stmt = querier.MakePreparedStatement(sql)) {

            stmt.setInt(1, returnObject.GetOrderId());
            stmt.setInt(2, returnObject.GetOrderId());
            stmt.setString(3, returnObject.GetDate().toString());

            try (ResultSet res = querier.ExecuteQuery(stmt)) {

                if (!res.next()) {
                    throw new SQLException("could not get generated return num");
                }

                // gets the generated return number and assigns it to the return object
                int returnNum = res.getInt("return_num");

                returnObject.SetReturnNum(returnNum);
            }
        }
    } 
}
