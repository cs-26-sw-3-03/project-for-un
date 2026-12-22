//import duckdb.org.duckdb/.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

//Querier is the link between the program and the database. It is a singleton, as it must maintain a connection to the database at all times.
//It should only be used by intermediate classes, as it needs raw sql strings.

public class Querier {
    private static Querier INSTANCE; 
    private Connection conn;
    
    //Private constructor for singleton
    private Querier() throws SQLException {
        conn = DriverManager.getConnection("jdbc:sqlite:" + System.getProperty("database.path", "Database"));
        conn.setAutoCommit(false);
        Execute("PRAGMA foreign_keys = ON;");
        conn.setAutoCommit(false);
        System.out.println("Made database connection succesfully!");
    }

    public static Querier GetInstance() throws SQLException {
        if(INSTANCE == null)
            INSTANCE = new Querier();
        return INSTANCE;
    }
    
    //Takes some attributemap, and inserts the values for each attribute to the sql statement in attribute definition order
    private void InsertToPreparedStatement(PreparedStatement stmt, IAttributeMap map) throws SQLException {
        int nextIndex = 1;
        for(Attribute attribute : Attribute.values()) {
            if(map.Contains(attribute)) {
                nextIndex += map.AddToPreparedStatement(stmt, nextIndex, attribute);
            }
        }
    } 
    
    //Try to insert values of some attributes to a prepared statement and execute it
    public void Execute(String sql, IAttributeMap attributes) throws SQLException {
        PreparedStatement stmt = conn.prepareStatement(sql);
        InsertToPreparedStatement(stmt, attributes);
        Execute(stmt);
    }
    
    public void Execute(String sql) throws SQLException {
        Execute(sql, new AttributeValueMap());
    }

    public void ExecuteNoCommit(PreparedStatement stmt) throws SQLException {
        conn.setAutoCommit(false);
        try {
            stmt.execute();
        }
        catch(SQLException e) {
            conn.rollback();
            throw(e);
        }
    }

    public void Execute(PreparedStatement stmt) throws SQLException {
        ExecuteNoCommit(stmt);
        conn.commit();
    }
    
    //Same Execute, but we return a ResultSet
    public ResultSet ExecuteQuery(String sql, IAttributeMap attributes) throws SQLException {
        conn.setAutoCommit(false);
        PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        InsertToPreparedStatement(stmt, attributes);
        return ExecuteQuery(stmt);

    }
    
    public ResultSet ExecuteQuery(String sql) throws SQLException {
        return ExecuteQuery(sql, new AttributeValueMap());
    }

    public ResultSet ExecuteQuery(PreparedStatement stmt) throws SQLException {
        conn.setAutoCommit(false);
        try {
            return stmt.executeQuery();
        }
        catch(SQLException e) {
            e.printStackTrace(System.out);
            conn.rollback();
            throw(e);
        }
    }

    public PreparedStatement MakePreparedStatement(String sql) throws SQLException {
        return conn.prepareStatement(sql);
    }

    public PreparedStatement MakePreparedStatement(String sql, boolean returnGeneratedKeys) throws SQLException {
        if (returnGeneratedKeys) {
            return conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        }
        return conn.prepareStatement(sql);
        
    }

    public void Commit() throws java.sql.SQLException {
      conn.commit();
    }

    public void Rollback() throws SQLException {
        conn.rollback();
    }
}
