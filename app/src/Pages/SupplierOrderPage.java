import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;


public class SupplierOrderPage extends OrderPage {
  public SupplierOrderPage() {
    
    super(
      new String[] {"Vare-id", "Produkt navn", "Købspris", "Antal"},
      new String[] {"Status", "Ordre nr.", "Ordre dato", "Leverings dato"}
    );
  
    JButton cancel = new JButton("Annuller");
    cancel.addActionListener(e -> cancelOrder());
    JButton create = new JButton("Lav ordre");
    create.addActionListener(e -> {
      if (createOrder()) saveOrder();
    });

    getTopButtons().add(cancel, 0);
    getTopButtons().add(create, 1);

    JButton returnButton = new JButton("Returner vare");
    returnButton.addActionListener(e -> openDraft());
    getBottomButtons().add(returnButton);

    getOldOrderTable().addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) openDraft();
      }
    });

    getNewOrderModel().addTableModelListener(e -> {
      if (e.getColumn() == 0) fillProductRow(e.getFirstRow());
    });

        getNewOrderModel().addTableModelListener(e -> {
      if (e.getColumn() == 0) fillProductRow(e.getFirstRow());
    });
    addProductsToNewOrder(getSelectedProductIds());

    addRemoveButtons();

    if (lastPage != null) {
      String name = lastPage.saveDraft();
      if (name != null) addDraftRow(name);
    }
    lastPage = this;
  }

  private static final Map<String, List<Object[]>> drafts = new LinkedHashMap<>();
  private static int draftCount = 0;
  private static SupplierOrderPage lastPage;

  public String saveDraft() {
    stopEditing();
    DefaultTableModel model = getNewOrderModel();
    List<Object[]> rows = new ArrayList<>();

    for (int r = 0; r < model.getRowCount(); r++) {
      if (isBlank(model.getValueAt(r, 0)) && isBlank(model.getValueAt(r, 3))) continue;

      Object[] row = new Object[model.getColumnCount()];
      for (int c = 0; c < row.length; c++) row[c] = model.getValueAt(r, c);
      rows.add(row);
    }

    if (rows.isEmpty()) return null;

    draftCount++;
    String name = "Kladde " + draftCount;
    drafts.put(name, rows);
    return name;
  }

  private void openSavedDraft(int row) {
    String unfinished = saveDraft();
    if (unfinished != null) addDraftRow(unfinished);

    List<Object[]> rows = drafts.remove(oldOrders().getValueAt(row, 1).toString());
    oldOrders().removeRow(row);

    showNewOrder();
    DefaultTableModel model = getNewOrderModel();
    model.setRowCount(0);
    for (Object[] r : rows) model.addRow(r);
    addRemoveButtons();
  }

  private DefaultTableModel oldOrders() {
    return (DefaultTableModel) getOldOrderTable().getModel();
  }

  private void addDraftRow(String name) {
    oldOrders().addRow(new Object[] {OrderStatus.DRAFT, name, "", ""});
  }

  private void saveOrder() {
    DefaultTableModel model = getNewOrderModel();
    SupplierOrder order = new SupplierOrder(LocalDate.now());

    for (int r = 0; r < model.getRowCount(); r++) {
      if (isBlank(model.getValueAt(r, 0))) continue;  

      String id = model.getValueAt(r, 0).toString().trim();
      String name = model.getValueAt(r, 1).toString();
      BigDecimal price = (BigDecimal) model.getValueAt(r, 2);
      int count = Integer.parseInt(model.getValueAt(r, 3).toString().trim());

      order.AddTransaction(new Transaction(Integer.parseInt(id), id, name, count, price));
    }

    try {
      SupplierOrderQuerier.MakeSupplierOrder(order);
    } catch (SQLException e) {
      e.printStackTrace();
      JOptionPane.showMessageDialog(this, "Kunne ikke gemme ordren", "Fejl", JOptionPane.ERROR_MESSAGE);
      return;
    }
    /*
    LocalDate date = readDeliveryDate();
    if (date != null) {
      try {
        deliveryDates().Save(order.GetId(), date);
      } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Ordren er gemt, men ikke leveringsdatoen", "Fejl", JOptionPane.ERROR_MESSAGE);
      }
    }
    */
    clearDeliveryDate();
    loadOldOrders(); 
    highlightOrder(order.GetId());       
    model.setRowCount(0);  
    model.setRowCount(1);
    addRemoveButtons();
  }
  
  private void deleteOrder() {
    int row = getOldOrderTable().getSelectedRow();
    if (row == -1) {
      JOptionPane.showMessageDialog(this, "Vælg en ordre, der skal slettes");
      return;
    }

    String number = getOldOrderTable().getValueAt(row, 1).toString();
  }
  
  @Override
  protected List<? extends Order> fetchOrders() throws SQLException {
    return SupplierOrderQuerier.GetSupplierOrders();
  }

  @Override
  protected Order fetchOrder(int id) throws SQLException {
    return SupplierOrderQuerier.GetSupplierOrder(id);
  }

  @Override
  protected void deleteOrder(int id) throws SQLException {
    SupplierOrderQuerier.DeleteSupplierOrder(id);
  }

  @Override
  protected void loadOldOrders() {
    super.loadOldOrders();
    for (String name : drafts.keySet()) addDraftRow(name);
  }

  @Override
  protected void openDraft() {
    int row = getOldOrderTable().getSelectedRow();
    if(row != -1 && drafts.containsKey(oldOrders().getValueAt(row, 1).toString())) {
      openSavedDraft(row);
    } else {
      super.openDraft();
    }
  }

  @Override
  protected boolean deleteDraft(String number) {
    return drafts.remove(number) != null;
  }

  private static SupplierOrderPage Instance;

  public static SupplierOrderPage getInstance() {
    if (Instance == null) {
      Instance = new SupplierOrderPage();
    }
    return Instance;
  }

  public static List<Integer> getSelectedProductIds() {
    List<Integer> ids = new ArrayList<>();
    for (Object stringId : HighlightManager.GetHighlightProducts()) {
      if (stringId == null) continue;
      Integer intId = IdLinker.idMap.get(stringId.toString());
      if (intId != null && !ids.contains(intId)) ids.add(intId);
    }

    return ids;
  }

  private void addProductsToNewOrder(List<Integer> ids) {
    if (ids.isEmpty()) return;
    DefaultTableModel model = getNewOrderModel();

    if (model.getRowCount() == 1 && isBlank(model.getValueAt(0, 0))) model.setRowCount(0);

    for (int id : ids) {
      try {
          Product p = ProductQuerier.GetProduct(id);
          if (p == null) continue;
          model.addRow(new Object[] {
            id, 
            p.GetString(Attribute.NAME),
            p.GetDecimal(Attribute.BUY_PRICE),
            null
          }); 
      } catch (SQLException e) {
        e.printStackTrace();
      }
    }
    if (model.getRowCount() == 0) model.setRowCount(1);
    addRemoveButtons();
  }
}