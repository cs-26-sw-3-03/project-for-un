import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;

public class TableDetails extends AbstractCellEditor implements TableCellEditor, TableCellRenderer {
    
    private Integer lastValue = null;

    public static int detailColumn;

    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, final int row, final int column) {
        JPanel p = new JPanel();
        p.add(new JLabel("…"));
        detailColumn = column;
        return p;
    }
    
    public Component getTableCellEditorComponent(JTable table, Object value, boolean selected, int row, int column) {
        lastValue = (Integer) table.getValueAt(row, column);
        
        JPanel p = new JPanel(new BorderLayout());
        JLabel l = new JLabel("…", JLabel.CENTER);
        p.add(l);
        ButtonListener eventHandler = new ButtonListener(p, "primær", (e) -> {}) {
            boolean isOverButton = true;
            
            @Override
            public void mouseReleased(MouseEvent e) {
                super.mouseReleased(e);
                if(isOverButton) {
                    Integer id = (Integer) table.getValueAt(row, column);
                    PageSwitcher.switchPage(Pages.PRODUCT_DETAILS, id);
                }
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                super.mouseEntered(e);
                isOverButton = true;
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                super.mouseExited(e);
                isOverButton = false;
            }
        };
        l.addMouseListener(eventHandler);
        
        return p;
    }
    
    public Object getCellEditorValue() {
        return lastValue;
    }
}
