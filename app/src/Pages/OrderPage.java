import java.awt.*;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

import javax.swing.*;


public abstract class OrderPage<O extends Order, R extends ReturnOrder> extends JPanel {
    private OrderPageTable table;
    private JScrollPane tablePane;
    private O draftOrder;
    private O openOrder;
    private R openReturn;
    private JPanel topPanel;
    
    protected OrderPage() {
        setLayout(new BorderLayout());
        tablePane = new JScrollPane();
        add(tablePane, BorderLayout.CENTER);
        OpenOrder(GetNewDraftOrder());
    }
    
    protected abstract OrderQuerier<O> GetQuerier();
    protected abstract ReturnQuerier<R> GetReturnQuerier();
    protected abstract O GetNewDraftOrder();
    protected abstract OrderPageOrderPanel<O, R> GetNewOrderPanel(O order);
    protected abstract OrderPageReturnPanel<R> GetNewReturnPanel(R returnOrder);
    protected abstract OrderPageTable<O> GetTable(OrderQuerier<O> querier, O draftOrder);
    protected abstract O CloneOrder(O order);
    protected abstract R CloneReturn(R returnOrder);
    
    public void ResetDraftOrder() {
        draftOrder = GetNewDraftOrder();
    }
    
    public void OpenDraftOrder() {
        OpenOrder(draftOrder);
    }
    
    private void ReloadTopPanelHidden() {
        if(topPanel != null)
            remove(topPanel);
        if(openReturn == null)
            //Draft orders do not give a clone to the top panel, as modifying the draft in the panel should save automatically
            topPanel = GetNewOrderPanel(openOrder.GetStatus() == OrderStatus.DRAFT ? openOrder : CloneOrder(openOrder));
        else
            topPanel = GetNewReturnPanel(openReturn);
        add(topPanel, BorderLayout.NORTH);
    }
    
    private void ReloadTableHidden() {
        table = GetTable(GetQuerier(), draftOrder);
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
        openReturn = null;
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
    
    public void OpenReturn(R returnOrder) {
        openReturn = returnOrder;
        ReloadTopPanelHidden();
        ReloadTableHidden();
        revalidate();
        repaint();
    }
    
    public void OpenOrder(Integer orderId) {
        if(orderId != null) {
            try {
                OpenOrder(GetQuerier().GetOrder(orderId));
                return;
            }
            catch (SQLException e) {
                e.printStackTrace();
            }
        }
        OpenOrder(draftOrder);
    }
    
    public void OpenReturn(int orderId, int returnNum) {
        try {
            OpenReturn(GetReturnQuerier().GetReturnOrder(orderId, returnNum));
        }
        catch (SQLException e) {
            e.printStackTrace();
            OpenOrder(draftOrder);
        }
    }
    
    protected O getDraftOrder() {
        return draftOrder;
    }

    //Entry point for the selected products popup
    public void AddToDraftOrder(int[] id, int[] count, Attribute priceAttribute){
        O draft = getDraftOrder();

        for(int i = 0; i < id.length; i++){          
            Product p = FetchProduct(id[i], priceAttribute);
                
            Transaction t = new Transaction(id[i], p.GetString(Attribute.ID), p.GetString(Attribute.NAME), count[i], p.GetDecimal(priceAttribute));
            
            draft.AddTransaction(t);
        }
        ReloadTopPanel();
    }

    protected Product FetchProduct(int id, Attribute priceAttribute) {
        try {
            Set<Attribute> wantedAttributes = new HashSet<Attribute>();
            wantedAttributes.add(Attribute.NAME);
            wantedAttributes.add(Attribute.ID);
            wantedAttributes.add(priceAttribute);
        
            Product product = ProductQuerier.GetProduct(id, wantedAttributes);
            
            return product;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
