import java.sql.SQLException;
import java.time.LocalDate;
import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class TestReturnQuerier {

    @Test
    void testReturnOrder() throws SQLException {

        Product product = null;
        Integer orderId = null;
        CustomerReturnOrder returnOrder = null;

        CustomerOrderQuerier orderQuerier = new CustomerOrderQuerier();
        CustomerReturnQuerier returnQuerier = new CustomerReturnQuerier();

        try {
            AttributeValueMap map = new AttributeValueMap();
            map.Put(Attribute.ID, "OTR1");
            map.Put(Attribute.NAME, "return test product");
            map.Put(Attribute.MATERIAL_ID, "test-mat");
            map.Put(Attribute.SIZE, "M");
            map.Put(Attribute.COUNT, 5);
            map.Put(Attribute.HIDDEN, false);
            map.Put(Attribute.CATEGORY, "TEST");

            product = ProductQuerier.MakeProduct(map);

            LocalDate date = LocalDate.now();

            CustomerOrder order = new CustomerOrder(date);

            Transaction transaction = new Transaction(product.GetId(), product.GetString(Attribute.ID), product.GetString(Attribute.NAME), 3, new BigDecimal("49.95"));

            order.AddTransaction(transaction);

            CustomerOrder createdOrder = orderQuerier.MakeOrder(order, OrderStatus.ONGOING);
            orderId = createdOrder.GetId();

            returnOrder = new CustomerReturnOrder(createdOrder.GetId(), date);

            ReturnTransaction returnTransaction = new ReturnTransaction(product.GetId(), product.GetString(Attribute.ID), product.GetString(Attribute.NAME), 3, new BigDecimal("49.95"), 2);

            returnOrder.AddTransaction(returnTransaction);

            returnQuerier.MakeReturnOrder(returnOrder);

            CustomerReturnOrder retrievedReturn = returnQuerier.GetReturnOrder(createdOrder.GetId(), returnOrder.GetReturnNum());

            // verify the return order attributes
            assertNotNull(retrievedReturn);
            assertEquals(createdOrder.GetId(), retrievedReturn.GetOrderId());
            assertEquals(returnOrder.GetReturnNum(), retrievedReturn.GetReturnNum());
            assertEquals(date, retrievedReturn.GetDate());

            // verify the returned transaction
            assertEquals(1, retrievedReturn.GetTransactions().size());

            ReturnTransaction retrievedTransaction = retrievedReturn.GetTransactions().get(0);

            assertEquals(product.GetId(), retrievedTransaction.GetIntId());
            assertEquals("OTR1", retrievedTransaction.GetStringId());
            assertEquals("return test product", retrievedTransaction.GetProductName());
            assertEquals(-3, retrievedTransaction.GetCount());
            assertEquals(new BigDecimal("49.95"), retrievedTransaction.GetPrice());
            assertEquals(2, retrievedTransaction.GetReturnedCount());
        
        } finally {
            if (returnOrder != null) {returnQuerier.DeleteReturnOrder(returnOrder);}
            if (orderId != null) {orderQuerier.DeleteOrder(orderId);}
            if (product != null) {ProductQuerier.DeleteProduct(product.GetId());}
        }
    }

    @Test
    void testDeleteReturnOrder() throws SQLException {

        Product product = null;
        Integer orderId = null;
        CustomerReturnOrder returnOrder = null;

        CustomerOrderQuerier orderQuerier = new CustomerOrderQuerier();
        CustomerReturnQuerier returnQuerier = new CustomerReturnQuerier();

        try {

            AttributeValueMap map = new AttributeValueMap();
            map.Put(Attribute.ID, "OTR2");
            map.Put(Attribute.NAME, "delete return test product");
            map.Put(Attribute.MATERIAL_ID, "test-mat");
            map.Put(Attribute.SIZE, "M");
            map.Put(Attribute.COUNT, 5);
            map.Put(Attribute.HIDDEN, false);
            map.Put(Attribute.CATEGORY, "TEST");

            product = ProductQuerier.MakeProduct(map);

            LocalDate date = LocalDate.now();

            CustomerOrder order = new CustomerOrder(date);

            Transaction transaction = new Transaction(product.GetId(), product.GetString(Attribute.ID), product.GetString(Attribute.NAME), 3, new BigDecimal("49.95"));

            order.AddTransaction(transaction);
 
            CustomerOrder createdOrder = orderQuerier.MakeOrder(order, OrderStatus.ONGOING);
            orderId = createdOrder.GetId();

            returnOrder = new CustomerReturnOrder(createdOrder.GetId(), date);

            ReturnTransaction returnTransaction = new ReturnTransaction(product.GetId(), product.GetString(Attribute.ID), product.GetString(Attribute.NAME), 3, new BigDecimal("49.95"), 2);

            returnOrder.AddTransaction(returnTransaction);

            returnQuerier.MakeReturnOrder(returnOrder);

            // verify return order exists before deletion
            CustomerReturnOrder retrievedReturn = returnQuerier.GetReturnOrder(createdOrder.GetId(), returnOrder.GetReturnNum());

            assertNotNull(retrievedReturn);
            assertEquals(1, retrievedReturn.GetTransactions().size());

            // delete return order
            int returnNum = returnOrder.GetReturnNum();
            returnQuerier.DeleteReturnOrder(returnOrder);
            returnOrder = null;

            // verify return order has been deleted
            CustomerReturnOrder deletedReturn = returnQuerier.GetReturnOrder(createdOrder.GetId(), returnNum);

            assertNull(deletedReturn);
        
        } finally {
            if (returnOrder != null) {returnQuerier.DeleteReturnOrder(returnOrder);}
            if (orderId != null) {orderQuerier.DeleteOrder(orderId);}
            if (product != null) {ProductQuerier.DeleteProduct(product.GetId());}
        }
    }
}
