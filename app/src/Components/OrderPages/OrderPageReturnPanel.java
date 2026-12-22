import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.table.*;

public class OrderPageReturnPanel<R extends ReturnOrder> extends OrderPageTopPanel<R> {
    private JTable table;
    private AbstractTableModel tableModel;
    
    protected R returnOrder;
    protected LocalDate orderDate;
    protected ReturnQuerier<R> returnQuerier;
    protected OrderPage<?, R> orderPage;
    private Attribute priceAttribute;
    
    private boolean editable;
    
    private JLabel orderNumberField;
    private JLabel orderDateField;
    private JLabel returnDateField;
    
    public static final int ID_COLUMN = 0;
    public static final int NAME_COLUMN = 1;
    public static final int PRICE_COLUMN = 2;
    public static final int RETURN_COUNT_COLUMN = 3;
    public static final int REMAINING_COUNT_COLUMN = 4;
    
    public static final int COLUMN_COUNT = 5;
    
    
    protected static final Dimension ORDER_NUMBER_FIELD_SIZE = new Dimension(50, 20);
    protected static final Dimension DATE_FIELD_SIZE = new Dimension(100, 20);
    
    protected OrderPageReturnPanel(R returnOrder, ReturnQuerier<R> returnQuerier, OrderPage<?, R> orderPage, Attribute priceAttribute) {
        setLayout(new BorderLayout());
        if(returnOrder == null) {
            String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_NO_ORDER_FAIL);
            JOptionPane.showMessageDialog(this, errorMessage[0], errorMessage[1], JOptionPane.ERROR_MESSAGE);
            orderPage.OpenDraftOrder();
            return;
        }
        this.returnOrder = returnOrder;
        this.returnQuerier = returnQuerier;
        this.editable = returnOrder.GetReturnNum() == null;
        this.orderPage = orderPage;
        this.priceAttribute = priceAttribute;
        
        JPanel header = new JPanel(new WrapLayout(FlowLayout.LEFT));
        AddTextFieldsToHeader(header);
        add(header, BorderLayout.NORTH);
        
        table = new JTable();
        tableModel = new AbstractTableModel() {
            public int getRowCount() {
                return returnOrder.GetTransactions().size();
            }
            
            public int getColumnCount() {
                return COLUMN_COUNT;
            }
            
            public Object getValueAt(int row, int column) {
                ReturnTransaction t = returnOrder.GetTransactions().get(row);
                if(t == null)
                    return null;
                
                switch(column) {
                    case ID_COLUMN:
                        return t.GetStringId();
                    case NAME_COLUMN:
                        return t.GetProductName();
                    case PRICE_COLUMN:
                        return t.GetPrice().toString().replace(".", ",");
                    case RETURN_COUNT_COLUMN:
                        return t.GetReturnedCount();
                    case REMAINING_COUNT_COLUMN:
                        return t.GetRemainingCount();
                    default:
                        System.out.println("Asked for value of non-existant column");
                        return null;
                }
            }
            
            public boolean isCellEditable(int row, int column) {
                switch(column) {
                    case RETURN_COUNT_COLUMN:
                        return editable;
                    case NAME_COLUMN: case PRICE_COLUMN: case REMAINING_COUNT_COLUMN:
                        return false;
                    default:
                        System.out.println("Asked for editability of non-existant column");
                        return false;
                }
            }
            
            public void setValueAt(Object value, int row, int column) {
                ReturnTransaction t = returnOrder.GetTransactions().get(row);
                switch(column) {
                    case RETURN_COUNT_COLUMN:
                        //Error handling missing //TODO
                        int returnCount = Integer.valueOf((String) value);
                        
                        if(t.GetRemainingCount() < returnCount || returnCount < 0)
                            return;
                        t.SetReturnedCount(returnCount);
                        return;
                    default:
                        System.out.println("Tried to edit non-existant/uneditable column");
                        return;
                }
            }
            
            public String getColumnName(int column) {
            String[] headerNames = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_COLUMN_NAMES); //TODO
                switch(column) {
                    case ID_COLUMN:
                        return headerNames[0];
                    case NAME_COLUMN:
                        return headerNames[1];
                    case PRICE_COLUMN:
                        return AttributeDescriber.NameOf(priceAttribute);
                    case RETURN_COUNT_COLUMN:
                        return headerNames[3];
                    case REMAINING_COUNT_COLUMN:
                        return "Remaining count";//headerNames[4];
                    default:
                        System.out.println("Asked for name of non-existant column");
                        return "";
                }
            }
        };
        table.setModel(tableModel);
        
        add(new JScrollPane(table), BorderLayout.CENTER);
        
        buttonRow = new JPanel(new BorderLayout());
        ReloadButtonRow();
        add(buttonRow, BorderLayout.SOUTH);
    }

    protected void AddTextFieldsToHeader(JPanel header) {
        String[] headerNames = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_HEADER_FIELDS); //TODO
        
        orderNumberField = new JLabel(String.valueOf(returnOrder.GetOrderId()));
        orderNumberField.setFont(orderNumberField.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel(headerNames[0], orderNumberField, ORDER_NUMBER_FIELD_SIZE));
        
        orderDateField = new JLabel(orderDate == null ? "" : orderDate.toString());
        orderDateField.setFont(orderDateField.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel(headerNames[1], orderDateField, DATE_FIELD_SIZE));
        
        returnDateField = new JLabel(returnOrder.GetDate() == null ? "" : returnOrder.GetDate().toString()); 
        returnDateField.setFont(returnDateField.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel(headerNames[2], returnDateField, DATE_FIELD_SIZE));
    }
    
    protected void DeleteReturn() {
        String message = "Er du sikker på, at du vil slette denne returnering?"; //TODO

        int choice = JOptionPane.showConfirmDialog(this, message, "Slet ordre", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) 
            return;

        if(returnOrder.GetReturnNum() == null)
            throw new IllegalStateException("Tried deleting but return is draft");
        try {
            returnQuerier.DeleteReturnOrder(returnOrder);
            orderPage.OpenReturn(null);
        }
        catch (SQLException e) {
            e.printStackTrace();
            String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_ORDER_DELETION_FAIL);
            JOptionPane.showMessageDialog(this, errorMessage[0] + e.getMessage(), errorMessage[1], JOptionPane.ERROR_MESSAGE);
        }
    }
    
    protected boolean CanMakeReturn() {
        boolean hasValidProduct = false;
        for (ReturnTransaction t : returnOrder.GetTransactions()) {
            if (t.GetReturnedCount() > 0)
            //Mangler pris?
            hasValidProduct = true;
            break;
        }
        
        if (!hasValidProduct) {
            String[] needProductErrorMesssage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_MAKE_ORDER_NO_PRODUCT_FAIL); // TODO
            JOptionPane.showMessageDialog(this, needProductErrorMesssage[0]);
        }
        return hasValidProduct;
    }
    
    protected void MakeEmail() {
        if (table.isEditing())
            table.getCellEditor().stopCellEditing();

        String body = "Kære Supplier\n\nJeg vil gerne returnere følgende produkter:\n\n";
        for (ReturnTransaction t : returnOrder.GetTransactions()) {
            body += "- " + t.GetProductName() + ": " + t.GetReturnedCount() + " stk.\n";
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
    
    protected void StopEditing() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
    }
    
    protected void ReloadButtonRow() {
        buttonRow.removeAll();

        JPanel rightButtons = new JPanel(new WrapLayout(FlowLayout.RIGHT));
        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        if(returnOrder.GetReturnNum() == null) {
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
        String[] confirmButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_CONFIRM_BUTTON); //TODO
        JButton confirmButton = new JButton(confirmButtonText[0]);

        confirmButton.addActionListener(e -> {
            StopEditing();
            if (!CanMakeReturn())
                return;
            if (returnOrder instanceof SupplierReturnOrder) //Temporary deadline fix
                MakeEmail();
            try {
                this.returnOrder.SetDate(LocalDate.now());
                returnQuerier.MakeReturnOrder(returnOrder);
                orderPage.OpenReturn(null);
            }
            catch(SQLException ex) {
                ex.printStackTrace();
                String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_CREATION_FAIL);
                JOptionPane.showMessageDialog(this, errorMessage[0] + ex.getMessage(), errorMessage[1], JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(confirmButton);
    }
    
    protected void AddRightEditButtons(JPanel buttonPanel) {
        String[] saveButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_EDITABLE_SAVE_BUTTON); //TODO
        JButton saveButton = new JButton(saveButtonText[0]);
        saveButton.addActionListener(e -> {
            StopEditing();
            if (!CanMakeReturn())
                return;
            if(returnOrder instanceof SupplierReturnOrder) //Temporary deadline fix
                MakeEmail();
            try {
                //Only the transactions can be edited, so no need to update the attributes
                returnQuerier.UpdateReturnOrderTransactions(returnOrder);
                orderPage.OpenReturn(this.returnOrder);
            }
            catch(SQLException ex) {
                ex.printStackTrace();
                String[] errorMessage = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_SAVE_FAILED); //TODO
                JOptionPane.showMessageDialog(this, errorMessage[0] + ex.getMessage(), errorMessage[1], JOptionPane.ERROR_MESSAGE);
            }
        });
        buttonPanel.add(saveButton);
        
        String[] cancelButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_CANCEL_BUTTON); //TODO
        JButton cancelButton = new JButton(cancelButtonText[0]);
        cancelButton.addActionListener(e -> orderPage.OpenReturn(null));
        buttonPanel.add(cancelButton);
    }
    
    protected void AddRightDefaultButtons(JPanel buttonPanel) {
        String[] editButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_EDITABLE_EDIT_BUTTON); //TODO
        JButton editButton = new JButton(editButtonText[0]);
        editButton.addActionListener(e -> {
            editable = true;
            ReloadButtonRow();
        });
        buttonPanel.add(editButton);
    }
    
    protected void AddLeftDraftButtons(JPanel buttonPanel) {
        String[] cancelButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_DRAFT_EDITABLE_CANCEL_BUTTON); //TODO
        JButton cancelButton = new JButton(cancelButtonText[0]);
        cancelButton.addActionListener(e -> orderPage.OpenReturn(null));
        buttonPanel.add(cancelButton);
    }
    
    protected void AddLeftEditButtons(JPanel buttonPanel) {
        String[] deleteButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_EDITABLE_DELETE_BUTTON); //TODO
        JButton deleteButton = new JButton(deleteButtonText[0]);
        deleteButton.addActionListener(e -> DeleteReturn());
        buttonPanel.add(deleteButton);
    }
    
    protected void AddLeftDefaultButtons(JPanel buttonPanel) {
        String[] backButtonText = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_EDITABLE_DELETE_BUTTON); //TODO
        JButton backButton = new JButton(backButtonText[0]);
        backButton.addActionListener(e -> orderPage.OpenReturn(null));
        buttonPanel.add(backButton);
    }
}
