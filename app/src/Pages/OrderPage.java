import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;


public abstract class OrderPage extends JPanel {

    private JTable newOrderTable;
    private JTable oldOrderTable;
    private DefaultTableModel newOrderModel;
    private DefaultTableModel oldModel;
    private JScrollPane lineScroll;
    private String draftNumber;
    private String highlightedOrder;
    private JButton sendReturnButton;
    private JButton removeButton;
    private JButton addButton;
    private JPanel header;
    private JPanel topPanel;
    private JPanel rowButtons;
    private JPanel topButtons;
    private JPanel bottomButtons;
    private JLabel orderNumber;
    private JLabel orderDate;
    private JTextField deliveryDate;

    protected OrderPage(String[] newOrderColumns, String[] oldOrderColumns) {
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        header = new JPanel(new WrapLayout(FlowLayout.LEFT));

        orderNumber = new JLabel("99999");
        orderNumber.setFont(orderNumber.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel("Ordrenummer: ", orderNumber, new Dimension(50, 20)));

        orderDate = new JLabel("YYYY-MM-DD");
        orderDate.setFont(orderDate.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel("Ordredato: ", orderDate, new Dimension(100, 20)));

        deliveryDate = new JTextField();
        header.add(HeaderTextFieldPanel("Leveringsdato: ", deliveryDate, new Dimension(100, 20)));

        newOrderModel = new DefaultTableModel(newOrderColumns, 1) {
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 3;
            }
        };

        newOrderTable = new JTable(newOrderModel);

        rowButtons = new JPanel();
        rowButtons.setLayout(new BoxLayout(rowButtons, BoxLayout.Y_AXIS));
        lineScroll = new JScrollPane(newOrderTable);
        lineScroll.setRowHeaderView(rowButtons);

        sendReturnButton = new JButton("Send returnering");
        topPanel = new JPanel(new BorderLayout());
        topPanel.add(lineScroll, BorderLayout.CENTER);

        topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        topButtons.add(sendReturnButton);

        sendReturnButton.setVisible(false);
        sendReturnButton.addActionListener(e -> {
            if (createReturnOrder()) {
                SendReturn();
            }
        });

        top.add(header, BorderLayout.NORTH);
        top.add(topPanel, BorderLayout.CENTER);
        JButton deleteButton = new JButton("Slet ordre");
        deleteButton.addActionListener(e -> deleteSelectedOrder());

        JPanel leftButton = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftButton.add(deleteButton);

        JPanel buttonRow = new JPanel(new BorderLayout());
        buttonRow.add(leftButton, BorderLayout.WEST);
        buttonRow.add(topButtons, BorderLayout.EAST);
        top.add(buttonRow, BorderLayout.SOUTH);

        oldModel = new DefaultTableModel(oldOrderColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        oldOrderTable = new JTable(oldModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component cell = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    boolean isNew = oldModel.getValueAt(row, 1).equals(highlightedOrder);
                    cell.setBackground(isNew ? new Color(200, 240, 200) : getBackground());
                }
                return cell;
            }
        };

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(oldOrderTable), BorderLayout.CENTER);

        bottomButtons = new JPanel();
        add(bottomButtons, BorderLayout.SOUTH);
        loadOldOrders();

    }

    protected JPanel getTopButtons()                { return topButtons; }
    protected JPanel getBottomButtons()             { return bottomButtons; }
    protected DefaultTableModel getNewOrderModel()  { return newOrderModel; }
    protected JTable getOldOrderTable()             { return oldOrderTable; }
    protected boolean deleteDraft(String number)    { return false; }

    protected abstract List<? extends Order> fetchOrders() throws SQLException;

    protected abstract Order fetchOrder(int id) throws SQLException;

    protected abstract void deleteOrder(int id) throws SQLException;

    protected void loadOldOrders() {
        oldModel.setRowCount(0);
        try {
            for (Order o : fetchOrders()) {
                oldModel.addRow(new Object[] {
                        o.GetStatus(),
                        String.valueOf(o.GetId()),
                        o.GetDate(),
                        ""
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Kunne ikke hente ordrer", "Fejl", JOptionPane.ERROR_MESSAGE);
        }
    }

    protected LocalDate readDeliveryDate() {
        try {
            return LocalDate.parse(deliveryDate.getText().trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    protected void clearDeliveryDate() {
        deliveryDate.setText("");
    }

    protected void stopEditing() {
        if (newOrderTable.isEditing()) newOrderTable.getCellEditor().stopCellEditing();
    }

    protected void showNewOrder() {
        newOrderTable.setModel(newOrderModel);
        lineScroll.setRowHeaderView(rowButtons);
        sendReturnButton.setVisible(false);
        draftNumber = null;
    }
    private Product findProduct(String stringId) throws SQLException {
        try {
            return ProductQuerier.GetProduct(Integer.parseInt(stringId));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    protected void highlightOrder(int id) {
        highlightedOrder = String.valueOf(id);
        oldOrderTable.repaint();
    }

    protected void addRemoveButtons() {
        rowButtons.removeAll();
        DefaultTableModel model = (DefaultTableModel) newOrderTable.getModel();
        Dimension size = new Dimension(30, newOrderTable.getRowHeight());

        for (int i = 0; i < model.getRowCount(); i++) {
            int row = i;
            removeButton = new JButton("X");
            removeButton.setForeground(Color.RED);
            removeButton.setMargin(new Insets(0, 0, 0, 0));
            removeButton.setPreferredSize(size);
            removeButton.setMaximumSize(size);
            removeButton.addActionListener(e -> {
                if (newOrderTable.isEditing())
                    newOrderTable.getCellEditor().stopCellEditing();
                model.removeRow(row);
                addRemoveButtons();
            });
            rowButtons.add(removeButton);
        }

        addButton = new JButton("+");
        addButton.setForeground(Color.GREEN);
        addButton.setFont(addButton.getFont().deriveFont(Font.BOLD));
        addButton.setMargin(new Insets(0, 0, 0, 0));
        addButton.setPreferredSize(size);
        addButton.setMaximumSize(size);
        addButton.addActionListener(e -> {
            model.addRow(new Object[model.getColumnCount()]);
            addRemoveButtons();
        });

        rowButtons.add(addButton);
        rowButtons.revalidate();
        rowButtons.repaint();
    }

    protected static boolean isBlank(Object information) {
        return information == null || information.toString().trim().isEmpty();
    }

    protected boolean createOrder() {
        if (newOrderTable.isEditing())
            newOrderTable.getCellEditor().stopCellEditing();

        String body = "Kære Supplier\n\nJeg vil gerne bestille følgende produkter:\n\n";
        boolean anyOrdered = false;
        for (int r = 0; r < newOrderModel.getRowCount(); r++) {
            Object productId = newOrderModel.getValueAt(r, 0);
            Object name = newOrderModel.getValueAt(r, 1);
            Object amount = newOrderModel.getValueAt(r, 3);
            if (isBlank(productId) && isBlank(amount))
                continue;

            if (isBlank(productId) || isBlank(name)) {
                JOptionPane.showMessageDialog(this,
                        "Række " + (r + 1) + " mangler et gyldigt vare-id", "Fejl", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (isBlank(newOrderModel.getValueAt(r, 2))) {
                JOptionPane.showMessageDialog(this,
                        "\"" + name + "\" mangler en købspris", "Fejl", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            int count;

            try {
                count = Integer.parseInt(amount.toString().trim());
            } catch (NullPointerException | NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Ugyldigt antal for \"" + name + "\"", "Fejl", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (count <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Antal for \"" + name + "\" skal være større end 0", "Fejl", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            body += "- " + name + ": " + count + " stk.\n";
            anyOrdered = true;
        }

        if (!anyOrdered) {
            JOptionPane.showMessageDialog(this, "Tilføj mindst én vare til ordren");
            return false;
        }

        body += "\nMed venlig hilsen\nU&N";

        try {
            String mail = "mailto:steven852@live.dk" + "?subject=ordre" + "&body="
                    + URLEncoder.encode(body, StandardCharsets.UTF_8).replace("+", "%20");
            Desktop.getDesktop().mail(new URI(mail));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
        return true;
    }

    private void deleteSelectedOrder() {
        int row = oldOrderTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vælg en ordre, der skal slettes");
            return;
        }

        String number = oldModel.getValueAt(row, 1).toString();
        boolean isReturn = number.endsWith("*");

        int choice = JOptionPane.showConfirmDialog(this,
                "Er du sikker på, at du vil slette " + (isReturn ? "returnering " : "ordre ") + number
                        + "?\nDette kan ikke fortrydes.",
                "Slet", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION)
            return;

        if (!isReturn && !deleteDraft(number)) {
            try {
                deleteOrder(Integer.parseInt(number));
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Kunne ikke slette ordren", "Fejl", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        oldModel.removeRow(row);

        if (newOrderTable.isEditing())
            newOrderTable.getCellEditor().stopCellEditing();
        newOrderTable.setModel(newOrderModel);
        lineScroll.setRowHeaderView(rowButtons);
        sendReturnButton.setVisible(false);
        orderNumber.setText("");
        orderDate.setText("");
        deliveryDate.setText("");
    }

    private boolean createReturnOrder() {
        if (newOrderTable.isEditing())
            newOrderTable.getCellEditor().stopCellEditing();

        DefaultTableModel draft = (DefaultTableModel) newOrderTable.getModel();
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

    protected void cancelOrder() {
        if (newOrderTable.isEditing())
            newOrderTable.getCellEditor().stopCellEditing();

        boolean returnFromDraft = newOrderTable.getModel() != newOrderModel;

        String message = returnFromDraft
                ? "Er du sikker på, at du vil annullere returneringen?"
                : "Er du sikker på, at du vil annullere ordren?\nAlle valgte produkter vil blive slettet.";

        int choice = JOptionPane.showConfirmDialog(this, message, "Annuller",
                JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);

        if (choice != JOptionPane.YES_OPTION)
            return;

        if (returnFromDraft) {
            newOrderTable.setModel(newOrderModel);
            lineScroll.setRowHeaderView(rowButtons);
            sendReturnButton.setVisible(false);
            draftNumber = null;
        }

        newOrderModel.setRowCount(0);
        newOrderModel.setRowCount(1);
        addRemoveButtons();
    }

    protected void openDraft() {
        int row = oldOrderTable.getSelectedRow();
        if (row == -1)
            return;

        String oldTableNumber = oldModel.getValueAt(row, 1).toString();

        if (oldTableNumber.endsWith("*")) {
            JOptionPane.showMessageDialog(this,
                    "Ordre " + oldTableNumber + " er en returnering og kan ikke returneres igen");
            return;
        }

        Order order;
        try {
            order = fetchOrder(Integer.parseInt(oldTableNumber));
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Kunne ikke hente ordren", "Fejl", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (order == null)
            return;

        DefaultTableModel draft = new DefaultTableModel(
                new String[] { "Produkt navn", "Bestilt", "Returner" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? String.class : Integer.class;
            }
        };

        for (Transaction t : order.GetTransactions()) {
            draft.addRow(new Object[] { t.GetProductName(), t.GetCount(), 0 });
        }

        newOrderTable.setModel(draft);
        lineScroll.setRowHeaderView(null);
        sendReturnButton.setVisible(true);
    }

    protected void showOrderInfo() {
        int row = oldOrderTable.getSelectedRow();
        if (row == -1)
            return;

        String oldDraftNumber = oldModel.getValueAt(row, 1).toString();
        if (oldDraftNumber.endsWith("*"))
            oldDraftNumber = oldDraftNumber.substring(0, oldDraftNumber.length() - 1);

        Order order;
        try {
            order = fetchOrder(Integer.parseInt(oldDraftNumber));
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Kunne ikke hente ordren", "Fejl", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (order == null)
            return;

        DefaultTableModel info = new DefaultTableModel(
                new String[] { "Vare-id", "Produkt navn", "Købspris", "Antal" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (Transaction t : order.GetTransactions()) {
            info.addRow(new Object[] {
                    t.GetStringId(),
                    t.GetProductName(),
                    t.GetPrice(),
                    t.GetCount()
            });
        }

        newOrderTable.setModel(info);
        lineScroll.setRowHeaderView(null);

        orderNumber.setText(String.valueOf(order.GetId()));
        orderDate.setText(order.GetDate() != null ? order.GetDate().toString() : "");
        deliveryDate.setText(""); // Når jeg har fundet ud af hvordan leverings dato beregnes
    }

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

    private void SendReturn() {
        oldModel.addRow(new Object[] { OrderStatus.ONGOING, draftNumber + "*", LocalDate.now(), "" });
        newOrderTable.setModel(newOrderModel);
        lineScroll.setRowHeaderView(rowButtons);
        sendReturnButton.setVisible(false);
    }

    protected void fillProductRow(int row) {

        Object id = newOrderModel.getValueAt(row, 0);
        if (isBlank(id)) {
            newOrderModel.setValueAt(null, row, 1);
            newOrderModel.setValueAt(null, row, 2);
            return;
        }

        if (id == null)
            return;

        try {
            Product product = findProduct(id.toString().trim());
            if (product == null) {
                newOrderModel.setValueAt(null, row, 1);
                newOrderModel.setValueAt(null, row, 2);
                JOptionPane.showMessageDialog(this, "Der findes ingen vare med id " + id);
                return;
            }
            newOrderModel.setValueAt(product.GetString(Attribute.NAME), row, 1);
            newOrderModel.setValueAt(product.GetDecimal(Attribute.BUY_PRICE), row, 2);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}