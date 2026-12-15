import javax.swing.*;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;

public class TableHighlight extends AbstractCellEditor implements TableCellEditor, TableCellRenderer {
    
    private Integer lastValue = null;
    
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, final int row, final int column) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        JCheckBox c = new JCheckBox("", value != null);
        p.add(c);
        if(value != null)
            p.add(new JLabel(((Integer)value).toString()));
        return p;
    }
    
    public Component getTableCellEditorComponent(JTable table, Object value, boolean selected, int row, int column) {
        lastValue = (Integer) table.getValueAt(row, column);
        
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        
        JCheckBox c = new JCheckBox("", value != null);
        
        c.addMouseListener(new MouseListener() {
            public void mouseClicked(MouseEvent e) {}
            public void mouseEntered(MouseEvent e) {}
            public void mouseExited(MouseEvent e) {}
            public void mouseReleased(MouseEvent e) {}
            public void mousePressed(MouseEvent e) {
                if(c.isSelected()) {
                    table.setValueAt(null, row, column);
                    lastValue = null;
                }
                else if(table.getValueAt(row, column) == null) {
                    table.setValueAt(0, row, column);
                    lastValue = 0;
                    }
                stopCellEditing();
            }
        });
        
        p.add(c);
        
        IntTextField t = new IntTextField("");
        t.setText(value != null ? ((Integer)value).toString() : "");
        
        t.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) {
                String text = t.getText();
                if(text == null || text.length() == 0) {
                    c.setSelected(false);
                    table.setValueAt(null, row, column);
                    lastValue = null;
                }
                else {
                    c.setSelected(true);
                    table.setValueAt(Integer.parseInt(text), row, column);
                    lastValue = Integer.parseInt(text);
                }
            }
            public void removeUpdate(DocumentEvent e) {
                changedUpdate(e);
            }
            public void insertUpdate(DocumentEvent e) {
                changedUpdate(e);
            }
        });
        
        p.add(t);
        return p;
    }
    
    public Object getCellEditorValue() {
        return lastValue;
    }
}
