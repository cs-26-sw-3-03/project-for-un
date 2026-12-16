import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.*;


public abstract class OrderPage<O extends Order> extends JPanel {


    protected OrderPageTable table;
    protected O draftOrder;
    
    protected abstract OrderQuerier<O> GetQuerier();
    protected abstract O GetNewDraftOrder();

    public OrderPage(String[] newOrderColumns, String[] oldOrderColumns) {
        setLayout(new BorderLayout());
        
        draftOrder = GetNewDraftOrder();
        
        
        
        JPanel top = new OrderPageTopPanel<O>(draftOrder, GetQuerier());

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(new OrderPageTable(GetQuerier())), BorderLayout.CENTER);
    }

    public abstract void Reset();
    public abstract void Cancel();
    public abstract void ReloadTopPanel();
}
