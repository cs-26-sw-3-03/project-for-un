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
    private int highlightedRow;

    protected OrderPage(String[] newOrderColumns, String[] oldOrderColumns) {
        setLayout(new BorderLayout());

        JPanel top = new OrderPageTopPanel(???));
        

        

        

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
                    boolean isNew = row == highlightedRow;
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
}
