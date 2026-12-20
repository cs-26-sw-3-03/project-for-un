import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.event.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;


public abstract class AbstractTableButton extends AbstractCellEditor implements TableCellEditor, TableCellRenderer {
    private Object lastValue = null;
    protected String buttonText;
    
    public AbstractTableButton(String buttonText) {
        this.buttonText = buttonText;
    }
    
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, final int row, final int column) {
        JPanel p = new JPanel(new BorderLayout());
        p.add(new JLabel(buttonText, JLabel.CENTER));
        return p;
    }
    
    public Component getTableCellEditorComponent(JTable table, Object value, boolean selected, int row, int column) {
        lastValue = table.getValueAt(row, column);
        
        JPanel p = new JPanel(new BorderLayout());
        JLabel l = new JLabel(buttonText, JLabel.CENTER);
        p.add(l);
        l.addMouseListener(GetMouseEventListener(p, table, row, column));
        
        return p;
    }
    
    public Object getCellEditorValue() {
        return lastValue;
    }
    
    protected abstract MouseListener GetMouseEventListener(JComponent parent, JTable table, int row, int column);
}
