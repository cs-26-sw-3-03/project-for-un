import java.sql.SQLException;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.*;
import java.util.*;

public class SupplierOrderPageOrderPanel extends OrderPageOrderPanel<SupplierOrder, SupplierReturnOrder> {
    private JTextField deliveryDateField;

    public SupplierOrderPageOrderPanel(SupplierOrder order, SupplierOrderQuerier querier, SupplierReturnQuerier returnQuerier, SupplierOrderPage orderPage, Attribute priceAttribute) {
        super(order, querier, returnQuerier, orderPage, priceAttribute);
    }
    
    public SupplierOrder SaveDraft() throws SQLException {
        //This order of doing stuff makes sure the potential exception happens before the reset of the draft order, so progress is not lost in that case.
        SupplierOrder out = super.querier.MakeOrder(super.order.clone(), OrderStatus.ONGOING);
        super.orderPage.ResetDraftOrder();
        return out;
    }
    
    protected void OpenDraftReturn() throws SQLException {
        SupplierReturnOrder returnOrder = new SupplierReturnOrder(super.order.GetId(), LocalDate.now());
        for (Transaction t : super.order.GetTransactions()) {
            returnOrder.AddTransaction(new ReturnTransaction(t.GetIntId(), t.GetStringId(), t.GetProductName(), t.GetCount(), t.GetPrice(), 0,
                                                             t.GetCount() - super.returnQuerier.GetPreviouslyReturnedCount(super.order.GetId(), t.GetIntId(), t.GetPrice())));
        }
        super.orderPage.OpenReturn(returnOrder);
    }
    
    @Override
    protected void AddTextFieldsToHeader(JPanel header) {
        super.AddTextFieldsToHeader(header);
        
        String[] headerNames = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_HEADER_FIELDS);
        
        deliveryDateField = new JTextField(order.GetDeliveryDate() == null ? "" : order.GetDeliveryDate().toString());
        deliveryDateField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                LocalDate date = ReadDeliveryDate();
                //Objects.equals checks equality for two nullable objects
                LocalDate oldDate = order.GetDeliveryDate();
                if(Objects.equals(date, oldDate))
                    return;

                order.SetDeliveryDate(date);
                if(order.GetStatus() == OrderStatus.DRAFT)
                    orderPage.ReloadTable();
                else {
                    try {
                        querier.UpdateOrderAttributes(order);
                        orderPage.ReloadTable();
                    }
                    catch (SQLException ex) {
                        String[] errorStrings = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_UPDATE_DELIVERY_DATE_FAIL);
                        JOptionPane.showMessageDialog(null, errorStrings[0] + "\n" + ex.getMessage(), errorStrings[1], JOptionPane.ERROR_MESSAGE);
                        order.SetDeliveryDate(oldDate);
                    }
                }
            }
        });
        header.add(HeaderTextFieldPanel(headerNames[2], deliveryDateField, DATE_FIELD_SIZE));
    }
    
    private LocalDate ReadDeliveryDate() {
        try {
            return LocalDate.parse(deliveryDateField.getText().trim());
        } catch (DateTimeParseException e) {
            //TODO warn
            return null;
        }
    }
}
