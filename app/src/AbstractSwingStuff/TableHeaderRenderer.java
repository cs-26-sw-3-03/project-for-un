import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;

//Part of this code is shamelessly stolen from https://github.com/AdoptOpenJDK/openjdk-jdk8u/blob/master/jdk/src/share/classes/javax/swing/table/TableColumn.java line 803
//to imitate the default cell header

public class TableHeaderRenderer implements TableCellRenderer {
    private Attribute attribute;
    private boolean mouseOver;
    private boolean mouseDown;
    
    public TableHeaderRenderer(Attribute attribute) {
        this.attribute = attribute;
        mouseOver = false;
        mouseDown = false;
    }
    
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, final int row, final int column) {    
        JPanel p = new JPanel(new BorderLayout());
        if (table != null) {
            JTableHeader header = table.getTableHeader();
            if (header != null) {
                p.setForeground(header.getForeground());
                p.setBackground(header.getBackground());
                p.setFont(header.getFont());
            }
        }
        p.setBorder(UIManager.getBorder("TableHeader.cellBorder"));
        String headerName = value == null ? "" : value.toString();
        QueryConfig config = FilterManager.GetInstance().GetCurrentPreset();
        String sortIcon = (attribute == null || !config.HasSorting(attribute)) ? "" : (config.IsAscending(attribute) ? " ^" : " v");
        
        boolean filterBoxAttributeSelected = FilterBox.GetInstance() != null && FilterBox.GetInstance().GetSelectedAttribute() != null;
        boolean highlight = filterBoxAttributeSelected && attribute != null;
        ButtonListener buttonEmulator = new ButtonListener(p, highlight ? "sekundær" : "primær", (e) -> {});
        
        if(mouseDown && mouseOver)
            buttonEmulator.mousePressed(null);
        else if(mouseOver)
            buttonEmulator.mouseEntered(null);
        else
            buttonEmulator.mouseExited(null);
       
        p.add(new JLabel(headerName + sortIcon, JLabel.CENTER), BorderLayout.CENTER);
        return p;
    }
    
    //Returns whether the state was actually changed
    public boolean MouseEnter() {
        boolean changed = mouseOver == false;
        mouseOver = true;
        return changed;
    }
    
    public boolean MouseExit() {
        boolean changed = mouseOver == true;
        mouseOver = false;
        return changed;
    }
    
    public boolean MousePress() {
        boolean changed = mouseDown == false;
        mouseDown = true;
        return changed;
    }
    
    public boolean MouseRelease() {
        boolean changed = mouseDown == true;
        mouseDown = false;
        return changed;
    }
}
