import javax.swing.JCheckBox;
import javax.swing.JLabel;
import java.awt.event.*;

public class ExistsFilterPanel extends FilterInputPanel {
    private JCheckBox box;

    public ExistsFilterPanel(int preferedWidth, int preferedHeight) {
        this(preferedWidth, preferedHeight, true);
    }
    
    public ExistsFilterPanel(int preferedWidth, int preferedHeight, boolean state) {
        super(preferedWidth, preferedHeight, Type.BOOL);
        add(new JLabel(" Har værdi ", JLabel.CENTER));
        box = new JCheckBox("", state);
        box.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {TriggerOnChange();}
        });
        add(box);
    }
    
    public ExistsFilter ToFilter() {
        return new ExistsFilter(box.isSelected());
    }
}
