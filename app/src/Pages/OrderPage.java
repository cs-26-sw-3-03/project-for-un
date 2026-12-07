import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;


public abstract class OrderPage extends JPanel {

    //skal fjernes, når database (product) er done
    private final Map<String, Object[][]> orderLines = new HashMap<>(Map.of(
        "1", new Object[][] {{"Hviskestykke", 2}, {"håndklæde", 3}},
        "2", new Object[][] {{"Brødposer", 3}, {"Klassisk forklæde", 1}}
    ));

    private JTable newOrderTable;
    private DefaultTableModel newOrderModel;
    private DefaultTableModel oldModel;
    private JTable oldOrderTable;
    private String draftNumber;
    private JButton sendReturnButton;
    private JButton removeButton;
    private JButton addButton;
    private JPanel header;
    private JPanel topPanel;
    private JPanel rowButtons;
    private JScrollPane lineScroll;


    protected OrderPage(String[] newOrderColumns, String[] oldOrderColumns) {
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        header = new JPanel(new WrapLayout(FlowLayout.LEFT));

        //skal være fra oldOrderModel ID - hentes fra ordre.ID
        JLabel orderNumber = new JLabel("99999");
        orderNumber.setFont(orderNumber.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel("Ordrenummer: ", orderNumber, new Dimension(50, 20)));

        //Tages ordre dagen
        JLabel orderDate = new JLabel("YYYY-MM-DD");
        orderDate.setFont(orderDate.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel("Ordredato: ", orderDate, new Dimension(100,20)));

        //Udregn forventet leveringsdag
        JLabel deliveryDate = new JLabel("YYYY-MM-DD");
        deliveryDate.setFont(deliveryDate.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel("Leveringsdato: ", deliveryDate, new Dimension(100, 20)));

        /*
        Hard coded indtil videre
        Bestemmelse for antal rækker, skal bestemmes af antal product.ID
        */
        int rowCount = 10;
        newOrderModel = new DefaultTableModel(newOrderColumns, rowCount);
        newOrderTable = new JTable(newOrderModel);

        rowButtons = new JPanel();
        rowButtons.setLayout(new BoxLayout(rowButtons, BoxLayout.Y_AXIS));
        addRemoveButtons();

        lineScroll = new JScrollPane(newOrderTable);
        lineScroll.setRowHeaderView(rowButtons);

        sendReturnButton = new JButton("Send returnering");
        topPanel = new JPanel(new BorderLayout());
        topPanel.add(lineScroll, BorderLayout.CENTER);

        JPanel topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton annullerOrderButton = (new JButton("Annuller"));
        annullerOrderButton.addActionListener(e -> cancelOrder());

        JButton createOrderButton = new JButton("Lav ordre");
        createOrderButton.addActionListener(e -> createOrder());

        topButtons.add(annullerOrderButton);
        topButtons.add(createOrderButton);
        topButtons.add(sendReturnButton);
        
        sendReturnButton.setVisible(false);
        sendReturnButton.addActionListener (e -> {
            if (createReturnOrder()) {
                SendReturn();
            }
        });

        top.add(header, BorderLayout.NORTH);
        top.add(topPanel, BorderLayout.CENTER);
        top.add(topButtons, BorderLayout.SOUTH);

        /*
        Hard coded indtil videre
        Bestemmelse for antal rækker, skal bestemmes af antal lavet ordre
        
        JTable oldOrderTable = new JTable(new Object[rows][oldOrderColumns.length], oldOrderColumns);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(oldOrderTable), BorderLayout.CENTER);
        */

        oldModel = new DefaultTableModel(oldOrderColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        //Skal fjernes når database (ordre.ID) kan hentes
        oldModel.addRow(new Object[] {"F", "1", "2026-10-01", "2026-10-05"});
        oldModel.addRow(new Object[] {"F", "2", "2026-10-09", "2026-10-14"});
        oldOrderTable = new JTable(oldModel);


        oldOrderTable.addMouseListener(new MouseAdapter() {
            @Override 
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) openDraft();
            }
        });

        JButton returnButton = new JButton("Returner vare");
        returnButton.addActionListener(e -> openDraft());

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(oldOrderTable), BorderLayout.CENTER);
        add(returnButton, BorderLayout.SOUTH);
    }

    private void addRemoveButtons() {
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
                if (newOrderTable.isEditing()) newOrderTable.getCellEditor().stopCellEditing();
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

    private void createOrder() {
        if (!(this instanceof SupplierOrderPage)) return;
        if (newOrderTable.isEditing()) newOrderTable.getCellEditor().stopCellEditing();
        String body = "Kære Supplier\n\nJeg vil gerne bestille følgende produkter:\n\n";

        for (int r = 0; r < newOrderModel.getRowCount(); r++) {
            Object name = newOrderModel.getValueAt(r, 1);
            Object amount = newOrderModel.getValueAt(r, 3);
            if (name != null) body += "- " + name + ": " + amount + " stk.\n";
        }

        body += "\nMed venlig hilsen\nU&N";

        try {
            String mail = "mailto:steven852@live.dk" + "?subject=ordre" + "&body="
                + URLEncoder.encode(body, StandardCharsets.UTF_8).replace("+", "%20");
            Desktop.getDesktop().mail(new URI(mail));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean createReturnOrder() {
        if (!(this instanceof SupplierOrderPage)) return false;
        if (newOrderTable.isEditing()) newOrderTable.getCellEditor().stopCellEditing();

        DefaultTableModel draft = (DefaultTableModel) newOrderTable.getModel();
        String body = "Kære Supplier\n\nJeg vil gerne returnerer følgende produkter:\n\n";
        boolean anyReturned = false;
        for (int i = 0; i < draft.getRowCount(); i++) {
            Object name = draft.getValueAt(i, 0);
            Object orderedObject = draft.getValueAt(i, 1);
            Object returnedObject = draft.getValueAt(i, 2);
             if (name == null || returnedObject == null) continue;


             int ordered;
             int returned;
            try {
                ordered = Integer.parseInt(orderedObject.toString().trim());
                returned = Integer.parseInt(returnedObject.toString().trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Ugyldigt antal for \"" + name + "\"", "Fejl", JOptionPane.ERROR_MESSAGE);                    return false;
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
                + URLEncoder.encode(body, StandardCharsets.UTF_8).replace("+","%20");
            Desktop.getDesktop().mail(new URI(mail));
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Kunne ikke åbne op for e-mailprogrammet" 
                + "\"", "Fejl", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void cancelOrder() {
        if (newOrderTable.isEditing()) newOrderTable.getCellEditor().stopCellEditing();

        boolean returnFromDraft = newOrderTable.getModel() != newOrderModel;

        String message = returnFromDraft
            ? "Er du sikker på, at du vil annullere returneringen?"
            : "Er du sikker på, at du vil annullere ordren?\nAlle valgte produkter vil blive slettet.";
        
        int choice = JOptionPane.showConfirmDialog(this, message, "Annuller", 
        JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);

        if (choice != JOptionPane.YES_OPTION) return;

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

    private void openDraft() {
        int row = oldOrderTable.getSelectedRow();
        if (row == -1) return;
        
        draftNumber = (String) oldModel.getValueAt(row, 1);
        Object[][] lines = orderLines.get(draftNumber);
        if (lines == null) return;
        
        //Fjern hardcode delen når database er done
        DefaultTableModel draft = new DefaultTableModel(
            new String[] {"Produkt navn", "Bestilt", "Returner"}, 0
        ) {
            @Override 
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
            @Override
            public Class<?> getColumnClass(int column) {
                return column == 0 ? String.class : Integer.class;
            }
        };
        
        for (Object[] line : lines) {
            draft.addRow(new Object[] {line[0], line[1], 0});
        }
        
        newOrderTable.setModel(draft);
        lineScroll.setRowHeaderView(null);
        sendReturnButton.setVisible(true);
    }


    private JPanel HeaderTextFieldPanel(String attributeText, JLabel valueField, Dimension valueFieldSize) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.add(new JLabel(attributeText));
        JPanel valuePanel = new JPanel(new BorderLayout());
        valuePanel.setPreferredSize(valueFieldSize);
        valuePanel.setBackground(new Color(211, 211, 211));
        //valueField.setBorder(BorderFactory.createMatteBorder(0,0,1,0,Color.GRAY));
        valuePanel.add(Box.createHorizontalStrut(5), BorderLayout.WEST);
        valuePanel.add(valueField, BorderLayout.CENTER);
        panel.add(valuePanel);
        return panel;
    }

    private void SendReturn() {
        oldModel.addRow(new Object[] {"O", draftNumber + "*", LocalDate.now(), ""});
        newOrderTable.setModel(newOrderModel);
        lineScroll.setRowHeaderView(rowButtons);
        sendReturnButton.setVisible(false);
    }
}