import java.util.Iterator;
import java.util.Set;
import java.util.HashSet;

public class RadioButtonSet extends HashSet<RadioButtonListener> {
    private RadioButtonListener selected = null;
    
    public RadioButtonListener Toggle(RadioButtonListener listener) {
        RadioButtonListener old = selected;
        selected = listener == selected ? null : listener;
        
        if(old != null)
            old.Toggle(false);
        
        if(listener != null && selected != null)
            listener.Toggle(true);
        
        return selected;
    }
    
    public RadioButtonListener GetSelected() {
        return selected;
    }
}
