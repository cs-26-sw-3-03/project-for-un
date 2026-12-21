import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public abstract class OrderPageTopPanel<O extends AbstractOrder> extends JPanel {
    protected JPanel buttonRow;
    
    //For the text fields at the top
    protected JPanel HeaderTextFieldPanel(String attributeText, JComponent valueField, Dimension valueFieldSize) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        panel.add(new JLabel(attributeText));
        panel.add(Box.createHorizontalStrut(5), BorderLayout.WEST);
        JPanel valuePanel = new JPanel(new BorderLayout());
        valuePanel.setPreferredSize(valueFieldSize);
        valuePanel.setBackground(new Color(211, 211, 211));
        valuePanel.add(valueField, BorderLayout.CENTER);
        panel.add(valuePanel);
        return panel;
    }
    
    protected abstract void ReloadButtonRow();
}
