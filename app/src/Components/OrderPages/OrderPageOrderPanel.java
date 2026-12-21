import java.awt.*;
import java.awt.event.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.*;
import java.util.*;
import java.util.List;
import java.math.BigDecimal;
import java.lang.NumberFormatException;
import javax.swing.*;
import javax.swing.table.*;

public abstract class OrderPageOrderPanel<O extends Order, R extends ReturnOrder> extends OrderPageTopPanel<O> {
    private JTable table;
    private AbstractTableModel tableModel;
    
    protected O order;
    protected OrderQuerier<O> querier;
    protected ReturnQuerier<R> returnQuerier;
    protected OrderPage<O, R> orderPage;
    private Attribute priceAttribute;

    private boolean editable;
    
    private JLabel orderNumberField;
    private JLabel orderDateField;
    
    private TableColumn buttonColumn;
    
    public static final int BUTTON_COLUMN = 0;
    public static final int ID_COLUMN = 1;
    public static final int NAME_COLUMN = 2;
    public static final int PRICE_COLUMN = 3;
    public static final int COUNT_COLUMN = 4;
    
    public static final int COLUMN_COUNT = 5;
    
    protected static final Dimension ORDER_NUMBER_FIELD_SIZE = new Dimension(50, 20);
    protected static final Dimension DATE_FIELD_SIZE = new Dimension(100, 20);
    
    public OrderPageOrderPanel(O order, OrderQuerier<O> querier, ReturnQuerier<R> returnQuerier, OrderPage<O, R> orderPage, Attribute priceAttribute) {
        setLayout(new BorderLayout());
        if(order == null) {
            String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_NO_ORDER_FAIL);
            JOptionPane.showMessageDialog(this, errorMessage[0], errorMessage[1], JOptionPane.ERROR_MESSAGE);
            orderPage.OpenDraftOrder();
            return;
        }
        this.order = order;
        this.querier = querier;
        this.returnQuerier = returnQuerier;
        this.editable = order.GetStatus() == OrderStatus.DRAFT;
        RemoveDraftTransaction();
        if(editable)
            AddDraftTransaction();
        this.orderPage = orderPage;
        this.priceAttribute = priceAttribute;
        
        JPanel header = new JPanel(new WrapLayout(FlowLayout.LEFT));
        AddTextFieldsToHeader(header);
        add(header, BorderLayout.NORTH);
        
        table = new JTable();
        tableModel = new AbstractTableModel() {
            public int getRowCount() {
                return order.GetTransactions().size();
            }
            
            public int getColumnCount() {
                return COLUMN_COUNT;
            }
            
            public Object getValueAt(int row, int column) {
                Transaction t = order.GetTransactions().get(row);
                if(t == null)
                    return null;
                
                switch(column) {
                    case BUTTON_COLUMN:
                        return null;
                    case ID_COLUMN:
                        return t.GetStringId();
                    case NAME_COLUMN:
                        return t.GetProductName();
                    case PRICE_COLUMN:
                        return t.GetPrice().toString().replace(".", ",");
                    case COUNT_COLUMN:
                        return t.GetCount();
                    default:
                        System.out.println("Asked for value of non-existant column");
                        return null;
                }
            }
            
            public boolean isCellEditable(int row, int column) {
                switch(column) {
                    case BUTTON_COLUMN: case ID_COLUMN:
                        return editable;
                    case COUNT_COLUMN: case PRICE_COLUMN:
                        return order.GetTransactions().get(row) != null && editable;
                    case NAME_COLUMN:
                        return false;
                    default:
                        System.out.println("Asked for editability of non-existant column");
                        return false;
                }
            }
            
            public void setValueAt(Object value, int row, int column) {
                switch(column) {
                    case BUTTON_COLUMN:
                        return;

                    case ID_COLUMN:
                        List<Transaction> transactions = order.GetTransactions();
                    
                        if(value == null || ((String) value).equals("")) {
                            transactions.remove(row);
                        }
                        else {
                            Product p = FetchProduct((String) value);
                            if(p == null)
                                return;
                            
                            Transaction t = new Transaction(p.GetId(), (String) value, p.GetString(Attribute.NAME), 0, p.GetDecimal(priceAttribute));
                            transactions.set(row, t);
                        }
                        
                        AddDraftTransaction();
                        table.revalidate();
                        table.repaint();
                        return;
                        
                    case COUNT_COLUMN:
                        //Error handling missing
                        order.GetTransactions().get(row).SetCount(Integer.valueOf((String) value));
                        return;
                        
                    case PRICE_COLUMN:
                        try {
                            order.GetTransactions().get(row).SetPrice(new BigDecimal(((String) value).replace(",", ".")));
                        }
                        catch(NumberFormatException e) {
                            e.printStackTrace();
                        }
                        return;
                    default:
                        System.out.println("Tried to edit non-existant/uneditable column");
                        return;
                }
            }
            
            public String getColumnName(int column) {
            String[] headerNames = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_COLUMN_NAMES);
                switch(column) {
                    case BUTTON_COLUMN:
                        return headerNames[0];
                    case ID_COLUMN:
                        return headerNames[1];
                    case NAME_COLUMN:
                        return headerNames[2];
                    case PRICE_COLUMN:
                        return AttributeDescriber.NameOf(priceAttribute);
                    case COUNT_COLUMN:
                        return headerNames[3];
                    default:
                        System.out.println("Asked for name of non-existant column");
                        return "";
                }
            }
        };
        table.setModel(tableModel);
        
        buttonColumn = table.getColumnModel().getColumn(BUTTON_COLUMN);
                                                         //RØD
        TableButton deleteTableButton = new TableButton("X", "primær", (e, table, row, column) -> {
            order.GetTransactions().remove(row);
            AddDraftTransaction();
            table.revalidate();
            table.repaint();
        });
        buttonColumn.setCellRenderer(deleteTableButton);
        buttonColumn.setCellEditor(deleteTableButton);
        buttonColumn.setMaxWidth(40);
        if(!editable)
            table.removeColumn(buttonColumn);
        
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        buttonRow = new JPanel(new BorderLayout());
        ReloadButtonRow();
        add(buttonRow, BorderLayout.SOUTH);
    }
    
    protected void AddTextFieldsToHeader(JPanel header) {
        String[] headerNames = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_HEADER_FIELDS);
        
        orderNumberField = new JLabel(order.GetId() == null ? null : order.GetId().toString());
        orderNumberField.setFont(orderNumberField.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel(headerNames[0], orderNumberField, ORDER_NUMBER_FIELD_SIZE));
        
        orderDateField = new JLabel(order.GetDate() == null ? "" : order.GetDate().toString());
        orderDateField.setFont(orderDateField.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel(headerNames[1], orderDateField, DATE_FIELD_SIZE));
    }
    
    protected abstract O SaveDraft() throws SQLException;
    protected void SaveOrder() throws SQLException {
        querier.UpdateOrder(order);
    }
    
    protected void CancelDraftOrder() {
        if(order.GetStatus() != OrderStatus.DRAFT)
            throw new IllegalStateException("Tried canceling draft but order is not draft");
        orderPage.ResetDraftOrder();
        orderPage.OpenDraftOrder();
    }
    
    protected void DeleteOrder() {
        String message = "Er du sikker på, at du vil slette denne ordre?";

        int choice = JOptionPane.showConfirmDialog(this, message, "Slet ordre", JOptionPane.YES_NO_OPTION);

        if (choice != JOptionPane.YES_OPTION) 
            return;

        if(order.GetStatus() == OrderStatus.DRAFT)
            throw new IllegalStateException("Tried deleting but order is draft");
        try {
            querier.DeleteOrder(order.GetId());
            orderPage.OpenDraftOrder();
        }
        catch (SQLException e) {
            e.printStackTrace();
            String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_ORDER_DELETION_FAIL);
            JOptionPane.showMessageDialog(this, errorMessage[0] + e.getMessage(), errorMessage[1], JOptionPane.ERROR_MESSAGE);
        }
    }
    
    protected abstract void OpenDraftReturn() throws SQLException;
    
    // Takes a return order without loaded transactions as input
    private void OpenReturn(R returnOrder) {
        try {
            R returnWithTransactions = returnQuerier.GetReturnOrder(returnOrder.GetOrderId(), returnOrder.GetReturnNum());
            orderPage.OpenReturn(returnWithTransactions);
        }
        catch(SQLException e) {
            e.printStackTrace();
            //TODO
        }
    }
    
    
    private boolean CanMakeOrder() {
        boolean hasValidProduct = false;
        for (Transaction t : order.GetTransactions()) {
            //Mangler pris?
            if (t != null && t.GetCount() > 0) {
                hasValidProduct = true;
                break;
            }
        }
        
        if (!hasValidProduct) {
            String[] needProductErrorMesssage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_MAKE_ORDER_NO_PRODUCT_FAIL);
            JOptionPane.showMessageDialog(this, needProductErrorMesssage[0]);
        }
        return hasValidProduct;
    }
    
    protected void MakeEmail() {
        if (table.isEditing())
            table.getCellEditor().stopCellEditing();

        String body = "Kære Supplier\n\nJeg vil gerne bestille følgende produkter:\n\n";
        for (Transaction t : order.GetTransactions()) {
            if(t == null)
                continue;

            body += "- " + t.GetProductName() + ": " + t.GetCount() + " stk.\n";
        }

        body += "\nMed venlig hilsen\nU&N";

        try {
            String mail = "mailto:test@example.com" + "?subject=ordre" + "&body="
                    + URLEncoder.encode(body, StandardCharsets.UTF_8).replace("+", "%20");
            Desktop.getDesktop().mail(new URI(mail));
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    //Close the table
    protected void CancelOrder() {
        if (table.isEditing())
            table.getCellEditor().stopCellEditing();

        String[] cancelConfirmationMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_CANCEL_ORDER_CONFIRM);

        int choice = JOptionPane.showConfirmDialog(this, cancelConfirmationMessage[0], cancelConfirmationMessage[1],
                JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);

        if (choice != JOptionPane.YES_OPTION)
            return;

        orderPage.ReloadTopPanel();
    }
    
    
    protected Product FetchProduct(String id) {
        if (id == null)
            return null;

        try {
            Set<Attribute> wantedAttributes = new HashSet<Attribute>();
            wantedAttributes.add(Attribute.NAME);
            wantedAttributes.add(priceAttribute);
        
            Product product = ProductQuerier.GetProduct(id.toString().trim(), wantedAttributes);
            
            return product;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    protected void StopEditing() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
    }
    
    private void AddDraftTransaction() {
        List<Transaction> transactions = order.GetTransactions();
        if(transactions.size() == 0 || transactions.get(transactions.size() - 1) != null)
            transactions.add(null);
    }
    
    private void RemoveDraftTransaction() {
        List<Transaction> transactions = order.GetTransactions();
        transactions.remove(null);
    }
    
    protected void ReloadButtonRow() {
        buttonRow.removeAll();

        JPanel rightButtons = new JPanel(new WrapLayout(FlowLayout.RIGHT));
        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if(order.GetStatus() == OrderStatus.DRAFT) {
            AddRightDraftButtons(rightButtons);
            AddLeftDraftButtons(leftButtons);
        }
        else if(editable) {
            AddRightEditButtons(rightButtons);
            AddLeftEditButtons(leftButtons);
        }
        else {
            AddRightDefaultButtons(rightButtons);
            AddLeftDefaultButtons(leftButtons);
        }
        
        buttonRow.add(rightButtons, BorderLayout.EAST);
        buttonRow.add(leftButtons, BorderLayout.WEST);
        
        buttonRow.revalidate();
        buttonRow.repaint();
    }
    
    //Following methods are intended to be overwritten by subclasses if they want to add more buttons
    protected void AddRightDraftButtons(JPanel buttonPanel) {
        String[] confirmButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_CONFIRM_BUTTON);
        JButton confirmButton = new JButton(confirmButtonText[0]);

        confirmButton.addActionListener(e -> {
            StopEditing();
            if (!CanMakeOrder())
                return;
            if (this instanceof SupplierOrderPageOrderPanel) //Temporary deadline fix
                MakeEmail();
            try {
                this.order.SetDate(LocalDate.now());
                RemoveDraftTransaction();
                this.order = SaveDraft();
                orderPage.OpenOrder(this.order);
            }
            catch(SQLException ex) {
                ex.printStackTrace();
                String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_CREATION_FAIL);
                JOptionPane.showMessageDialog(this, errorMessage[0] + ex.getMessage(), errorMessage[1], JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(confirmButton);
        
        String[] cancelButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_EDITABLE_CANCEL_BUTTON);
        JButton cancelButton = new JButton(cancelButtonText[0]);
        cancelButton.addActionListener(e -> CancelDraftOrder());
        buttonPanel.add(cancelButton);
    }
    
    protected void AddRightEditButtons(JPanel buttonPanel) {
        String[] saveButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_EDITABLE_SAVE_BUTTON);
        JButton saveButton = new JButton(saveButtonText[0]);
        saveButton.addActionListener(e -> {
            StopEditing();
            if (!CanMakeOrder())
                return;
            if(order.GetStatus() == OrderStatus.ONGOING && this instanceof SupplierOrderPageOrderPanel) //Temporary deadline fix
                MakeEmail();
            try {
                RemoveDraftTransaction();
                SaveOrder();
                orderPage.OpenOrder(this.order); //?
            }
            catch(SQLException ex) {
                ex.printStackTrace();
                String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_SAVE_FAILED);
                JOptionPane.showMessageDialog(this, errorMessage[0] + ex.getMessage(), errorMessage[1], JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(saveButton);
        
        String[] cancelButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_CANCEL_BUTTON);
        JButton cancelButton = new JButton(cancelButtonText[0]);
        cancelButton.addActionListener(e -> {
            orderPage.ReloadTopPanel();
        });
        buttonPanel.add(cancelButton);
    }
    
    protected void AddRightDefaultButtons(JPanel buttonPanel) {
        String[] editButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_EDITABLE_EDIT_BUTTON);
        JButton editButton = new JButton(editButtonText[0]);
        editButton.addActionListener(e -> {
            editable = true;
            ReloadButtonRow();
            //Very sketchy, but you can only add columns to the end, so I move it
            table.addColumn(buttonColumn);
            table.moveColumn(COLUMN_COUNT - 1, 0);
            AddDraftTransaction();
        });
        buttonPanel.add(editButton);
        
        if(order.GetStatus() == OrderStatus.ONGOING) {
            String[] completeButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_ONGOING_COMPLETE_BUTTON);
            JButton completeButton = new JButton(completeButtonText[0]);
            completeButton.addActionListener(e -> {
                try {
                    order.SetDone();
                    querier.UpdateOrderAttributes(order);
                    orderPage.OpenOrder(order);
                }
                catch (SQLException ex) {
                    String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_ORDER_COMPLETION_FAIL);
                    JOptionPane.showMessageDialog(this, errorMessage[0] + ex.getMessage(), errorMessage[1], JOptionPane.ERROR_MESSAGE);
                    order.SetOngoing();
                    orderPage.OpenOrder(order);
                }
            });
            buttonPanel.add(completeButton);
        }
    }
    
    protected void AddLeftDraftButtons(JPanel buttonPanel) {
        
    }
    
    protected void AddLeftEditButtons(JPanel buttonPanel) {
        String[] deleteButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_EDITABLE_DELETE_BUTTON);
        JButton deleteButton = new JButton(deleteButtonText[0]);
        deleteButton.addActionListener(e -> DeleteOrder());
        buttonPanel.add(deleteButton);
    }
    
    protected void AddLeftDefaultButtons(JPanel buttonPanel) {
        if(order.GetStatus() == OrderStatus.COMPLETED) {
        
            JButton newReturnButton = new JButton("Lav returnering"); //TODO
            newReturnButton.addActionListener(e -> {
                try {
                    OpenDraftReturn();
                }
                catch (SQLException ex) {
                    String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_ORDER_COMPLETION_FAIL); //TODO
                    JOptionPane.showMessageDialog(this, errorMessage[0] + ex.getMessage(), errorMessage[1], JOptionPane.ERROR_MESSAGE);
                }
            });
            buttonPanel.add(newReturnButton);
            
            List<R> returnOrders;
            try {        
               returnOrders = returnQuerier.GetReturnOrders(order.GetId());
            }
            catch(SQLException e) {
                e.printStackTrace();
                returnOrders = new ArrayList<R>();
            }
            
            for (R returnOrder : returnOrders) {
                JButton returnButton = new JButton(returnOrder.GetDate() == null ? String.valueOf(returnOrder.GetOrderId()) : returnOrder.GetDate().toString());
                returnButton.addActionListener(e -> OpenReturn(returnOrder));
                buttonPanel.add(returnButton);
            }
        }
    }
}
