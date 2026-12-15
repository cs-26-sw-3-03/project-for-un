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


    private JTable oldOrderTable;

    private DefaultTableModel oldModel;
    private String highlightedOrder;

    protected OrderPage(String[] newOrderColumns, String[] oldOrderColumns) {
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        

        

        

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

        loadOldOrders();

    }

    protected JTable getOldOrderTable()             { return oldOrderTable; }

    protected abstract List<? extends Order> fetchOrders() throws SQLException;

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

    protected void stopEditing() {
        if (newOrderTable.isEditing()) newOrderTable.getCellEditor().stopCellEditing();
    }

    protected void highlightOrder(int id) {
        highlightedOrder = String.valueOf(id);
        oldOrderTable.repaint();
    }

    protected static boolean isBlank(Object information) {
        return information == null || information.toString().trim().isEmpty();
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
}
