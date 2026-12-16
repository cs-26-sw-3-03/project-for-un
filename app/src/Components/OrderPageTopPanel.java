//TODO:
//  stopEditing


import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;

public abstract class OrderPageTopPanel<O extends Order> extends JPanel {
    private JTable table;
    private AbstractTableModel tableModel;
    
    protected O order;
    protected OrderQuerier<O> querier;
    private boolean editable;
    private OrderPage<O> orderPage;
    private Attribute priceAttribute;
    
    private JLabel orderNumber;
    private JLabel orderDate;
    private JTextField deliveryDate;
    //Maybe useless references
    private JButton saveButton;
    private JPanel rowButtons;
    
    
    public static final int ID_COLUMN = 0;
    public static final int NAME_COLUMN = 1;
    public static final int PRICE_COLUMN = 2;
    public static final int COUNT_COLUMN = 3;
    
    public OrderPageTopPanel(O order, OrderQuerier<O> querier, OrderPage<O> orderPage, Attribute priceAttribute) {
        if(order == null) {
            JOptionPane.showMessageDialog(this, "Kunne ikke hente ordren", "Fejl", JOptionPane.ERROR_MESSAGE);
            orderPage.Cancel();
            return;
        }
    
        this.order = order;
        this.querier = querier;
        this.editable = order.GetStatus() == OrderStatus.DRAFT;
        this.orderPage = orderPage;
        this.priceAttribute = priceAttribute;
        
        JPanel header = new JPanel(new WrapLayout(FlowLayout.LEFT));

        orderNumber = new JLabel(order.GetId() == null ? "" : order.GetId().toString());
        orderNumber.setFont(orderNumber.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel("Ordrenummer: ", orderNumber, new Dimension(50, 20)));

        orderDate = new JLabel(order.GetDate() == null ? "" : order.GetDate().toString());
        orderDate.setFont(orderDate.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel("Ordredato: ", orderDate, new Dimension(100, 20)));

        deliveryDate = new JTextField();
        header.add(HeaderTextFieldPanel("Leveringsdato: ", deliveryDate, new Dimension(100, 20)));
        
        add(header, BorderLayout.NORTH);
        
        tableModel = new AbstractTableModel() {
            public int getRowCount() {
                return 4;
            }
            
            public int getColumnCount() {
                return order.GetTransactions().size();
            }
            
            public Object getValueAt(int row, int column) {
                Transaction t = order.GetTransactions().get(row);
                if(t == null)
                    return null;
                
                switch(column) {
                    case ID_COLUMN:
                        return t.GetStringId();
                    case NAME_COLUMN:
                        return t.GetProductName();
                    case PRICE_COLUMN:
                        return t.GetPrice();
                    case COUNT_COLUMN:
                        return t.GetCount();
                    default:
                        System.out.println("Asked for value of non-existant column");
                        return null;
                }
            }
            
            public boolean isCellEditable(int row, int column) {
                switch(column) {
                    case ID_COLUMN:
                        return true;
                    case COUNT_COLUMN:
                        return order.GetTransactions().get(row) != null;
                    case NAME_COLUMN: case PRICE_COLUMN:
                        return false;
                    default:
                        System.out.println("Asked for editability of non-existant column");
                        return false;
                }
            }
            
            public void setValueAt(Object value, int row, int column) {
                switch(column) {
                    case ID_COLUMN:
                        Product p = FetchProduct((String) value);
                        if(p == null)
                            return;
                        
                        Transaction t = new Transaction(p.GetId(), (String) value, p.GetString(Attribute.NAME), 0, p.GetDecimal(priceAttribute));
                        order.GetTransactions().set(row, t);
                        return;
                        
                    case COUNT_COLUMN:
                        //Error handling missing
                        order.GetTransactions().get(row).SetCount(Integer.valueOf((String) value));
                }
            }
        };

        table = new JTable(tableModel);

        rowButtons = new JPanel();
        rowButtons.setLayout(new BoxLayout(rowButtons, BoxLayout.Y_AXIS));
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setRowHeaderView(rowButtons);
        
        
        JPanel buttonRow = new JPanel(new BorderLayout());
        
        JPanel rightButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        if(order.GetStatus() == OrderStatus.DRAFT) {
            saveButton = new JButton("Lav ordre");

            saveButton.addActionListener(e -> {
                if (!CanMakeOrder())
                    return;
                
                MakeEmail();
                try {            
                    this.order = SaveDraft();
                    orderPage.ReloadTopPanel(this.order);
                }
                catch(SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Der opstod en fejl med at oprette ordren:\r\n" + ex.getMessage(), "Fejl", JOptionPane.ERROR_MESSAGE);
                }
            });
        }
        else {
            saveButton = new JButton("Gem");
            saveButton.addActionListener(e -> {
                if (!CanMakeOrder())
                    return;
                if(order.GetStatus() == OrderStatus.ONGOING)
                    MakeEmail();
                try {                
                    SaveOrder();
                    orderPage.ReloadTopPanel(this.order); //?
                }
                catch(SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Der opstod en fejl med at gemme ordren:\r\n" + ex.getMessage(), "Fejl", JOptionPane.ERROR_MESSAGE);
                }
            });
        }
        rightButtons.add(saveButton);
        buttonRow.add(rightButtons, BorderLayout.EAST);        


        JPanel leftButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton deleteButton = new JButton("Slet ordre");
        deleteButton.addActionListener(e -> DeleteOrder());
        
        leftButtons.add(deleteButton);
        buttonRow.add(leftButtons, BorderLayout.WEST);

        add(buttonRow, BorderLayout.SOUTH);
    }
    
    //For the tet fields at the top
    private JPanel HeaderTextFieldPanel(String attributeText, JComponent valueField, Dimension valueFieldSize) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.add(new JLabel(attributeText));
        JPanel valuePanel = new JPanel(new BorderLayout());
        valuePanel.setPreferredSize(valueFieldSize);
        valuePanel.setBackground(new Color(211, 211, 211));
        valuePanel.add(Box.createHorizontalStrut(5), BorderLayout.WEST);
        valuePanel.add(valueField, BorderLayout.CENTER);
        panel.add(valuePanel);
        return panel;
    }
    
    protected abstract O SaveDraft() throws SQLException;
    protected void SaveOrder() throws SQLException {
        querier.UpdateOrder(order);
        querier.UpdateOrderTransactions(order);
    }
    
    protected void DeleteOrder() {
        try {
            querier.DeleteOrder(order.GetId());
            orderPage.Reset();        
        }
        catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Der opstod en fejl med at slette ordren:\r\n" + e.getMessage(), "Fejl", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    protected LocalDate ReadDeliveryDate() {
        try {
            return LocalDate.parse(deliveryDate.getText().trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    
    protected void ReloadRowButtons() {
        rowButtons.removeAll();
        Dimension size = new Dimension(30, table.getRowHeight());

        for (int i = 0; i < order.GetTransactions().size(); i++) {
            final int fi = i;
            JButton removeButton = new JButton("X");
            removeButton.setForeground(Color.RED);
            removeButton.setMargin(new Insets(0, 0, 0, 0));
            removeButton.setPreferredSize(size);
            removeButton.setMaximumSize(size);
            removeButton.addActionListener(e -> {
                order.GetTransactions().remove(fi);
                ReloadRowButtons();
            });
            rowButtons.add(removeButton);
        }

        JButton addButton = new JButton("+");
        addButton.setForeground(Color.GREEN);
        addButton.setFont(addButton.getFont().deriveFont(Font.BOLD));
        addButton.setMargin(new Insets(0, 0, 0, 0));
        addButton.setPreferredSize(size);
        addButton.setMaximumSize(size);
        addButton.addActionListener(e -> {
            order.AddTransaction(null);
            ReloadRowButtons();
        });
        rowButtons.add(addButton);
        
        rowButtons.revalidate();
        rowButtons.repaint();
    }
    
    
    
    protected boolean CanMakeOrder() {
        boolean hasValidProduct = false;
        for (int row = 0; row < order.GetTransactions().size(); row++) {
            if (order.GetTransactions().get(row) == null)
                continue;
            //Mangler pris?
            hasValidProduct = true;
        }
        
        if (!hasValidProduct) {
            JOptionPane.showMessageDialog(this, "Tilføj mindst én vare til ordren");
            return false;
        }
        return true;
    }
    
    protected void MakeEmail() {
        if (table.isEditing())
            table.getCellEditor().stopCellEditing();

        String body = "Kære Supplier\n\nJeg vil gerne bestille følgende produkter:\n\n";
        for (int row = 0; row < order.GetTransactions().size(); row++) {
            Transaction t = order.GetTransactions().get(row);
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
    
    /*
    
    private boolean createReturnOrder() {
        if (table.isEditing())
            table.getCellEditor().stopCellEditing();

        DefaultTableModel draft = (DefaultTableModel) table.getModel();
        String body = "Kære Supplier\n\nJeg vil gerne returnerer følgende produkter:\n\n";
        boolean anyReturned = false;
        for (int i = 0; i < draft.getRowCount(); i++) {
            Object name = draft.getValueAt(i, 0);
            Object orderedObject = draft.getValueAt(i, 1);
            Object returnedObject = draft.getValueAt(i, 2);
            if (name == null || returnedObject == null)
                continue;

            int ordered;
            int returned;
            try {
                ordered = Integer.parseInt(orderedObject.toString().trim());
                returned = Integer.parseInt(returnedObject.toString().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Ugyldigt antal for \"" + name + "\"", "Fejl", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            if (returned < 0 || returned > ordered) {
                JOptionPane.showMessageDialog(this, "Du kan ikke returnere " + returned + " stk. af \"" + name
                        + "\" - der er kun bestilt " + ordered + " stk. " + "\"", "Fejl", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            if (returned > 0) {
                body += "- " + name + ": " + returned + " stk.\n";
                anyReturned = true;
            }
        }

        if (!anyReturned) {
            JOptionPane.showMessageDialog(this, "Vælg mindst én vare at returnere.");
            return false;
        }

        body += "\nMed venlig hilsen\nU&N";

        try {
            String mail = "mailto:steven852@live.dk" + "?subject=ordre" + "&body="
                    + URLEncoder.encode(body, StandardCharsets.UTF_8).replace("+", "%20");
            Desktop.getDesktop().mail(new URI(mail));
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Kunne ikke åbne op for e-mailprogrammet"
                    + "\"", "Fejl", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    */
    
    //Close the table
    protected void CancelOrder() {
        if (table.isEditing())
            table.getCellEditor().stopCellEditing();

        String message =  "Er du sikker på, at du vil annullere?\nOrdren vil vende tilbage til den tilstand den var i sidst den blev gemt.";

        int choice = JOptionPane.showConfirmDialog(this, message, "Annuller",
                JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);

        if (choice != JOptionPane.YES_OPTION)
            return;

        orderPage.Cancel();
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
}
