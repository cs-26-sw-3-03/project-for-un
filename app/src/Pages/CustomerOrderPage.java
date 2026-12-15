import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;

public class CustomerOrderPage extends OrderPage {
  public CustomerOrderPage() {
    super(
      new String[] {"Vare-id", "Produkt navn", "Købspris", "Antal"},
      new String[] {"Status", "Ordre nr.", "Ordre dato", "Leverings dato"}
    );

    getOldOrderTable().addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        showOrderInfo();
      }
    });
  }
  
  private static CustomerOrderPage Instance;
  
  public static CustomerOrderPage getInstance() {
    if (Instance == null) {
      Instance = new CustomerOrderPage();
    }
    return Instance;
  }
  
  @Override
  protected List<? extends Order> fetchOrders() throws SQLException {
    return CustomerOrderQuerier.GetCustomerOrders();
  }
  
  @Override
  protected Order fetchOrder(int id) throws SQLException {
    return CustomerOrderQuerier.GetCustomerOrder(id);
  }

  @Override
  protected void deleteOrder(int id) throws SQLException {
    CustomerOrderQuerier.DeleteCustomerOrder(id);
  }
}
