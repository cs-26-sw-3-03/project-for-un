import java.sql.SQLException;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import java.time.format.*;

public class SupplierOrderPageTopPanel extends OrderPageTopPanel<SupplierOrder> {
    private JTextField deliveryDate;

    public SupplierOrderPageTopPanel(SupplierOrder order, SupplierOrderQuerier querier, SupplierOrderPage orderPage, Attribute priceAttribute) {
        super(order, querier, orderPage, priceAttribute);
    }
    
    public SupplierOrder SaveDraft() throws SQLException {
        //This order of doing stuff makes sure the potential exception happens before the reset of the draft order, so progress is not lost in that case.
        SupplierOrder out = super.querier.MakeOrder(super.order.clone(), OrderStatus.ONGOING);
        super.orderPage.ResetDraftOrder();
        return out;
    }
    
    @Override
    protected void AddTextFieldsToHeader(JPanel header) {
        super.AddTextFieldsToHeader(header);
        
        String[] headerNames = TranslateModule.GetTranslatedString(TranslateModule.Text.ORDERPAGES_HEADER_FIELDS);
        
        deliveryDate = new JTextField(order.GetDeliveryDate() == null ? "" : order.GetDeliveryDate().toString());
        deliveryDate.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                order.SetDeliveryDate(ReadDeliveryDate());
                System.out.println("Actioning " + ReadDeliveryDate());
            }
        });
        header.add(HeaderTextFieldPanel(headerNames[2], deliveryDate, new Dimension(100, 20)));
    }
    
    private LocalDate ReadDeliveryDate() {
        try {
            return LocalDate.parse(deliveryDate.getText().trim());
        } catch (DateTimeParseException e) {
            //TODO warn
            return null;
        }
    }
}
