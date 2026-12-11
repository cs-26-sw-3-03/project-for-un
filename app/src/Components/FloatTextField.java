import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;

public class FloatTextField extends JTextField{
  public FloatTextField(String defaultValue) {
    super(defaultValue);
    ((AbstractDocument)this.getDocument()).setDocumentFilter(new FloatDocumentFilter(defaultValue));
  }
  
  @Override
  public String getText() {
    String text = super.getText();
    if(text.length() > 0 && text.charAt(text.length() - 1) == ',')
        text += "0";
    return text.replace(",", ".");
  }
}
