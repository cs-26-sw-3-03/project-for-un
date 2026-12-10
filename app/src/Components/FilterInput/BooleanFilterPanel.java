import javax.swing.JCheckBox;
import java.awt.event.*;

public class BooleanFilterPanel extends FilterInputPanel {
    private JCheckBox box;

    public BooleanFilterPanel(int preferedWidth, int preferedHeight) {
        this(preferedWidth, preferedHeight, false);
    }

    public BooleanFilterPanel(int preferedWidth, int preferedHeight, boolean state) {
        super(preferedWidth, preferedHeight, Type.BOOL);
        box = new JCheckBox("", state);
        box.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {TriggerOnChange();}
        });
        add(box);
    }
    
    public EqualsFilter ToFilter() {
        return new EqualsFilter(box.isSelected());
    }
}
