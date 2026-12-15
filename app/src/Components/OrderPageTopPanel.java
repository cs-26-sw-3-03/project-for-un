public class OrderPageTopPanel extends JPanel {
    private JTable table;
    private DefaultTableModel tableModel;
    private JButton sendReturnButton;
    private JPanel rowButtons;
    private JPanel topButtons;
    private JLabel orderNumber;
    private JLabel orderDate;
    private JTextField deliveryDate;
    
    
    public OrderPageTopPanel {
        header = new JPanel(new WrapLayout(FlowLayout.LEFT));

        orderNumber = new JLabel("99999");
        orderNumber.setFont(orderNumber.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel("Ordrenummer: ", orderNumber, new Dimension(50, 20)));

        orderDate = new JLabel("YYYY-MM-DD");
        orderDate.setFont(orderDate.getFont().deriveFont(Font.PLAIN));
        header.add(HeaderTextFieldPanel("Ordredato: ", orderDate, new Dimension(100, 20)));

        deliveryDate = new JTextField();
        header.add(HeaderTextFieldPanel("Leveringsdato: ", deliveryDate, new Dimension(100, 20)));
        
        
        tableModel = new DefaultTableModel(newOrderColumns, 1) {
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 3;
            }
        };

        table = new JTable(tableModel);

        rowButtons = new JPanel();
        rowButtons.setLayout(new BoxLayout(rowButtons, BoxLayout.Y_AXIS));
        lineScroll = new JScrollPane(table);
        lineScroll.setRowHeaderView(rowButtons);
        
        
        sendReturnButton = new JButton("Send returnering");

        topButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        topButtons.add(sendReturnButton);

        sendReturnButton.setVisible(false);
        sendReturnButton.addActionListener(e -> {
            if (createReturnOrder())
                SendReturn();
        });

        JButton deleteButton = new JButton("Slet ordre");
        deleteButton.addActionListener(e -> deleteSelectedOrder());

        JPanel leftButton = new JPanel(new FlowLayout(FlowLayout.LEFT));
        leftButton.add(deleteButton);

        JPanel buttonRow = new JPanel(new BorderLayout());
        buttonRow.add(leftButton, BorderLayout.WEST);
        buttonRow.add(topButtons, BorderLayout.EAST);
        add(buttonRow, BorderLayout.SOUTH);
        
        
        
        add(header, BorderLayout.NORTH);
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
    
    protected abstract boolean deleteDraft(String number);
    
    protected abstract Order fetchOrder(int id) throws SQLException;
    
    protected abstract void deleteOrder(int id) throws SQLException;
    
    protected LocalDate readDeliveryDate() {
        try {
            return LocalDate.parse(deliveryDate.getText().trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }
    
    protected void showNewOrder() {
        table.setModel(tableModel);
        lineScroll.setRowHeaderView(rowButtons);
        sendReturnButton.setVisible(false);
        draftNumber = null;
    }
    
    protected void ReloadRowButtons() {
        rowButtons.removeAll();
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        Dimension size = new Dimension(30, table.getRowHeight());

        for (int i = 0; i < model.getRowCount(); i++) {
            int row = i;
            removeButton = new JButton("X");
            removeButton.setForeground(Color.RED);
            removeButton.setMargin(new Insets(0, 0, 0, 0));
            removeButton.setPreferredSize(size);
            removeButton.setMaximumSize(size);
            removeButton.addActionListener(e -> {
                model.removeRow(row);
                ReloadRowButtons();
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
            ReloadRowButtons();
        });
        rowButtons.add(addButton);
        
        rowButtons.revalidate();
        rowButtons.repaint();
    }
    
    
    
    protected boolean CanMakeOrder() {
        boolean hasValidProduct = false;
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            Object productId = tableModel.getValueAt(row, 0);
            Object name = tableModel.getValueAt(row, 1);
            Object amount = tableModel.getValueAt(row, 3);
            if (isBlank(productId) && isBlank(amount))
                continue;

            if (isBlank(productId)) {
                JOptionPane.showMessageDialog(this, "Række " + (row + 1) + " mangler et gyldigt vare-id", "Fejl", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (isBlank(tableModel.getValueAt(row, 2))) {
                JOptionPane.showMessageDialog(this, "\"" + name + "\" mangler en købspris", "Fejl", JOptionPane.ERROR_MESSAGE);
                return false;
            }

            int count;

            try {
                count = Integer.parseInt(amount.toString().trim());
            } catch (NullPointerException | NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Ugyldigt antal for \"" + name + "\"", "Fejl", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            if (count <= 0) {
                JOptionPane.showMessageDialog(this, "Antal for \"" + name + "\" skal være større end 0", "Fejl", JOptionPane.ERROR_MESSAGE);
                return false;
            }
            hasValidProduct = true;
        }
        
        if (!hasValidProduct) {
            JOptionPane.showMessageDialog(this, "Tilføj mindst én vare til ordren");
            return false;
        }
        return true;
    }
    
    protected void MakeEMail() {
        if (table.isEditing())
            table.getCellEditor().stopCellEditing();

        String body = "Kære Supplier\n\nJeg vil gerne bestille følgende produkter:\n\n";
        for (int row = 0; row < tableModel.getRowCount(); row++) {
            Object name = tableModel.getValueAt(row, 1);
            Object amount = tableModel.getValueAt(row, 3);
            if (isBlank(productId) && isBlank(amount))
                continue;

            body += "- " + name + ": " + count + " stk.\n";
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

        table.setModel(tableModel);
        lineScroll.setRowHeaderView(rowButtons); //?
        sendReturnButton.setVisible(false);
        ReloadRowButtons();
    }
    
    
    // Sets the table values to represent the order.
    protected void OpenOrder(Order order) {
        if (order == null) {
            JOptionPane.showMessageDialog(this, "Kunne ikke hente ordren", "Fejl", JOptionPane.ERROR_MESSAGE);
            return;
        }
    
        tableModel.setRowCount(0);
        
        for (Transaction t : order.GetTransactions()) {
            tableModel.addRow(new Object[] {t.GetProductId(), t.GetProductName(), t.GetBuyPrice() t.GetCount()});
        }

        sendReturnButton.setVisible(true);
    }
    
    
    private void SendReturn() {
        ///Send to database();
    }

    //Autocompletes the row when id is typed
    protected void fillProductRow(int row) {

        Object id = tableModel.getValueAt(row, 0);
        if (isBlank(id)) {
            tableModel.setValueAt(null, row, 1);
            tableModel.setValueAt(null, row, 2);
            return;
        }

        if (id == null)
            return;

        try {
            Set<Attribute> wantedAttributes = new HashSet<Attribute>();
            wantedAttributes.add(Attribute.NAME);
            wantedAttributes.add(Attribute.BUY_PRICE);
        
            Product product = ProductQuerier.GetProduct(id.toString().trim(), wantedAttributes);
            if (product == null) {
                tableModel.setValueAt(null, row, 1);
                tableModel.setValueAt(null, row, 2);
                return;
            }
            tableModel.setValueAt(product.GetString(Attribute.NAME), row, 1);
            tableModel.setValueAt(product.GetDecimal(Attribute.BUY_PRICE), row, 2);
        } catch (SQLException e) {
            e.printStackTrace();

            tableModel.setValueAt(null, row, 1);
            tableModel.setValueAt(null, row, 2);
        }
    }
}
