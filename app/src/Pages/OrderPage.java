import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

import javax.swing.*;


public abstract class OrderPage<O extends Order> extends JPanel {
    private OrderPageTable table;
    private JScrollPane tablePane;
    private O draftOrder;
    private O openOrder;
    private JPanel topPanel;
    
    protected OrderPage() {
        setLayout(new BorderLayout());
        tablePane = new JScrollPane();
        add(tablePane, BorderLayout.CENTER);
        OpenOrder(GetNewDraftOrder());
    }
    
    protected abstract OrderQuerier<O> GetQuerier();
    protected abstract O GetNewDraftOrder();
    protected abstract OrderPageTopPanel<O> GetNewTopPanel(O order);
    protected abstract O CloneOrder(O order);
    
    public void ResetDraftOrder() {
        draftOrder = GetNewDraftOrder();
    }
    
    public void OpenDraftOrder() {
        OpenOrder(draftOrder);
    }
    
    private void ReloadTopPanelHidden() {
        if(topPanel != null)
            remove(topPanel);
        topPanel = GetNewTopPanel(openOrder.GetStatus() == OrderStatus.DRAFT ? openOrder : CloneOrder(openOrder));
        add(topPanel, BorderLayout.NORTH);
    }
    
    private void ReloadTableHidden() {
        table = new OrderPageTable<O>(GetQuerier(), draftOrder, this);
        tablePane.setViewportView(table);
    }
    
    public void ReloadTopPanel() {
        ReloadTopPanelHidden();
        revalidate();
        repaint();
    }
    
    public void ReloadTable() {
        ReloadTableHidden();
        revalidate();
        repaint();
    }
    
    public void OpenOrder(O order) {
        if(order.GetStatus() == OrderStatus.DRAFT) {        
            openOrder = order;
            draftOrder = order;
        }
        else
            openOrder = CloneOrder(order);
        ReloadTopPanelHidden();
        ReloadTableHidden();
        revalidate();
        repaint();
    }
    
    public void OpenOrder(Integer orderId) {
        if(orderId == null)
            OpenOrder(draftOrder);
        else {
            try {
                OpenOrder(GetQuerier().GetOrder(orderId));
            }
            catch (SQLException e) {
                e.printStackTrace();
                OpenOrder(draftOrder);
            }
        }
    }
    
    protected O getDraftOrder() {
        return draftOrder;
    }

    public void AddToDraftOrder(String[] id, Integer[] count, Attribute priceAttribute){
        O draft = getDraftOrder();
        for(int i = 0; i < id.length; i++){
            if (id[i] == null)
                continue;
            
            Product p = FetchProduct(id[i], priceAttribute);
            System.out.println(p);                
            Transaction t = new Transaction(p.GetId(), id[i].toString(), p.GetString(Attribute.NAME), count[i].intValue(), p.GetDecimal(priceAttribute));
            
            draft.AddTransaction(t);
        }
        ReloadTopPanel();
    }
    protected Product FetchProduct(String id, Attribute priceAttribute) {
        if (id == null)
            return null;

        try {
            Set<Attribute> wantedAttributes = new HashSet<Attribute>();
            wantedAttributes.add(Attribute.NAME);
            wantedAttributes.add(priceAttribute);
        
            Product product = ProductQuerier.GetProduct(id.toString().trim(), wantedAttributes);
            
            return product;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
