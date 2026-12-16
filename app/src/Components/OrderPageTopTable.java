public abstract class OrderPageTopTable extends JTable {
    
    
    public OrderPageTopTable() {
        DefaultTableModel tableModel = new DefaultTableModel(newOrderColumns, 1) {
            public boolean isCellEditable(int row, int column) {
                return column == 0 || column == 3;
            }
        };
        
        super(tableModel);
    }
}
