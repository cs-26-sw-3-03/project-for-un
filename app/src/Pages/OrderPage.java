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
    private OrderPageTable table;
    private O draftOrder;
    private JPanel topPanel;
    
    public OrderPage() {
        setLayout(new BorderLayout());
        
        draftOrder = GetNewDraftOrder();
        
        topPanel = GetNewTopPanel(draftOrder);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(new OrderPageTable(GetQuerier())), BorderLayout.CENTER);
    }
    
    protected abstract OrderQuerier<O> GetQuerier();
    protected abstract O GetNewDraftOrder();
    protected abstract OrderPageTopPanel<O> GetNewTopPanel(O order);

    public abstract void Reset();
    public abstract void Cancel();
    public void ReloadTopPanel(O order) {
        remove(topPanel);
        topPanel = GetNewTopPanel(order);
        add(topPanel, BorderLayout.NORTH);
    }
}
