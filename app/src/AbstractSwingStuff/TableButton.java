import javax.swing.event.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;


public class TableButton extends AbstractTableButton {
    private String colorSet;
    private ClickFunction onClick;
    
    public interface ClickFunction {    
        void run(MouseEvent e, JTable table, int row, int column);
    }
    
    public TableButton(String buttonText, String colorSet, ClickFunction onClick) {
        this.colorSet = colorSet;
        this.onClick = onClick;
        super(buttonText);
    }
    
    protected MouseListener GetMouseEventListener(JComponent parent, JTable table, int row, int column) {
        return new ButtonListener(parent, colorSet, (e) -> {}) {
            boolean isOverButton = true;
            
            @Override
            public void mouseReleased(MouseEvent e) {
                super.mouseReleased(e);
                if(isOverButton)
                    onClick.run(e, table, row, column);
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
    }
}
